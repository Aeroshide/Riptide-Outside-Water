package com.aeroshide.riptide_outside_water.test;

import com.aeroshide.riptide_outside_water.RiptideOutsideWaterClient;
import com.aeroshide.rose_bush.api.compat.CommandCompat;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

//? if >=1.21.2 {
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.Enchantment;
//?} else {
/*import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.level.dimension.DimensionType;
*///?}

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


// WARN: AI GENERATED TEST
public final class RiptideOutsideWaterTestClient {
    private static final boolean ENABLED = Boolean.getBoolean("riptide_outside_water.test.client");
    private static final int MAX_TICKS = 3600;

    private enum Phase {
        WAIT_TITLE,
        WAIT_CREATE_SCREEN,
        WAIT_IN_WORLD_AND_HANDSHAKE,
        PREPARE_DRY_LAUNCH,
        WAIT_EQUIPPED,
        CLIENT_USE_TRIDENT,
        CLIENT_HOLD_AND_RELEASE,
        VERIFY_DRY_LAUNCH,
        PREPARE_WATER_REFRESH,
        VERIFY_WATER_REFRESH,
        TRIGGER_DENY,
        VERIFY_DENY,
        TRIGGER_REALLOW,
        VERIFY_REALLOW,
        WAIT_DISCONNECT,
        STOPPING,
        DONE
    }

    private static Phase phase = Phase.WAIT_TITLE;
    private static int totalTicks = 0;
    private static int phaseTicks = 0;
    private static int baseX = 0;
    private static int baseZ = 0;
    private static volatile int serverUseTicks = 0;
    private static double startX;
    private static double startY;
    private static double startZ;
    private static boolean sawSpinAttack = false;
    private static boolean sawCooldownOnClient = false;
    private static ItemStack trackedTrident = ItemStack.EMPTY;

    private RiptideOutsideWaterTestClient() {
    }

    public static void onTick(Minecraft mc) {
        if (!ENABLED || phase == Phase.DONE) {
            return;
        }
        totalTicks++;
        phaseTicks++;

        if (phase == Phase.STOPPING) {
            if (phaseTicks >= 5) {
                phase = Phase.DONE;
                mc.stop();
            }
            return;
        }

        if (totalTicks > MAX_TICKS) {
            fail("Timeout after " + totalTicks + " ticks in phase " + phase);
            return;
        }

        try {
            tickStateMachine(mc);
        } catch (Throwable t) {
            t.printStackTrace();
            fail(t.getClass().getSimpleName() + ": " + t.getMessage());
        }
    }

