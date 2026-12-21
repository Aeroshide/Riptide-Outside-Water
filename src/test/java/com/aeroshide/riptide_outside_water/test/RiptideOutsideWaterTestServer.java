package com.aeroshide.riptide_outside_water.test;

import com.aeroshide.riptide_outside_water.ROWGameHandler;
import com.aeroshide.riptide_outside_water.RiptideOutsideWater;
import com.aeroshide.riptide_outside_water.config.RiptideOutsideWaterConfig;
import com.aeroshide.rose_bush.api.compat.CommandCompat;
import com.mojang.authlib.GameProfile;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundCooldownPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

//? if >=1.21.2 {
import io.netty.channel.ChannelFutureListener;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.item.enchantment.Enchantment;
//?} else {
/*import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.level.dimension.DimensionType;
*///?}

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
// WARN: AI GENERATED TEST
public final class RiptideOutsideWaterTestServer implements ModInitializer {
    private static final UUID UUID_A = UUID.fromString("aaaaaaaa-1111-1111-1111-111111111111");
    private static final UUID UUID_B = UUID.fromString("bbbbbbbb-2222-2222-2222-222222222222");
    private static final UUID UUID_C = UUID.fromString("cccccccc-3333-3333-3333-333333333333");

    @Override
    public void onInitialize() {
        if (!"true".equalsIgnoreCase(System.getProperty("riptide_outside_water.test.server"))) {
            return;
        }
        ServerLifecycleEvents.SERVER_STARTED.register(new ServerLifecycleEvents.ServerStarted() {
            @Override
            public void onServerStarted(MinecraftServer server) {
                runAssertions(server);
            }
        });
    }

    private static void runAssertions(MinecraftServer server) {
        ServerPlayer playerA = null;
        ServerPlayer playerB = null;
        ServerPlayer playerC = null;
        try {
            verifyLegacyMigrationAndCommands(server);

            ServerLevel overworld = getOverworld(server);
            List<Integer> cooldownPacketsA = new ArrayList<Integer>();
            List<Integer> cooldownPacketsB = new ArrayList<Integer>();
            List<Integer> cooldownPacketsC = new ArrayList<Integer>();

            playerA = createTestPlayer(server, overworld, UUID_A, "TesterA", cooldownPacketsA);
            playerB = createTestPlayer(server, overworld, UUID_B, "TesterB", cooldownPacketsB);
            playerC = createTestPlayer(server, overworld, UUID_C, "TesterC", cooldownPacketsC);
            List<ServerPlayer> online = server.getPlayerList().getPlayers();
            online.add(playerA);
            online.add(playerB);
            online.add(playerC);

            CommandCompat.executeAsServer(server, "/riptideoutsidewater config set player TesterB allowed false");
            CommandCompat.executeAsServer(server, "/riptideoutsidewater config set player TesterA cooldown 40");

            verifyOffhandPriorityAndAllowGate(overworld, playerA, playerB);
            verifyDryLaunchAndSingletonIsolation(overworld, playerA, playerB, playerC, cooldownPacketsA, cooldownPacketsB, cooldownPacketsC);
            verifyShortChargeAndBrokenTrident(overworld, playerA);
            verifyInWaterLaunchNoCooldown(overworld, playerC, cooldownPacketsC);
            verifyWaterRefreshAcrossInventoryAndNoSpam(server, overworld, playerA, cooldownPacketsA);
            verifySparseOverrideResetAndPruning(server);

            RiptideOutsideWater.LOG.info("RIPTIDE_OUTSIDE_WATER_SERVER_TEST_PASSED");
        } catch (Throwable t) {
            RiptideOutsideWater.LOG.error("RIPTIDE_OUTSIDE_WATER_SERVER_TEST_FAILED: {}", t.getMessage(), t);
        } finally {
            List<ServerPlayer> online = server.getPlayerList().getPlayers();
            if (playerA != null) online.remove(playerA);
            if (playerB != null) online.remove(playerB);
            if (playerC != null) online.remove(playerC);
            server.halt(false);
        }
    }

