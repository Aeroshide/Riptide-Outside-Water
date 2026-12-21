package com.aeroshide.riptide_outside_water.config;

import com.aeroshide.riptide_outside_water.RiptideOutsideWater;
import com.aeroshide.rose_bush.api.ModPlatform;
import com.aeroshide.rose_bush.api.persistence.config.Config;
import com.aeroshide.rose_bush.api.persistence.config.EnforceBounds;
import com.aeroshide.rose_bush.api.persistence.config.RoseOption;
import com.aeroshide.rose_bush.api.persistence.config.builders.RoseConfigBuilder;
import com.aeroshide.rose_bush.api.persistence.world.WorldConfig;
import com.aeroshide.rose_bush.api.persistence.world.WorldOption;
import com.aeroshide.rose_bush.api.persistence.world.builders.WorldConfigBuilder;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class RiptideOutsideWaterConfig {
    private static final Type PLAYER_OVERRIDE_MAP_TYPE = new TypeToken<Map<String, PlayerOverride>>() {
    }.getType();

    public static Config GLOBAL_CONFIG;
    public static RoseOption<Boolean> ALLOWED_ON_WORLD_CREATION;
    public static RoseOption<Integer> APPLIED_COOLDOWN_ON_WORLD_CREATION;
    public static RoseOption<Boolean> REFRESH_ON_WORLD_CREATION;

    public static WorldConfig WORLD_CONFIG;
    public static WorldOption<Boolean> WORLD_ALLOWED;
    public static WorldOption<Integer> WORLD_APPLIED_COOLDOWN;
    public static WorldOption<Boolean> WORLD_REFRESH;
    public static WorldOption<Map<String, PlayerOverride>> PLAYER_OVERRIDES;

    private static boolean initialized = false;

    private RiptideOutsideWaterConfig() {
    }

    public static class PlayerOverride {
        public Boolean allowed;
        public Integer appliedCooldown;
        public Boolean refresh;

        public boolean isEmpty() {
            return this.allowed == null && this.appliedCooldown == null && this.refresh == null;
        }

        public PlayerOverride copy() {
            PlayerOverride copy = new PlayerOverride();
            copy.allowed = this.allowed;
            copy.appliedCooldown = this.appliedCooldown;
            copy.refresh = this.refresh;
            return copy;
        }
    }

    public static synchronized void init() {
        if (initialized) {
            return;
        }

        int migratedCooldown = 200;
        boolean migratedRefresh = true;

        Path configDir = ModPlatform.getConfigDir();
        Path newConfigPath = configDir.resolve(RiptideOutsideWater.MOD_ID + ".json");
        Path legacyConfigPath = configDir.resolve("RiptideOutsideWater.json");
        if (!Files.exists(newConfigPath) && Files.exists(legacyConfigPath)) {
            try (Reader reader = new InputStreamReader(Files.newInputStream(legacyConfigPath), StandardCharsets.UTF_8)) {
                JsonObject legacy = new Gson().fromJson(reader, JsonObject.class);
                if (legacy != null) {
                    JsonElement cooldownEl = legacy.get("appliedCooldown");
                    if (cooldownEl != null && cooldownEl.isJsonPrimitive() && cooldownEl.getAsJsonPrimitive().isNumber()) {
                        migratedCooldown = Math.max(0, cooldownEl.getAsInt());
                    }
                    JsonElement refreshEl = legacy.get("refreshCooldownOnTouchingWaterOrRain");
                    if (refreshEl != null && refreshEl.isJsonPrimitive() && refreshEl.getAsJsonPrimitive().isBoolean()) {
                        migratedRefresh = refreshEl.getAsBoolean();
                    }
                }
            } catch (Exception e) {
                RiptideOutsideWater.LOG.warn("Failed to read legacy config {}: {}", legacyConfigPath, e.getMessage());
            }
        }

        RoseConfigBuilder globalBuilder = Config.builder(RiptideOutsideWater.MOD_ID)
                .dataVersion(1);

        ALLOWED_ON_WORLD_CREATION = globalBuilder.booleanOption("allowedOnWorldCreation", true)
                .register();

        APPLIED_COOLDOWN_ON_WORLD_CREATION = globalBuilder.intOption("appliedCooldownOnWorldCreation", migratedCooldown)
                .bounds(0, 72000)
                .enforceBounds(EnforceBounds.MIN_ONLY)
                .textField()
                .register();

        REFRESH_ON_WORLD_CREATION = globalBuilder.booleanOption("refreshCooldownOnWorldCreation", migratedRefresh)
                .register();

        GLOBAL_CONFIG = globalBuilder.buildAndRegister();

        WorldConfigBuilder worldBuilder = WorldConfig.builder(RiptideOutsideWater.MOD_ID)
                .file(RiptideOutsideWater.MOD_ID + ".json")
                .dataVersion(1);

        WORLD_ALLOWED = worldBuilder.booleanOption("allowed", new Supplier<Boolean>() {
            @Override
            public Boolean get() {
                return ALLOWED_ON_WORLD_CREATION.get();
            }
        }).register();

        WORLD_APPLIED_COOLDOWN = worldBuilder.intOption("appliedCooldown", new Supplier<Integer>() {
                    @Override
                    public Integer get() {
                        return APPLIED_COOLDOWN_ON_WORLD_CREATION.get();
                    }
                })
                .bounds(0, 72000)
                .enforceBounds(EnforceBounds.MIN_ONLY)
                .register();

        WORLD_REFRESH = worldBuilder.booleanOption("refreshCooldownOnTouchingWaterOrRain", new Supplier<Boolean>() {
            @Override
            public Boolean get() {
                return REFRESH_ON_WORLD_CREATION.get();
            }
        }).register();

        PLAYER_OVERRIDES = worldBuilder.hiddenOption("playerOverrides", new Supplier<Map<String, PlayerOverride>>() {
            @Override
            public Map<String, PlayerOverride> get() {
                return new LinkedHashMap<String, PlayerOverride>();
            }
        }, PLAYER_OVERRIDE_MAP_TYPE).register();

        WORLD_CONFIG = worldBuilder.buildAndRegister();
        initialized = true;
    }
}