    private static void tickStateMachine(Minecraft mc) {
        Screen screen = getScreen(mc);
        IntegratedServer server = mc.getSingleplayerServer();

        switch (phase) {
            case WAIT_TITLE:
                if (!hasOverlay(mc) && screen instanceof TitleScreen) {
                    assertTrue(!RiptideOutsideWaterClient.isClientAllowed(),
                            "Expected clientAllowed=false on TitleScreen before joining world");
                    log("Reached TitleScreen; opening CreateWorldScreen");
                    openCreateWorldScreen(mc);
                    enter(Phase.WAIT_CREATE_SCREEN);
                }
                break;

            case WAIT_CREATE_SCREEN:
                if (screen instanceof CreateWorldScreen && phaseTicks >= 2) {
                    AbstractButton createBtn = findButtonExact(screen, I18n.get("selectWorld.create"));
                    log("Clicking Create New World");
                    pressButton(createBtn);
                    enter(Phase.WAIT_IN_WORLD_AND_HANDSHAKE);
                }
                break;

            case WAIT_IN_WORLD_AND_HANDSHAKE:
                if (server != null && mc.player != null && mc.level != null && screen == null) {
                    if (RiptideOutsideWaterClient.isClientAllowed()) {
                        log("S2C handshake verified on join: clientAllowed=true");
                        enter(Phase.PREPARE_DRY_LAUNCH);
                    } else if (phaseTicks > 200) {
                        throw new AssertionError("Did not receive S2C allow_mod=true handshake within 200 ticks");
                    }
                }
                break;

            case PREPARE_DRY_LAUNCH: {
                final UUID playerUuid = mc.player.getUUID();
                baseX = (int) Math.floor(getX(mc.player));
                baseZ = (int) Math.floor(getZ(mc.player));
                final int tx = baseX;
                final int tz = baseZ;
                serverUseTicks = 0;
                server.execute(new Runnable() {
                    @Override
                    public void run() {
                        ServerPlayer sp = server.getPlayerList().getPlayer(playerUuid);
                        if (sp == null) {
                            return;
                        }
                        ServerLevel overworld = getOverworld(server);
                        int y = 200;
                        setBlock(overworld, new BlockPos(tx, y - 1, tz), Blocks.STONE.defaultBlockState());
                        for (int dy = 0; dy <= 3; dy++) {
                            setBlock(overworld, new BlockPos(tx, y + dy, tz), Blocks.AIR.defaultBlockState());
                        }
                        sp.setGameMode(GameType.SURVIVAL);
                        sp.teleportTo(tx + 0.5, y, tz + 0.5);
                        sp.setDeltaMovement(0.0, 0.0, 0.0);
                        setRotation(sp, 0.0f, -35.0f);
                        ItemStack trident = createRiptideTrident(server);
                        setInventorySlot(sp, 0, trident);
                        sp.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
                    }
                });
                enter(Phase.WAIT_EQUIPPED);
                break;
            }

            case WAIT_EQUIPPED:
                if (phaseTicks >= 5 && mc.player != null) {
                    ItemStack main = mc.player.getItemInHand(InteractionHand.MAIN_HAND);
                    ItemStack off = mc.player.getItemInHand(InteractionHand.OFF_HAND);
                    if (main.getItem() == Items.TRIDENT && off.getItem() == Items.SHIELD && !mc.player.isInWaterOrRain()) {
                        trackedTrident = main.copy();
                        setRotation(mc.player, 0.0f, -35.0f);
                        enter(Phase.CLIENT_USE_TRIDENT);
                    } else if (phaseTicks > 100) {
                        throw new AssertionError("Equipped items did not sync to client (main=" + main + ", off=" + off + ")");
                    }
                }
                break;

            case CLIENT_USE_TRIDENT:
                setUseKeyDown(mc, true);
                useItemClient(mc);
                assertTrue(mc.player.isUsingItem(), "Client player should be using trident despite offhand shield");
                assertTrue(mc.player.getUsedItemHand() == InteractionHand.MAIN_HAND,
                        "Client player used wrong hand: " + mc.player.getUsedItemHand());
                log("Live offhand priority passed: MAIN_HAND trident active over OFF_HAND shield");
                enter(Phase.CLIENT_HOLD_AND_RELEASE);
                break;

            case CLIENT_HOLD_AND_RELEASE: {
                assertTrue(mc.player.isUsingItem() && mc.player.getUsedItemHand() == InteractionHand.MAIN_HAND,
                        "Player stopped using MAIN_HAND trident before release");
                final UUID holdUuid = mc.player.getUUID();
                server.execute(new Runnable() {
                    @Override
                    public void run() {
                        ServerPlayer sp = server.getPlayerList().getPlayer(holdUuid);
                        if (sp != null && sp.isUsingItem()) {
                            serverUseTicks = sp.getTicksUsingItem();
                        }
                    }
                });
                if (phaseTicks >= 15 && serverUseTicks >= 12) {
                    setUseKeyDown(mc, false);
                    startX = getX(mc.player);
                    startY = getY(mc.player);
                    startZ = getZ(mc.player);
                    sawSpinAttack = false;
                    sawCooldownOnClient = false;
                    mc.gameMode.releaseUsingItem(mc.player);
                    enter(Phase.VERIFY_DRY_LAUNCH);
                } else if (phaseTicks > 120) {
                    throw new AssertionError("Server player did not reach 12 use ticks (serverUseTicks=" + serverUseTicks + ")");
                }
                break;
            }

            case VERIFY_DRY_LAUNCH: {
                if (mc.player.isAutoSpinAttack()) {
                    sawSpinAttack = true;
                }
                if (isOnCooldown(mc.player, trackedTrident)) {
                    sawCooldownOnClient = true;
                }
                double dx = getX(mc.player) - startX;
                double dy = getY(mc.player) - startY;
                double dz = getZ(mc.player) - startZ;
                double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (sawCooldownOnClient && (sawSpinAttack || dist > 0.5)) {
                    log("Live dry riptide launch passed: dist=" + String.format("%.2f", dist)
                            + ", spinAttack=" + sawSpinAttack + ", clientCooldown=true");
                    enter(Phase.PREPARE_WATER_REFRESH);
                } else if (phaseTicks > 40) {
                    throw new AssertionError("Live dry launch failed: dist=" + dist
                            + ", spinAttack=" + sawSpinAttack + ", clientCooldown=" + sawCooldownOnClient);
                }
                break;
            }

            case PREPARE_WATER_REFRESH: {
                final UUID playerUuid = mc.player.getUUID();
                final int tx = baseX;
                final int tz = baseZ;
                server.execute(new Runnable() {
                    @Override
                    public void run() {
                        ServerPlayer sp = server.getPlayerList().getPlayer(playerUuid);
                        if (sp == null) {
                            return;
                        }
                        ServerLevel overworld = getOverworld(server);
                        int y = 190;
                        setBlock(overworld, new BlockPos(tx, y - 1, tz), Blocks.STONE.defaultBlockState());
                        for (int dx = -1; dx <= 1; dx++) {
                            for (int dz = -1; dz <= 1; dz++) {
                                if (dx != 0 || dz != 0) {
                                    setBlock(overworld, new BlockPos(tx + dx, y, tz + dz), Blocks.STONE.defaultBlockState());
                                    setBlock(overworld, new BlockPos(tx + dx, y + 1, tz + dz), Blocks.STONE.defaultBlockState());
                                }
                            }
                        }
                        setBlock(overworld, new BlockPos(tx, y, tz), Blocks.WATER.defaultBlockState());
                        setBlock(overworld, new BlockPos(tx, y + 1, tz), Blocks.WATER.defaultBlockState());
                        ItemStack trident = createRiptideTrident(server);
                        setInventorySlot(sp, 0, ItemStack.EMPTY);
                        sp.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                        setInventorySlot(sp, 15, trident);
                        sp.teleportTo(tx + 0.5, y, tz + 0.5);
                        sp.setDeltaMovement(0.0, 0.0, 0.0);
                    }
                });
                enter(Phase.VERIFY_WATER_REFRESH);
                break;
            }

            case VERIFY_WATER_REFRESH:
                if (phaseTicks >= 3 && !isOnCooldown(mc.player, trackedTrident)) {
                    log("Live inventory slot 15 water cooldown refresh passed");
                    enter(Phase.TRIGGER_DENY);
                } else if (phaseTicks > 60) {
                    throw new AssertionError("Client trident cooldown did not clear after touching water with trident in slot 15");
                }
                break;

            case TRIGGER_DENY: {
                final String name = mc.player.getScoreboardName();
                final UUID playerUuid = mc.player.getUUID();
                final int tx = baseX;
                final int tz = baseZ;
                server.execute(new Runnable() {
                    @Override
                    public void run() {
                        ServerPlayer sp = server.getPlayerList().getPlayer(playerUuid);
                        if (sp != null) {
                            ServerLevel overworld = getOverworld(server);
                            setBlock(overworld, new BlockPos(tx, 199, tz), Blocks.STONE.defaultBlockState());
                            for (int dy = 0; dy <= 3; dy++) {
                                setBlock(overworld, new BlockPos(tx, 200 + dy, tz), Blocks.AIR.defaultBlockState());
                            }
                            sp.teleportTo(tx + 0.5, 200.0, tz + 0.5);
                            sp.setDeltaMovement(0.0, 0.0, 0.0);
                            setInventorySlot(sp, 15, ItemStack.EMPTY);
                            setInventorySlot(sp, 0, createRiptideTrident(server));
                        }
                        CommandCompat.executeAsServer(server, "/riptideoutsidewater config set player " + name + " allowed false");
                    }
                });
                enter(Phase.VERIFY_DENY);
                break;
            }

            case VERIFY_DENY:
                if (phaseTicks >= 5 && !RiptideOutsideWaterClient.isClientAllowed()
                        && mc.player.getItemInHand(InteractionHand.MAIN_HAND).getItem() == Items.TRIDENT
                        && !mc.player.isInWaterOrRain()) {
                    assertTrue(!useTridentRaw(mc), "Client dry trident use should FAIL after mid-session deny packet");
                    log("Live mid-session S2C deny push passed");
                    enter(Phase.TRIGGER_REALLOW);
                } else if (phaseTicks > 80) {
                    throw new AssertionError("Client did not receive mid-session deny packet (clientAllowed="
                            + RiptideOutsideWaterClient.isClientAllowed() + ")");
                }
                break;

            case TRIGGER_REALLOW: {
                final String name = mc.player.getScoreboardName();
                server.execute(new Runnable() {
                    @Override
                    public void run() {
                        CommandCompat.executeAsServer(server, "/riptideoutsidewater config set player " + name + " allowed true");
                    }
                });
                enter(Phase.VERIFY_REALLOW);
                break;
            }

            case VERIFY_REALLOW:
                if (RiptideOutsideWaterClient.isClientAllowed()) {
                    log("Live mid-session S2C re-allow push passed; disconnecting");
                    disconnectWorld(mc);
                    enter(Phase.WAIT_DISCONNECT);
                } else if (phaseTicks > 80) {
                    throw new AssertionError("Client did not receive mid-session re-allow packet");
                }
                break;

            case WAIT_DISCONNECT:
                if (server == null && screen instanceof TitleScreen) {
                    assertTrue(!RiptideOutsideWaterClient.isClientAllowed(),
                            "Expected clientAllowed reset to false after disconnect");
                    log("Disconnect reset passed");
                    pass();
                }
                break;

            default:
                break;
        }
    }