    private static void verifyLegacyMigrationAndCommands(MinecraftServer server) throws Exception {
        Path globalPath = RiptideOutsideWaterConfig.GLOBAL_CONFIG.getConfigPath();
        assertTrue(Files.exists(globalPath), "Missing global config file: " + globalPath);
        assertTrue(RiptideOutsideWaterConfig.APPLIED_COOLDOWN_ON_WORLD_CREATION.get().intValue() == 120,
                "Expected legacy-migrated global cooldown 120, got " + RiptideOutsideWaterConfig.APPLIED_COOLDOWN_ON_WORLD_CREATION.get());
        assertTrue(!RiptideOutsideWaterConfig.REFRESH_ON_WORLD_CREATION.get().booleanValue(),
                "Expected legacy-migrated global refresh=false");
        assertTrue(RiptideOutsideWaterConfig.ALLOWED_ON_WORLD_CREATION.get().booleanValue(),
                "Expected global allowed=true");

        assertTrue(RiptideOutsideWaterConfig.WORLD_APPLIED_COOLDOWN.get(server).intValue() == 120,
                "Expected world cooldown seeded to 120");
        assertTrue(!RiptideOutsideWaterConfig.WORLD_REFRESH.get(server).booleanValue(),
                "Expected world refresh seeded to false");
        Path worldPath = RiptideOutsideWaterConfig.WORLD_CONFIG.resolvePath(server);
        assertTrue(Files.exists(worldPath), "Missing world config file: " + worldPath);

        CommandCompat.executeAsServer(server, "/riptideoutsidewater config set world cooldown 200");
        CommandCompat.executeAsServer(server, "/riptideoutsidewater config set world refresh true");
        CommandCompat.executeAsServer(server, "/riptideoutsidewater config set world allowed false");

        assertTrue(RiptideOutsideWaterConfig.WORLD_APPLIED_COOLDOWN.get(server).intValue() == 200, "cooldown command failed");
        assertTrue(RiptideOutsideWaterConfig.WORLD_REFRESH.get(server).booleanValue(), "refresh command failed");
        assertTrue(!RiptideOutsideWaterConfig.WORLD_ALLOWED.get(server).booleanValue(), "allowed command failed");

        CommandCompat.executeAsServer(server, "/riptideoutsidewater config");
        CommandCompat.executeAsServer(server, "/riptideoutsidewater config get world");
        CommandCompat.executeAsServer(server, "/riptideoutsidewater config get world allowed");
        CommandCompat.executeAsServer(server, "/riptideoutsidewater config get world cooldown");
        CommandCompat.executeAsServer(server, "/riptideoutsidewater config get world refresh");

        String worldJson = new String(Files.readAllBytes(worldPath), StandardCharsets.UTF_8);
        assertTrue(worldJson.contains("200"), "World config JSON did not persist cooldown 200");

        String edited = worldJson.replace("\"allowed\": false", "\"allowed\": true");
        Files.write(worldPath, edited.getBytes(StandardCharsets.UTF_8));
        CommandCompat.executeAsServer(server, "/riptideoutsidewater config reload");
        assertTrue(RiptideOutsideWaterConfig.WORLD_ALLOWED.get(server).booleanValue(), "reload did not pick up allowed=true");
    }

