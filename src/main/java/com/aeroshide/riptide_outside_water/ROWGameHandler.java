package com.aeroshide.riptide_outside_water;

import com.aeroshide.riptide_outside_water.config.RiptideOutsideWaterConfig;
import com.aeroshide.riptide_outside_water.config.RiptideOutsideWaterConfig.PlayerOverride;
import com.aeroshide.rose_bush.api.compat.NetworkingCompat;
import com.aeroshide.rose_bush.api.compat.ServerCompat;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;

public final class ROWGameHandler {
    private static volatile BooleanSupplier clientAllowedSupplier = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            return false;
        }
    };

    private ROWGameHandler() {
    }

    // we're doing it a bit differently this time, but SAME principle
    public static void setClientAllowedSupplier(BooleanSupplier supplier) {
        if (supplier == null) {
            throw new IllegalArgumentException("supplier cannot be null");
        }
        clientAllowedSupplier = supplier;
    }

    public static PlayerOverride getPlayerOverride(MinecraftServer server, UUID uuid) {
        if (server == null || uuid == null) {
            return null;
        }
        Map<String, PlayerOverride> overrides = RiptideOutsideWaterConfig.PLAYER_OVERRIDES.get(server);
        if (overrides == null) {
            return null;
        }
        return overrides.get(uuid.toString());
    }

    public static int getOverrideCount(MinecraftServer server) {
        if (server == null) {
            return 0;
        }
        Map<String, PlayerOverride> overrides = RiptideOutsideWaterConfig.PLAYER_OVERRIDES.get(server);
        return overrides != null ? overrides.size() : 0;
    }

    public static boolean isAllowed(MinecraftServer server, UUID uuid) {
        PlayerOverride override = getPlayerOverride(server, uuid);
        if (override != null && override.allowed != null) {
            return override.allowed.booleanValue();
        }
        return RiptideOutsideWaterConfig.WORLD_ALLOWED.get(server).booleanValue();
    }

    public static int getEffectiveCooldown(MinecraftServer server, UUID uuid) {
        PlayerOverride override = getPlayerOverride(server, uuid);
        if (override != null && override.appliedCooldown != null) {
            return Math.max(0, override.appliedCooldown.intValue());
        }
        return Math.max(0, RiptideOutsideWaterConfig.WORLD_APPLIED_COOLDOWN.get(server).intValue());
    }

    public static boolean getEffectiveRefresh(MinecraftServer server, UUID uuid) {
        PlayerOverride override = getPlayerOverride(server, uuid);
        if (override != null && override.refresh != null) {
            return override.refresh.booleanValue();
        }
        return RiptideOutsideWaterConfig.WORLD_REFRESH.get(server).booleanValue();
    }

    public static void setPlayerAllowed(MinecraftServer server, UUID uuid, Boolean allowed) {
        Map<String, PlayerOverride> updated = copyOverrides(server);
        String key = uuid.toString();
        PlayerOverride entry = getOrCreateCopy(updated, key);
        entry.allowed = allowed;
        putOrPrune(updated, key, entry);
        saveOverrides(server, updated);
    }

    public static void setPlayerCooldown(MinecraftServer server, UUID uuid, Integer cooldown) {
        Map<String, PlayerOverride> updated = copyOverrides(server);
        String key = uuid.toString();
        PlayerOverride entry = getOrCreateCopy(updated, key);
        entry.appliedCooldown = cooldown != null ? Integer.valueOf(Math.max(0, cooldown.intValue())) : null;
        putOrPrune(updated, key, entry);
        saveOverrides(server, updated);
    }

    public static void setPlayerRefresh(MinecraftServer server, UUID uuid, Boolean refresh) {
        Map<String, PlayerOverride> updated = copyOverrides(server);
        String key = uuid.toString();
        PlayerOverride entry = getOrCreateCopy(updated, key);
        entry.refresh = refresh;
        putOrPrune(updated, key, entry);
        saveOverrides(server, updated);
    }

    public static void resetPlayer(MinecraftServer server, UUID uuid) {
        Map<String, PlayerOverride> updated = copyOverrides(server);
        if (updated.remove(uuid.toString()) != null) {
            saveOverrides(server, updated);
        }
    }

    public static boolean canRiptideOutsideWater(Player player) {
        if (player == null) {
            return false;
        }
        if (player instanceof ServerPlayer) {
            MinecraftServer server = ServerCompat.getServer(player);
            return isAllowed(server, player.getUUID());
        }
        return clientAllowedSupplier.getAsBoolean();
    }

    public static void syncPlayer(ServerPlayer player) {
        if (player == null) {
            return;
        }
        MinecraftServer server = ServerCompat.getServer(player);
        boolean allowed = isAllowed(server, player.getUUID());
        byte[] payload = new byte[]{(byte) (allowed ? 1 : 0)};
        NetworkingCompat.sendToPlayer(player, RiptideOutsideWater.MOD_ID, RiptideOutsideWater.CHANNEL_ALLOW_MOD, payload);
    }

    public static void syncAllPlayers(MinecraftServer server) {
        if (server == null) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            syncPlayer(player);
        }
    }

    public static void applyOutsideWaterCooldown(ServerPlayer player, ItemStack stack) {
        if (player == null || stack == null) {
            return;
        }
        MinecraftServer server = ServerCompat.getServer(player);
        int ticks = getEffectiveCooldown(server, player.getUUID());
        if (ticks <= 0) {
            return;
        }
        //? if >=1.21.2 {
        player.getCooldowns().addCooldown(stack, ticks);
        //?} else {
        /*player.getCooldowns().addCooldown(stack.getItem(), ticks);
        *///?}
    }

    public static void refreshTridentCooldowns(ServerPlayer player) {
        if (player == null) {
            return;
        }
        MinecraftServer server = ServerCompat.getServer(player);
        if (!getEffectiveRefresh(server, player.getUUID())) {
            return;
        }
        ItemCooldowns cooldowns = player.getCooldowns();
        //? if >=1.21.2 {
        int size = player.getInventory().getContainerSize();
        for (int i = 0; i < size; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() == Items.TRIDENT && cooldowns.isOnCooldown(stack)) {
                cooldowns.removeCooldown(cooldowns.getCooldownGroup(stack));
            }
        }
        //?} else {
        /*if (cooldowns.isOnCooldown(Items.TRIDENT)) {
            // ItemCooldowns.removeCooldown(Item) is @Environment(CLIENT) in 1.14.4; duration 0 clears and syncs on server.
            cooldowns.addCooldown(Items.TRIDENT, 0);
        }
        *///?}
    }

    private static Map<String, PlayerOverride> copyOverrides(MinecraftServer server) {
        Map<String, PlayerOverride> existing = RiptideOutsideWaterConfig.PLAYER_OVERRIDES.get(server);
        Map<String, PlayerOverride> copy = new LinkedHashMap<String, PlayerOverride>();
        if (existing != null) {
            for (Map.Entry<String, PlayerOverride> entry : existing.entrySet()) {
                if (entry.getValue() != null) {
                    copy.put(entry.getKey(), entry.getValue().copy());
                }
            }
        }
        return copy;
    }

    private static PlayerOverride getOrCreateCopy(Map<String, PlayerOverride> map, String key) {
        PlayerOverride existing = map.get(key);
        return existing != null ? existing : new PlayerOverride();
    }

    private static void putOrPrune(Map<String, PlayerOverride> map, String key, PlayerOverride entry) {
        if (entry.isEmpty()) {
            map.remove(key);
        } else {
            map.put(key, entry);
        }
    }

    private static void saveOverrides(MinecraftServer server, Map<String, PlayerOverride> overrides) {
        RiptideOutsideWaterConfig.PLAYER_OVERRIDES.set(server, overrides);
        RiptideOutsideWaterConfig.WORLD_CONFIG.save(server);
    }
}