    private static void enter(Phase next) {
        phase = next;
        phaseTicks = 0;
    }

    private static void pass() {
        log("RIPTIDE_OUTSIDE_WATER_CLIENT_TEST_PASSED");
        System.out.flush();
        enter(Phase.STOPPING);
    }

    private static void fail(String message) {
        log("RIPTIDE_OUTSIDE_WATER_CLIENT_TEST_FAILED: " + message);
        System.out.flush();
        enter(Phase.STOPPING);
    }

    private static void log(String message) {
        System.out.println("[ROW-ClientTest] " + message);
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static ServerLevel getOverworld(IntegratedServer server) {
        //? if >=1.21.2 {
        return server.overworld();
        //?} else {
        /*return server.getLevel(DimensionType.OVERWORLD);
        *///?}
    }

    private static void setBlock(ServerLevel level, BlockPos pos, BlockState state) {
        //? if >=26.1 {
        level.setBlock(pos, state, 3, 512);
        //?} else {
        /*level.setBlockAndUpdate(pos, state);
        *///?}
    }

    private static ItemStack createRiptideTrident(IntegratedServer server) {
        ItemStack stack = new ItemStack(Items.TRIDENT);
        //? if >=1.21.2 {
        Holder<Enchantment> riptide = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.RIPTIDE);
        stack.enchant(riptide, 3);
        //?} else {
        /*stack.enchant(Enchantments.RIPTIDE, 3);
        *///?}
        return stack;
    }