    private static void verifyOffhandPriorityAndAllowGate(ServerLevel overworld, ServerPlayer playerA, ServerPlayer playerB) {
        prepareDryAir(overworld, playerA, 0, 120, 0);
        ItemStack tridentA = createRiptideTrident(overworld.getServer());
        playerA.setItemInHand(InteractionHand.MAIN_HAND, tridentA);
        playerA.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
        assertTrue(!playerA.isInWaterOrRain(), "Player A should be dry");

        assertTrue(useTridentConsumed(overworld, playerA, InteractionHand.MAIN_HAND),
                "Allowed player failed to use riptide trident in dry air with shield in offhand");
        assertTrue(playerA.isUsingItem() && playerA.getUsedItemHand() == InteractionHand.MAIN_HAND,
                "Player A should be actively using MAIN_HAND trident, not offhand shield");

        prepareDryAir(overworld, playerB, 10, 120, 0);
        ItemStack tridentB = createRiptideTrident(overworld.getServer());
        playerB.setItemInHand(InteractionHand.MAIN_HAND, tridentB);
        playerB.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
        assertTrue(!playerB.isInWaterOrRain(), "Player B should be dry");

        assertTrue(!useTridentConsumed(overworld, playerB, InteractionHand.MAIN_HAND),
                "Denied player should not be able to use riptide trident outside water");
        assertTrue(!playerB.isUsingItem(), "Denied player should not start using trident");
    }

    private static void verifyDryLaunchAndSingletonIsolation(
            ServerLevel overworld,
            ServerPlayer playerA,
            ServerPlayer playerB,
            ServerPlayer playerC,
            List<Integer> packetsA,
            List<Integer> packetsB,
            List<Integer> packetsC
    ) {
        packetsA.clear();
        playerA.setDeltaMovement(0.0, 0.0, 0.0);
        ItemStack tridentA = playerA.getItemInHand(InteractionHand.MAIN_HAND);
        Items.TRIDENT.releaseUsing(tridentA, overworld, playerA, useDuration(tridentA, playerA) - 20);
        assertTrue(playerA.getDeltaMovement().lengthSqr() > 1.0,
                "Player A dry riptide did not boost velocity: " + playerA.getDeltaMovement());
        assertTrue(playerA.isAutoSpinAttack(), "Player A should enter auto spin attack");
        assertTrue(isOnCooldown(playerA, tridentA), "Player A trident should be on cooldown");
        assertTrue(packetsA.size() == 1 && packetsA.get(0).intValue() == 40,
                "Expected single cooldown packet with duration 40 for Player A, got " + packetsA);

        packetsB.clear();
        playerB.setDeltaMovement(0.0, 0.0, 0.0);
        ItemStack tridentB = playerB.getItemInHand(InteractionHand.MAIN_HAND);
        Items.TRIDENT.releaseUsing(tridentB, overworld, playerB, useDuration(tridentB, playerB) - 20);
        assertTrue(playerB.getDeltaMovement().lengthSqr() == 0.0,
                "Denied Player B should not receive velocity boost");
        assertTrue(!playerB.isAutoSpinAttack(), "Denied Player B should not enter auto spin attack");
        assertTrue(!isOnCooldown(playerB, tridentB), "Denied Player B should not receive cooldown");
        assertTrue(packetsB.isEmpty(), "Denied Player B should not receive cooldown packets");

        prepareDryAir(overworld, playerC, 20, 120, 0);
        packetsC.clear();
        ItemStack tridentC = createRiptideTrident(overworld.getServer());
        playerC.setItemInHand(InteractionHand.MAIN_HAND, tridentC);
        playerC.setDeltaMovement(0.0, 0.0, 0.0);
        assertTrue(useTridentConsumed(overworld, playerC, InteractionHand.MAIN_HAND), "Player C dry use failed");
        Items.TRIDENT.releaseUsing(tridentC, overworld, playerC, useDuration(tridentC, playerC) - 20);
        assertTrue(playerC.getDeltaMovement().lengthSqr() > 1.0, "Player C dry riptide did not boost");
        assertTrue(playerC.isAutoSpinAttack(), "Player C should enter auto spin attack");
        assertTrue(packetsC.size() == 1 && packetsC.get(0).intValue() == 200,
                "Expected single cooldown packet with world default 200 for Player C, got " + packetsC);
    }

