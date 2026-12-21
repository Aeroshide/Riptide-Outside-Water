package com.aeroshide.riptide_outside_water.command;

import com.aeroshide.riptide_outside_water.ROWGameHandler;
import com.aeroshide.riptide_outside_water.config.RiptideOutsideWaterConfig;
import com.aeroshide.riptide_outside_water.config.RiptideOutsideWaterConfig.PlayerOverride;
import com.aeroshide.rose_bush.api.compat.CommandCompat;
import com.aeroshide.rose_bush.api.compat.CommandRegistrar;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class RiptideOutsideWaterCommand {
    private RiptideOutsideWaterCommand() {
    }

    public static void register() {
        CommandCompat.register(new CommandRegistrar() {
            @Override
            public void register(CommandDispatcher<CommandSourceStack> dispatcher) {
                dispatcher.register(
                        CommandCompat.literal("riptideoutsidewater")
                                .requires(CommandCompat.requirePermission(2))
                                .executes(new Command<CommandSourceStack>() {
                                    @Override
                                    public int run(CommandContext<CommandSourceStack> ctx) {
                                        return showSummary(ctx);
                                    }
                                })
                                .then(CommandCompat.literal("config")
                                        .executes(new Command<CommandSourceStack>() {
                                            @Override
                                            public int run(CommandContext<CommandSourceStack> ctx) {
                                                return showSummary(ctx);
                                            }
                                        })
                                        .then(CommandCompat.literal("reload")
                                                .executes(new Command<CommandSourceStack>() {
                                                    @Override
                                                    public int run(CommandContext<CommandSourceStack> ctx) {
                                                        return reload(ctx);
                                                    }
                                                }))
                                        .then(CommandCompat.literal("get")
                                                .then(CommandCompat.literal("world")
                                                        .executes(new Command<CommandSourceStack>() {
                                                            @Override
                                                            public int run(CommandContext<CommandSourceStack> ctx) {
                                                                return showSummary(ctx);
                                                            }
                                                        })
                                                        .then(CommandCompat.literal("allowed")
                                                                .executes(new Command<CommandSourceStack>() {
                                                                    @Override
                                                                    public int run(CommandContext<CommandSourceStack> ctx) {
                                                                        return getWorldAllowed(ctx);
                                                                    }
                                                                }))
                                                        .then(CommandCompat.literal("cooldown")
                                                                .executes(new Command<CommandSourceStack>() {
                                                                    @Override
                                                                    public int run(CommandContext<CommandSourceStack> ctx) {
                                                                        return getWorldCooldown(ctx);
                                                                    }
                                                                }))
                                                        .then(CommandCompat.literal("refresh")
                                                                .executes(new Command<CommandSourceStack>() {
                                                                    @Override
                                                                    public int run(CommandContext<CommandSourceStack> ctx) {
                                                                        return getWorldRefresh(ctx);
                                                                    }
                                                                })))
                                                .then(CommandCompat.literal("player")
                                                        .then(CommandCompat.argument("target", CommandCompat.playerArgument())
                                                                .executes(new Command<CommandSourceStack>() {
                                                                    @Override
                                                                    public int run(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
                                                                        return getPlayer(ctx);
                                                                    }
                                                                })
                                                                .then(CommandCompat.literal("allowed")
                                                                        .executes(new Command<CommandSourceStack>() {
                                                                            @Override
                                                                            public int run(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
                                                                                return getPlayerAllowed(ctx);
                                                                            }
                                                                        }))
                                                                .then(CommandCompat.literal("cooldown")
                                                                        .executes(new Command<CommandSourceStack>() {
                                                                            @Override
                                                                            public int run(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
                                                                                return getPlayerCooldown(ctx);
                                                                            }
                                                                        }))
                                                                .then(CommandCompat.literal("refresh")
                                                                        .executes(new Command<CommandSourceStack>() {
                                                                            @Override
                                                                            public int run(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
                                                                                return getPlayerRefresh(ctx);
                                                                            }
                                                                        })))))
                                        .then(CommandCompat.literal("set")
                                                .then(CommandCompat.literal("world")
                                                        .then(CommandCompat.literal("allowed")
                                                                .then(CommandCompat.argument("value", CommandCompat.boolArgument())
                                                                        .executes(new Command<CommandSourceStack>() {
                                                                            @Override
                                                                            public int run(CommandContext<CommandSourceStack> ctx) {
                                                                                return setWorldAllowed(ctx, CommandCompat.getBool(ctx, "value"));
                                                                            }
                                                                        })))
                                                        .then(CommandCompat.literal("cooldown")
                                                                .then(CommandCompat.argument("ticks", CommandCompat.integerArgument(0))
                                                                        .executes(new Command<CommandSourceStack>() {
                                                                            @Override
                                                                            public int run(CommandContext<CommandSourceStack> ctx) {
                                                                                return setWorldCooldown(ctx, CommandCompat.getInteger(ctx, "ticks"));
                                                                            }
                                                                        })))
                                                        .then(CommandCompat.literal("refresh")
                                                                .then(CommandCompat.argument("value", CommandCompat.boolArgument())
                                                                        .executes(new Command<CommandSourceStack>() {
                                                                            @Override
                                                                            public int run(CommandContext<CommandSourceStack> ctx) {
                                                                                return setWorldRefresh(ctx, CommandCompat.getBool(ctx, "value"));
                                                                            }
                                                                        }))))
                                                .then(CommandCompat.literal("player")
                                                        .then(CommandCompat.argument("target", CommandCompat.playerArgument())
                                                                .then(CommandCompat.literal("allowed")
                                                                        .then(CommandCompat.argument("value", CommandCompat.boolArgument())
                                                                                .executes(new Command<CommandSourceStack>() {
                                                                                    @Override
                                                                                    public int run(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
                                                                                        return setPlayerAllowed(ctx, Boolean.valueOf(CommandCompat.getBool(ctx, "value")));
                                                                                    }
                                                                                })))
                                                                .then(CommandCompat.literal("cooldown")
                                                                        .then(CommandCompat.argument("ticks", CommandCompat.integerArgument(0))
                                                                                .executes(new Command<CommandSourceStack>() {
                                                                                    @Override
                                                                                    public int run(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
                                                                                        return setPlayerCooldown(ctx, Integer.valueOf(CommandCompat.getInteger(ctx, "ticks")));
                                                                                    }
                                                                                })))
                                                                .then(CommandCompat.literal("refresh")
                                                                        .then(CommandCompat.argument("value", CommandCompat.boolArgument())
                                                                                .executes(new Command<CommandSourceStack>() {
                                                                                    @Override
                                                                                    public int run(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
                                                                                        return setPlayerRefresh(ctx, Boolean.valueOf(CommandCompat.getBool(ctx, "value")));
                                                                                    }
                                                                                }))))))
                                        .then(CommandCompat.literal("reset")
                                                .then(CommandCompat.literal("player")
                                                        .then(CommandCompat.argument("target", CommandCompat.playerArgument())
                                                                .executes(new Command<CommandSourceStack>() {
                                                                    @Override
                                                                    public int run(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
                                                                        return resetPlayer(ctx);
                                                                    }
                                                                })
                                                                .then(CommandCompat.literal("allowed")
                                                                        .executes(new Command<CommandSourceStack>() {
                                                                            @Override
                                                                            public int run(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
                                                                                return setPlayerAllowed(ctx, null);
                                                                            }
                                                                        }))
                                                                .then(CommandCompat.literal("cooldown")
                                                                        .executes(new Command<CommandSourceStack>() {
                                                                            @Override
                                                                            public int run(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
                                                                                return setPlayerCooldown(ctx, null);
                                                                            }
                                                                        }))
                                                                .then(CommandCompat.literal("refresh")
                                                                        .executes(new Command<CommandSourceStack>() {
                                                                            @Override
                                                                            public int run(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
                                                                                return setPlayerRefresh(ctx, null);
                                                                            }
                                                                        }))))))
                );
            }
        });
    }

    private static int showSummary(CommandContext<CommandSourceStack> ctx) {
        MinecraftServer server = CommandCompat.getServer(ctx);
        boolean allowed = RiptideOutsideWaterConfig.WORLD_ALLOWED.get(server).booleanValue();
        int cooldown = RiptideOutsideWaterConfig.WORLD_APPLIED_COOLDOWN.get(server).intValue();
        boolean refresh = RiptideOutsideWaterConfig.WORLD_REFRESH.get(server).booleanValue();
        int overrides = ROWGameHandler.getOverrideCount(server);
        CommandCompat.sendSuccessTranslatable(ctx, "riptide_outside_water.command.summary", false,
                String.valueOf(allowed), String.valueOf(cooldown), String.valueOf(refresh), String.valueOf(overrides));
        return 1;
    }

    private static int getWorldAllowed(CommandContext<CommandSourceStack> ctx) {
        MinecraftServer server = CommandCompat.getServer(ctx);
        boolean allowed = RiptideOutsideWaterConfig.WORLD_ALLOWED.get(server).booleanValue();
        CommandCompat.sendSuccessTranslatable(ctx, "riptide_outside_water.command.allowed.get", false, String.valueOf(allowed));
        return 1;
    }

    private static int setWorldAllowed(CommandContext<CommandSourceStack> ctx, boolean value) {
        MinecraftServer server = CommandCompat.getServer(ctx);
        RiptideOutsideWaterConfig.WORLD_ALLOWED.set(server, Boolean.valueOf(value));
        RiptideOutsideWaterConfig.WORLD_CONFIG.save(server);
        ROWGameHandler.syncAllPlayers(server);
        CommandCompat.sendSuccessTranslatable(ctx, "riptide_outside_water.command.allowed.set", true, String.valueOf(value));
        return 1;
    }

    private static int getWorldCooldown(CommandContext<CommandSourceStack> ctx) {
        MinecraftServer server = CommandCompat.getServer(ctx);
        int ticks = RiptideOutsideWaterConfig.WORLD_APPLIED_COOLDOWN.get(server).intValue();
        CommandCompat.sendSuccessTranslatable(ctx, "riptide_outside_water.command.cooldown.get", false, String.valueOf(ticks));
        return 1;
    }

    private static int setWorldCooldown(CommandContext<CommandSourceStack> ctx, int ticks) {
        MinecraftServer server = CommandCompat.getServer(ctx);
        RiptideOutsideWaterConfig.WORLD_APPLIED_COOLDOWN.set(server, Integer.valueOf(ticks));
        RiptideOutsideWaterConfig.WORLD_CONFIG.save(server);
        int applied = RiptideOutsideWaterConfig.WORLD_APPLIED_COOLDOWN.get(server).intValue();
        CommandCompat.sendSuccessTranslatable(ctx, "riptide_outside_water.command.cooldown.set", true, String.valueOf(applied));
        return 1;
    }

    private static int getWorldRefresh(CommandContext<CommandSourceStack> ctx) {
        MinecraftServer server = CommandCompat.getServer(ctx);
        boolean refresh = RiptideOutsideWaterConfig.WORLD_REFRESH.get(server).booleanValue();
        CommandCompat.sendSuccessTranslatable(ctx, "riptide_outside_water.command.refresh.get", false, String.valueOf(refresh));
        return 1;
    }

    private static int setWorldRefresh(CommandContext<CommandSourceStack> ctx, boolean value) {
        MinecraftServer server = CommandCompat.getServer(ctx);
        RiptideOutsideWaterConfig.WORLD_REFRESH.set(server, Boolean.valueOf(value));
        RiptideOutsideWaterConfig.WORLD_CONFIG.save(server);
        CommandCompat.sendSuccessTranslatable(ctx, "riptide_outside_water.command.refresh.set", true, String.valueOf(value));
        return 1;
    }

    private static int getPlayer(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        MinecraftServer server = CommandCompat.getServer(ctx);
        ServerPlayer target = CommandCompat.getPlayer(ctx, "target");
        PlayerOverride override = ROWGameHandler.getPlayerOverride(server, target.getUUID());
        boolean allowed = ROWGameHandler.isAllowed(server, target.getUUID());
        int cooldown = ROWGameHandler.getEffectiveCooldown(server, target.getUUID());
        boolean refresh = ROWGameHandler.getEffectiveRefresh(server, target.getUUID());
        String allowedSource = (override != null && override.allowed != null) ? "override" : "world";
        String cooldownSource = (override != null && override.appliedCooldown != null) ? "override" : "world";
        String refreshSource = (override != null && override.refresh != null) ? "override" : "world";
        CommandCompat.sendSuccessTranslatable(ctx, "riptide_outside_water.command.player.get", false,
                target.getScoreboardName(),
                String.valueOf(allowed), allowedSource,
                String.valueOf(cooldown), cooldownSource,
                String.valueOf(refresh), refreshSource);
        return 1;
    }

    private static int getPlayerAllowed(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        MinecraftServer server = CommandCompat.getServer(ctx);
        ServerPlayer target = CommandCompat.getPlayer(ctx, "target");
        PlayerOverride override = ROWGameHandler.getPlayerOverride(server, target.getUUID());
        boolean allowed = ROWGameHandler.isAllowed(server, target.getUUID());
        String source = (override != null && override.allowed != null) ? "override" : "world";
        CommandCompat.sendSuccessTranslatable(ctx, "riptide_outside_water.command.player.allowed.get", false,
                target.getScoreboardName(), String.valueOf(allowed), source);
        return 1;
    }

    private static int getPlayerCooldown(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        MinecraftServer server = CommandCompat.getServer(ctx);
        ServerPlayer target = CommandCompat.getPlayer(ctx, "target");
        PlayerOverride override = ROWGameHandler.getPlayerOverride(server, target.getUUID());
        int cooldown = ROWGameHandler.getEffectiveCooldown(server, target.getUUID());
        String source = (override != null && override.appliedCooldown != null) ? "override" : "world";
        CommandCompat.sendSuccessTranslatable(ctx, "riptide_outside_water.command.player.cooldown.get", false,
                target.getScoreboardName(), String.valueOf(cooldown), source);
        return 1;
    }

    private static int getPlayerRefresh(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        MinecraftServer server = CommandCompat.getServer(ctx);
        ServerPlayer target = CommandCompat.getPlayer(ctx, "target");
        PlayerOverride override = ROWGameHandler.getPlayerOverride(server, target.getUUID());
        boolean refresh = ROWGameHandler.getEffectiveRefresh(server, target.getUUID());
        String source = (override != null && override.refresh != null) ? "override" : "world";
        CommandCompat.sendSuccessTranslatable(ctx, "riptide_outside_water.command.player.refresh.get", false,
                target.getScoreboardName(), String.valueOf(refresh), source);
        return 1;
    }

    private static int setPlayerAllowed(CommandContext<CommandSourceStack> ctx, Boolean value) throws CommandSyntaxException {
        MinecraftServer server = CommandCompat.getServer(ctx);
        ServerPlayer target = CommandCompat.getPlayer(ctx, "target");
        ROWGameHandler.setPlayerAllowed(server, target.getUUID(), value);
        ROWGameHandler.syncPlayer(target);
        if (value == null) {
            CommandCompat.sendSuccessTranslatable(ctx, "riptide_outside_water.command.player.allowed.reset", true, target.getScoreboardName());
        } else {
            CommandCompat.sendSuccessTranslatable(ctx, "riptide_outside_water.command.player.allowed.set", true, target.getScoreboardName(), String.valueOf(value));
        }
        return 1;
    }

    private static int setPlayerCooldown(CommandContext<CommandSourceStack> ctx, Integer value) throws CommandSyntaxException {
        MinecraftServer server = CommandCompat.getServer(ctx);
        ServerPlayer target = CommandCompat.getPlayer(ctx, "target");
        ROWGameHandler.setPlayerCooldown(server, target.getUUID(), value);
        if (value == null) {
            CommandCompat.sendSuccessTranslatable(ctx, "riptide_outside_water.command.player.cooldown.reset", true, target.getScoreboardName());
        } else {
            CommandCompat.sendSuccessTranslatable(ctx, "riptide_outside_water.command.player.cooldown.set", true, target.getScoreboardName(), String.valueOf(value));
        }
        return 1;
    }

    private static int setPlayerRefresh(CommandContext<CommandSourceStack> ctx, Boolean value) throws CommandSyntaxException {
        MinecraftServer server = CommandCompat.getServer(ctx);
        ServerPlayer target = CommandCompat.getPlayer(ctx, "target");
        ROWGameHandler.setPlayerRefresh(server, target.getUUID(), value);
        if (value == null) {
            CommandCompat.sendSuccessTranslatable(ctx, "riptide_outside_water.command.player.refresh.reset", true, target.getScoreboardName());
        } else {
            CommandCompat.sendSuccessTranslatable(ctx, "riptide_outside_water.command.player.refresh.set", true, target.getScoreboardName(), String.valueOf(value));
        }
        return 1;
    }

    private static int resetPlayer(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        MinecraftServer server = CommandCompat.getServer(ctx);
        ServerPlayer target = CommandCompat.getPlayer(ctx, "target");
        ROWGameHandler.resetPlayer(server, target.getUUID());
        ROWGameHandler.syncPlayer(target);
        CommandCompat.sendSuccessTranslatable(ctx, "riptide_outside_water.command.player.reset", true, target.getScoreboardName());
        return 1;
    }

    private static int reload(CommandContext<CommandSourceStack> ctx) {
        MinecraftServer server = CommandCompat.getServer(ctx);
        RiptideOutsideWaterConfig.WORLD_CONFIG.reload(server);
        ROWGameHandler.syncAllPlayers(server);
        boolean allowed = RiptideOutsideWaterConfig.WORLD_ALLOWED.get(server).booleanValue();
        int cooldown = RiptideOutsideWaterConfig.WORLD_APPLIED_COOLDOWN.get(server).intValue();
        boolean refresh = RiptideOutsideWaterConfig.WORLD_REFRESH.get(server).booleanValue();
        CommandCompat.sendSuccessTranslatable(ctx, "riptide_outside_water.command.reload", true,
                String.valueOf(allowed), String.valueOf(cooldown), String.valueOf(refresh));
        return 1;
    }
}