    private static void setInventorySlot(net.minecraft.world.entity.player.Player player, int slot, ItemStack stack) {
        //? if >=1.21.2 {
        player.getInventory().setItem(slot, stack);
        //?} else {
        /*player.inventory.setItem(slot, stack);
        *///?}
    }

    private static boolean isOnCooldown(net.minecraft.world.entity.player.Player player, ItemStack stack) {
        //? if >=1.21.2 {
        return player.getCooldowns().isOnCooldown(stack);
        //?} else {
        /*return player.getCooldowns().isOnCooldown(stack.getItem());
        *///?}
    }

    private static void setRotation(net.minecraft.world.entity.Entity entity, float yaw, float pitch) {
        //? if >=1.21.2 {
        entity.setYRot(yaw);
        entity.setXRot(pitch);
        //?} else {
        /*entity.yRot = yaw;
        entity.xRot = pitch;
        *///?}
    }

    private static double getX(net.minecraft.world.entity.Entity entity) {
        //? if >=1.21.2 {
        return entity.getX();
        //?} else {
        /*return entity.x;
        *///?}
    }

    private static double getY(net.minecraft.world.entity.Entity entity) {
        //? if >=1.21.2 {
        return entity.getY();
        //?} else {
        /*return entity.y;
        *///?}
    }