    private static void verifyShortChargeAndBrokenTrident(ServerLevel overworld, ServerPlayer playerA) {
        prepareDryAir(overworld, playerA, 0, 120, 0);
        clearCooldowns(playerA, playerA.getItemInHand(InteractionHand.MAIN_HAND));
        ItemStack tridentA = createRiptideTrident(overworld.getServer());
        playerA.setItemInHand(InteractionHand.MAIN_HAND, tridentA);
        playerA.setDeltaMovement(0.0, 0.0, 0.0);

        Items.TRIDENT.releaseUsing(tridentA, overworld, playerA, useDuration(tridentA, playerA) - 5);
        assertTrue(playerA.getDeltaMovement().lengthSqr() == 0.0, "Short charge should not launch");
        assertTrue(!isOnCooldown(playerA, tridentA), "Short charge should not apply cooldown");

        ItemStack almostBroken = createRiptideTrident(overworld.getServer());
        //? if >=1.21.2 {
        almostBroken.setDamageValue(almostBroken.getMaxDamage() - 1);
        //?} else {
        /*almostBroken.setDamageValue(almostBroken.getMaxDamage());
        *///?}
        playerA.setItemInHand(InteractionHand.MAIN_HAND, almostBroken);
        assertTrue(!useTridentConsumed(overworld, playerA, InteractionHand.MAIN_HAND),
                "1-durability trident should fail to start use");
    }

    private static void verifyInWaterLaunchNoCooldown(ServerLevel overworld, ServerPlayer playerC, List<Integer> packetsC) {
        prepareWaterPool(overworld, playerC, 20, 80, 0);
        ItemStack tridentC = createRiptideTrident(overworld.getServer());
        clearCooldowns(playerC, tridentC);
        playerC.setItemInHand(InteractionHand.MAIN_HAND, tridentC);
        playerC.doTick();
        assertTrue(playerC.isInWaterOrRain(), "Player C should be in water");

        packetsC.clear();
        playerC.setDeltaMovement(0.0, 0.0, 0.0);
        Items.TRIDENT.releaseUsing(tridentC, overworld, playerC, useDuration(tridentC, playerC) - 20);
        assertTrue(playerC.getDeltaMovement().lengthSqr() > 1.0, "In-water riptide should boost velocity");
        assertTrue(!isOnCooldown(playerC, tridentC), "In-water riptide must not apply outside-water cooldown");
        assertTrue(packetsC.isEmpty(), "In-water riptide must not send cooldown packet, got " + packetsC);
    }

    private static void verifyWaterRefreshAcrossInventoryAndNoSpam(
            MinecraftServer server,
            ServerLevel overworld,
            ServerPlayer playerA,
            List<Integer> packetsA
    ) {
        prepareWaterPool(overworld, playerA, 0, 80, 0);
        ItemStack trident = createRiptideTrident(overworld.getServer());

        setInventorySlot(playerA, 0, trident);
        playerA.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        playerA.doTick();
        assertTrue(playerA.isInWaterOrRain(), "Player A should be in water for refresh checks");
        addCooldown(playerA, trident, 100);
        playerA.doTick();
        assertTrue(!isOnCooldown(playerA, trident), "Mainhand trident cooldown should clear in water");

        setInventorySlot(playerA, 0, ItemStack.EMPTY);
        playerA.setItemInHand(InteractionHand.OFF_HAND, trident);
        addCooldown(playerA, trident, 100);
        playerA.doTick();
        assertTrue(!isOnCooldown(playerA, trident), "Offhand trident cooldown should clear in water");

        playerA.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        setInventorySlot(playerA, 15, trident);
        addCooldown(playerA, trident, 100);
        playerA.doTick();
        assertTrue(!isOnCooldown(playerA, trident), "Inventory slot 15 trident cooldown should clear in water");

        packetsA.clear();
        for (int i = 0; i < 5; i++) {
            playerA.doTick();
        }
        assertTrue(packetsA.isEmpty(), "Expected 0 cooldown packets while idle in water, got " + packetsA);

        CommandCompat.executeAsServer(server, "/riptideoutsidewater config set player TesterA refresh false");
        addCooldown(playerA, trident, 100);
        playerA.doTick();
        assertTrue(isOnCooldown(playerA, trident), "Cooldown should remain active when player refresh override is false");
        clearCooldowns(playerA, trident);
    }

