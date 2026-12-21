plugins {
    id("dev.kikugie.loom-back-compat")
}

version = "${property("mod.version")}+${sc.current.version}"
base.archivesName = property("mod.archives_name") as String

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    sc.current.parsed >= "1.18" -> JavaVersion.VERSION_17
    sc.current.parsed >= "1.17" -> JavaVersion.VERSION_16
    else -> JavaVersion.VERSION_1_8
}

val compatibleVersions: List<String> = sc.properties.rawOrNull("mod", "mc_releases")
    ?.asList().orEmpty().map { it.toString() }

val serverTestRunDir = rootProject.file("runs/test-server-${sc.current.version}")
val clientTestRunDir = rootProject.file("runs/test-client-${sc.current.version}")

loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json")

    mods {
        register("riptide_outside_water") {
            sourceSet(sourceSets.main.get())
        }
        register("riptide_outside_water_test") {
            sourceSet(sourceSets.test.get())
        }
    }

    runs {
        register("riptideOutsideWaterServerTest") {
            server()
            source(sourceSets.test.get())
            jvmArguments.add("-Driptide_outside_water.test.server=true")
            task {
                doFirst {
                    val worldDir = serverTestRunDir.resolve("world")
                    if (worldDir.exists()) worldDir.deleteRecursively()
                    val configDir = serverTestRunDir.resolve("config")
                    if (configDir.exists()) configDir.deleteRecursively()
                    serverTestRunDir.mkdirs()
                    configDir.mkdirs()
                    configDir.resolve("RiptideOutsideWater.json").writeText(
                        "{\n  \"appliedCooldown\": 120.0,\n  \"refreshCooldownOnTouchingWaterOrRain\": false\n}\n"
                    )
                    serverTestRunDir.resolve("eula.txt").writeText("eula=true\n")
                    serverTestRunDir.resolve("server.properties").writeText(
                        "online-mode=false\nlevel-name=world\nlevel-type=flat\ngenerate-structures=false\nspawn-monsters=false\nspawn-animals=false\nspawn-npcs=false\nserver-port=0\n"
                    )
                }
            }
        }

        register("riptideOutsideWaterClientTest") {
            client()
            source(sourceSets.test.get())
            jvmArguments.add("-Driptide_outside_water.test.client=true")
            task {
                doFirst {
                    val savesDir = clientTestRunDir.resolve("saves")
                    if (savesDir.exists()) savesDir.deleteRecursively()
                    val configDir = clientTestRunDir.resolve("config")
                    if (configDir.exists()) configDir.deleteRecursively()
                    clientTestRunDir.mkdirs()
                    clientTestRunDir.resolve("options.txt").writeText(
                        "onboardAccessibility:false\ntutorialStep:none\npauseOnLostFocus:false\n"
                    )
                }
            }
        }
    }

    decompilerOptions.named("vineflower") {
        options.put("mark-corresponding-synthetics", "1")
    }

    runConfigs.all {
        preferGradleTask = true
        generateRunConfig = name != "riptideOutsideWaterServerTest" && name != "riptideOutsideWaterClientTest"
        runDirectory = when (name) {
            "riptideOutsideWaterServerTest" -> serverTestRunDir
            "riptideOutsideWaterClientTest" -> clientTestRunDir
            else -> rootProject.file("run")
        }
        jvmArguments.add("-Dmixin.debug.export=true")
    }
}

repositories {
    mavenCentral()
    fun strictMaven(url: String, alias: String, vararg groups: String) = exclusiveContent {
        forRepository { maven(url) { name = alias } }
        filter { groups.forEach(::includeGroup) }
    }
    strictMaven("https://api.modrinth.com/maven", "Modrinth", "maven.modrinth")
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    loomx.applyMojangMappings()

    modImplementation("net.fabricmc:fabric-loader:${property("deps.fabric_loader")}")
    val fabricApiVersion: String = sc.properties["deps.fabric_api"]
    modImplementation("net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")

    modImplementation("maven.modrinth:rose-bush:${property("deps.rose_bush")}+${sc.current.version}")
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava

    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

if (sc.current.parsed < "1.19") {
    sourceSets.main {
        output.setResourcesDir(java.classesDirectory)
    }
}

tasks {
    withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
    }

    processResources {
        fun MutableMap<String, String>.register(key: String, property: String) {
            val value: String = sc.properties[property]
            inputs.property(key, value)
            set(key, value)
        }

        val javaMajor = requiredJava.majorVersion
        val mixinJava = "JAVA_$javaMajor"
        val roseBushVersion: String = sc.properties["deps.rose_bush"]

        val props = buildMap {
            register("id", "mod.id")
            register("name", "mod.name")
            register("version", "mod.version")
            register("minecraft", "mod.mc_compat")
            put("java", javaMajor)
            put("mixinJava", mixinJava)
            put("roseBushVersion", roseBushVersion)
        }

        inputs.property("java", javaMajor)
        inputs.property("mixinJava", mixinJava)
        inputs.property("roseBushVersion", roseBushVersion)

        filesMatching("fabric.mod.json") { expand(props) }
        filesMatching("*.mixins.json") {
            expand("java" to mixinJava)
        }
    }

    processTestResources {
        val mixinJava = "JAVA_${requiredJava.majorVersion}"
        inputs.property("java", mixinJava)
        filesMatching("*.mixins.json") {
            expand("java" to mixinJava)
        }
    }

    jar {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        val archiveBase = project.property("mod.archives_name") as String
        from(rootProject.file("LICENSE.txt")) {
            rename { "LICENSE_$archiveBase" }
        }
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Builds mod jars and copies results to `build/libs/{mod version}/`"

        inputs.property("version", project.property("mod.version"))
        from(loomx.modJar.flatMap { it.archiveFile }, loomx.modSourcesJar.flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/${project.property("mod.version")}"))
    }
}