    private static double getZ(net.minecraft.world.entity.Entity entity) {
        //? if >=1.21.2 {
        return entity.getZ();
        //?} else {
        /*return entity.z;
        *///?}
    }

    private static void setUseKeyDown(Minecraft mc, boolean down) {
        //? if >=1.21.2 {
        mc.options.keyUse.setDown(down);
        //?} else {
        /*KeyMapping.set(mc.options.keyUse.getDefaultKey(), down);
        *///?}
    }

    private static void useItemClient(Minecraft mc) {
        //? if >=1.21.2 {
        mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        //?} else {
        /*mc.gameMode.useItem(mc.player, mc.level, InteractionHand.MAIN_HAND);
        *///?}
    }

    private static boolean useTridentRaw(Minecraft mc) {
        //? if >=1.21.2 {
        InteractionResult result = Items.TRIDENT.use(mc.level, mc.player, InteractionHand.MAIN_HAND);
        return result.consumesAction();
        //?} else {
        /*InteractionResultHolder<ItemStack> result = Items.TRIDENT.use(mc.level, mc.player, InteractionHand.MAIN_HAND);
        return result.getResult() == InteractionResult.SUCCESS;
        *///?}
    }

    private static Screen getScreen(Minecraft mc) {
        //? if >=26.2 {
        return mc.gui.screen();
        //?} else {
        /*return mc.screen;
        *///?}
    }

    private static boolean hasOverlay(Minecraft mc) {
        //? if >=26.2 {
        return mc.gui.overlay() != null;
        //?} else {
        /*return mc.getOverlay() != null;
        *///?}
    }

    private static void openCreateWorldScreen(Minecraft mc) {
        //? if >=1.21.2 {
        CreateWorldScreen.openFresh(mc, new Runnable() {
            @Override
            public void run() {
            }
        });
        //?} else {
        /*mc.setScreen(new CreateWorldScreen(null));
        *///?}
    }

    private static void disconnectWorld(Minecraft mc) {
        //? if >=1.21.2 {
        mc.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);
        //?} else {
        /*if (mc.level != null) {
            mc.level.disconnect();
        }
        mc.clearLevel();
        mc.setScreen(new TitleScreen());
        *///?}
    }

    private static void pressButton(AbstractButton button) {
        //? if >=1.21.2 {
        button.onPress(new MouseButtonInfo(0, 0));
        //?} else {
        /*button.onPress();
        *///?}
    }

    private static String getWidgetText(AbstractWidget widget) {
        //? if >=1.21.2 {
        return widget.getMessage().getString();
        //?} else {
        /*return widget.getMessage();
        *///?}
    }

    private static void collectButtons(ContainerEventHandler container, List<AbstractButton> out) {
        List<? extends GuiEventListener> children = container.children();
        for (int i = 0; i < children.size(); i++) {
            GuiEventListener child = children.get(i);
            if (child instanceof AbstractButton) {
                out.add((AbstractButton) child);
            }
            if (child instanceof ContainerEventHandler) {
                collectButtons((ContainerEventHandler) child, out);
            }
        }
    }

    private static AbstractButton findButtonExact(Screen screen, String expected) {
        List<AbstractButton> buttons = new ArrayList<AbstractButton>();
        collectButtons(screen, buttons);
        StringBuilder labels = new StringBuilder();
        for (int i = 0; i < buttons.size(); i++) {
            AbstractButton button = buttons.get(i);
            String text = getWidgetText(button);
            if (i > 0) {
                labels.append(", ");
            }
            labels.append("'").append(text).append("'");
            if (expected.equals(text)) {
                return button;
            }
        }
        throw new AssertionError("Button '" + expected + "' not found on " + screen.getClass().getSimpleName() + "; available: [" + labels + "]");
    }
}