    private static void verifySparseOverrideResetAndPruning(MinecraftServer server) throws Exception {
        CommandCompat.executeAsServer(server, "/riptideoutsidewater config get player TesterA");
        CommandCompat.executeAsServer(server, "/riptideoutsidewater config get player TesterA allowed");
        CommandCompat.executeAsServer(server, "/riptideoutsidewater config get player TesterA cooldown");
        CommandCompat.executeAsServer(server, "/riptideoutsidewater config get player TesterA refresh");

        CommandCompat.executeAsServer(server, "/riptideoutsidewater config reset player TesterA cooldown");
        assertTrue(ROWGameHandler.getEffectiveCooldown(server, UUID_A) == 200,
                "Player A cooldown should inherit world default 200 after reset");
        assertTrue(!ROWGameHandler.getEffectiveRefresh(server, UUID_A),
                "Player A refresh override should still be false after partial cooldown reset");

        CommandCompat.executeAsServer(server, "/riptideoutsidewater config reset player TesterA");
        assertTrue(ROWGameHandler.getPlayerOverride(server, UUID_A) == null,
                "Player A override entry should be pruned after full reset");
        Path worldPath = RiptideOutsideWaterConfig.WORLD_CONFIG.resolvePath(server);
        String worldJson = new String(Files.readAllBytes(worldPath), StandardCharsets.UTF_8);
        assertTrue(!worldJson.contains(UUID_A.toString()),
                "World config JSON still contained pruned Player A UUID: " + worldJson);
    }

    private static void prepareDryAir(ServerLevel level, ServerPlayer player, int x, int y, int z) {
        BlockPos base = new BlockPos(x, y, z);
        for (int dy = -1; dy <= 2; dy++) {
            setBlock(level, base.offset(0, dy, 0), Blocks.AIR.defaultBlockState());
        }
        player.stopUsingItem();
        player.setPos(x + 0.5, y, z + 0.5);
        player.setDeltaMovement(0.0, 0.0, 0.0);
        //? if >=1.21.2 {
        player.setYRot(0.0f);
        player.setXRot(-45.0f);
        //?} else {
        /*player.yRot = 0.0f;
        player.xRot = -45.0f;
        *///?}
    }

