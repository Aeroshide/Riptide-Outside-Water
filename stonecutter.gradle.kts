plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "26.4.1"

stonecutter parameters {
    swaps["version"] = "\"${property("mod.version")}\";"
}

fun runMatrixTest(
    taskName: String,
    label: String,
    gradleSubTask: String,
    passMarker: String,
    failMarker: String,
    logPrefix: String,
    isClient: Boolean
) {
    val versions = listOf("26.4.1", "1.21.11", "1.14.4")
    val buildDir = file("build")
    if (!buildDir.exists()) buildDir.mkdirs()

    val isWindows = System.getProperty("os.name").lowercase().contains("win")
    val gradlewCmd = if (isWindows) "gradlew.bat" else "./gradlew"
    val results = linkedMapOf<String, String>()

    fun killProcessTree(process: Process) {
        try {
            if (isWindows) {
                ProcessBuilder("taskkill", "/F", "/T", "/PID", process.pid().toString()).start().waitFor()
                val mainClass = if (isClient) "net.minecraft.client.main.Main" else "net.minecraft.server.Main"
                val knotClass = if (isClient) "KnotClient" else "KnotServer"
                val psKill = ProcessBuilder(
                    "powershell", "-NoProfile", "-Command",
                    "Get-CimInstance Win32_Process | Where-Object { \$_.Name -like 'java*' -and (\$_.CommandLine -like '*$knotClass*' -or \$_.CommandLine -like '*devlaunchinjector*' -or \$_.CommandLine -like '*$mainClass*') } | ForEach-Object { Stop-Process -Id \$_.ProcessId -Force -ErrorAction SilentlyContinue }"
                )
                psKill.start().waitFor()
            } else {
                process.toHandle().descendants().forEach { it.destroyForcibly() }
                process.destroyForcibly()
            }
        } catch (ignored: Exception) {
            process.destroyForcibly()
        }
        Thread.sleep(2000)
    }

    for (v in versions) {
        println("[$taskName] Running :$v:$gradleSubTask ...")
        val logFile = file("build/${logPrefix}_$v.log")
        if (logFile.exists()) logFile.delete()

        val processBuilder = ProcessBuilder(
            if (isWindows) listOf("cmd.exe", "/c", "$gradlewCmd --no-daemon :$v:$gradleSubTask > \"${logFile.absolutePath}\" 2>&1")
            else listOf("sh", "-c", "$gradlewCmd --no-daemon :$v:$gradleSubTask > \"${logFile.absolutePath}\" 2>&1")
        )
        processBuilder.directory(rootDir)
        val process = processBuilder.start()

        var passed = false
        var failed = false
        var reason = ""

        val timeoutMs = if (isClient) 300000L else 180000L
        val startTime = System.currentTimeMillis()
        while (System.currentTimeMillis() - startTime < timeoutMs) {
            Thread.sleep(1000)
            if (logFile.exists()) {
                val logText = logFile.readText()
                if (logText.contains(passMarker)) {
                    passed = true
                    reason = "PASS"
                    val graceStart = System.currentTimeMillis()
                    while (process.isAlive && System.currentTimeMillis() - graceStart < 8000) {
                        Thread.sleep(500)
                    }
                    if (process.isAlive) killProcessTree(process)
                    break
                }
                if (logText.contains(failMarker) ||
                    logText.contains("BUILD FAILED") ||
                    logText.contains("Game crashed!") ||
                    logText.contains("InvalidMixinException") ||
                    logText.contains("Mixin apply") ||
                    logText.contains("Uncaught exception")
                ) {
                    failed = true
                    val errLines = logText.lines().filter {
                        (it.contains(failMarker) || it.contains("Caused by:") || it.contains("AssertionError") || it.contains("Exception:") || it.contains("BUILD FAILED") || it.contains("InvalidMixinException")) &&
                            !it.contains("Fernflower") &&
                            !it.contains("NoClassDefFoundError: org/jetbrains/java/decompiler")
                    }.take(4)
                    reason = if (errLines.isNotEmpty()) errLines.joinToString(" | ") else "Test/Runtime Failure"
                    killProcessTree(process)
                    break
                }
            }
            if (!process.isAlive) {
                val logText = if (logFile.exists()) logFile.readText() else ""
                if (logText.contains(passMarker)) {
                    passed = true
                    reason = "PASS"
                } else {
                    failed = true
                    val errLines = logText.lines().filter {
                        (it.contains(failMarker) || it.contains("Caused by:") || it.contains("Exception:") || it.contains("BUILD FAILED")) &&
                            !it.contains("Fernflower") &&
                            !it.contains("NoClassDefFoundError: org/jetbrains/java/decompiler")
                    }.take(4)
                    reason = if (errLines.isNotEmpty()) errLines.joinToString(" | ") else "Process exited with code ${process.exitValue()}"
                }
                break
            }
        }

        if (!passed && !failed) {
            failed = true
            reason = "Timed out after ${timeoutMs / 1000}s"
        }
        if (process.isAlive) {
            killProcessTree(process)
        }

        val status = if (passed) "PASS" else "FAIL"
        results[v] = "$status | $reason"
        println("[$taskName][$v] -> $status | $reason (Log: build/${logPrefix}_$v.log)")
    }

    println("\n================ $label SUMMARY ================")
    results.forEach { (v, res) ->
        println("${v.padEnd(10)} : $res")
    }

    val failedVersions = results.filter { it.value.startsWith("FAIL") }
    if (failedVersions.isNotEmpty()) {
        throw GradleException("$label failed for versions: ${failedVersions.keys.joinToString(", ")}")
    }
}

tasks.register("testAllRiptideOutsideWaterServer") {
    group = "verification"
    description = "Runs headless server E2E Riptide Outside Water tests across all 3 Stonecutter targets."
    notCompatibleWithConfigurationCache("Dynamic process execution of sub-project runRiptideOutsideWaterServerTest tasks")

    doLast {
        runMatrixTest(
            taskName = "testAllRiptideOutsideWaterServer",
            label = "RIPTIDE OUTSIDE WATER SERVER E2E",
            gradleSubTask = "runRiptideOutsideWaterServerTest",
            passMarker = "RIPTIDE_OUTSIDE_WATER_SERVER_TEST_PASSED",
            failMarker = "RIPTIDE_OUTSIDE_WATER_SERVER_TEST_FAILED",
            logPrefix = "test_row_server",
            isClient = false
        )
    }
}

tasks.register("testAllRiptideOutsideWaterClient") {
    group = "verification"
    description = "Runs live integrated client+server E2E Riptide Outside Water tests across all 3 Stonecutter targets."
    notCompatibleWithConfigurationCache("Dynamic process execution of sub-project runRiptideOutsideWaterClientTest tasks")

    doLast {
        runMatrixTest(
            taskName = "testAllRiptideOutsideWaterClient",
            label = "RIPTIDE OUTSIDE WATER CLIENT E2E",
            gradleSubTask = "runRiptideOutsideWaterClientTest",
            passMarker = "RIPTIDE_OUTSIDE_WATER_CLIENT_TEST_PASSED",
            failMarker = "RIPTIDE_OUTSIDE_WATER_CLIENT_TEST_FAILED",
            logPrefix = "test_row_client",
            isClient = true
        )
    }
}

tasks.register("testAllRiptideOutsideWater") {
    group = "verification"
    description = "Runs both server and client E2E Riptide Outside Water tests across all 3 Stonecutter targets."
    dependsOn("testAllRiptideOutsideWaterServer", "testAllRiptideOutsideWaterClient")
}