    private static void prepareWaterPool(ServerLevel level, ServerPlayer player, int x, int y, int z) {
        setBlock(level, new BlockPos(x, y - 1, z), Blocks.STONE.defaultBlockState());
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx != 0 || dz != 0) {
                    setBlock(level, new BlockPos(x + dx, y, z + dz), Blocks.STONE.defaultBlockState());
                    setBlock(level, new BlockPos(x + dx, y + 1, z + dz), Blocks.STONE.defaultBlockState());
                }
            }
        }
        setBlock(level, new BlockPos(x, y, z), Blocks.WATER.defaultBlockState());
        setBlock(level, new BlockPos(x, y + 1, z), Blocks.WATER.defaultBlockState());
        player.stopUsingItem();
        player.setPos(x + 0.5, y, z + 0.5);
        player.setDeltaMovement(0.0, 0.0, 0.0);
    }

    private static void setBlock(ServerLevel level, BlockPos pos, BlockState state) {
        //? if >=26.1 {
        level.setBlock(pos, state, 3, 512);
        //?} else {
        /*level.setBlockAndUpdate(pos, state);
        *///?}
    }

    private static ServerLevel getOverworld(MinecraftServer server) {
        //? if >=1.21.2 {
        return server.overworld();
        //?} else {
        /*return server.getLevel(DimensionType.OVERWORLD);
        *///?}
    }

    private static ItemStack createRiptideTrident(MinecraftServer server) {
        ItemStack stack = new ItemStack(Items.TRIDENT);
        //? if >=1.21.2 {
        Holder<Enchantment> riptide = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.RIPTIDE);
        stack.enchant(riptide, 3);
        //?} else {
        /*stack.enchant(Enchantments.RIPTIDE, 3);
        *///?}
        return stack;
    }

    private static int useDuration(ItemStack stack, ServerPlayer player) {
        //? if >=1.21.2 {
        return Items.TRIDENT.getUseDuration(stack, player);
        //?} else {
        /*return Items.TRIDENT.getUseDuration(stack);
        *///?}
    }

    private static boolean useTridentConsumed(ServerLevel level, ServerPlayer player, InteractionHand hand) {
        //? if >=1.21.2 {
        InteractionResult result = Items.TRIDENT.use(level, player, hand);
        return result.consumesAction();
        //?} else {
        /*InteractionResultHolder<ItemStack> result = Items.TRIDENT.use(level, player, hand);
        return result.getResult() == InteractionResult.SUCCESS;
        *///?}
    }

    private static boolean isOnCooldown(ServerPlayer player, ItemStack stack) {
        //? if >=1.21.2 {
        return player.getCooldowns().isOnCooldown(stack);
        //?} else {
        /*return player.getCooldowns().isOnCooldown(stack.getItem());
        *///?}
    }

    private static void addCooldown(ServerPlayer player, ItemStack stack, int ticks) {
        //? if >=1.21.2 {
        player.getCooldowns().addCooldown(stack, ticks);
        //?} else {
        /*player.getCooldowns().addCooldown(stack.getItem(), ticks);
        *///?}
    }

    private static void clearCooldowns(ServerPlayer player, ItemStack stack) {
        //? if >=1.21.2 {
        player.getCooldowns().removeCooldown(player.getCooldowns().getCooldownGroup(stack));
        //?} else {
        /*player.getCooldowns().addCooldown(stack.getItem(), 0);
        *///?}
    }

    private static void setInventorySlot(ServerPlayer player, int slot, ItemStack stack) {
        //? if >=1.21.2 {
        player.getInventory().setItem(slot, stack);
        //?} else {
        /*player.inventory.setItem(slot, stack);
        *///?}
    }

    private static ServerPlayer createTestPlayer(
            MinecraftServer server,
            ServerLevel overworld,
            UUID uuid,
            String name,
            final List<Integer> cooldownDurations
    ) {
        GameProfile profile = new GameProfile(uuid, name);
        //? if >=1.21.2 {
        ServerPlayer player = new ServerPlayer(server, overworld, profile, ClientInformation.createDefault());
        player.connection = new ServerGamePacketListenerImpl(
                server,
                new Connection(PacketFlow.SERVERBOUND),
                player,
                CommonListenerCookie.createInitial(profile, false)
        ) {
            @Override
            public void send(Packet<?> packet) {
                recordPacket(packet, cooldownDurations);
            }

            @Override
            public void send(Packet<?> packet, ChannelFutureListener listener) {
                recordPacket(packet, cooldownDurations);
            }
        };
        player.setGameMode(GameType.SURVIVAL);
        return player;
        //?} else {
        /*ServerPlayer player = new ServerPlayer(server, overworld, profile, new ServerPlayerGameMode(overworld));
        player.connection = new ServerGamePacketListenerImpl(
                server,
                new Connection(PacketFlow.SERVERBOUND),
                player
        ) {
            @Override
            public void send(Packet<?> packet) {
                recordPacket(packet, cooldownDurations);
            }
        };
        player.setGameMode(GameType.SURVIVAL);
        return player;
        *///?}
    }

    private static void recordPacket(Packet<?> packet, List<Integer> cooldownDurations) {
        if (packet instanceof ClientboundCooldownPacket) {
            ClientboundCooldownPacket cp = (ClientboundCooldownPacket) packet;
            //? if >=1.21.2 {
            cooldownDurations.add(Integer.valueOf(cp.duration()));
            //?} else {
            /*try {
                FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
                cp.write(buf);
                buf.readVarInt();
                cooldownDurations.add(Integer.valueOf(buf.readVarInt()));
                buf.release();
            } catch (Exception e) {
                throw new RuntimeException("Failed to decode ClientboundCooldownPacket", e);
            }
            *///?}
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
