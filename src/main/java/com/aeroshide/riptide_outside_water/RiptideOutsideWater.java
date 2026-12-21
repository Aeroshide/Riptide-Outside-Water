package com.aeroshide.riptide_outside_water;

import com.aeroshide.riptide_outside_water.command.RiptideOutsideWaterCommand;
import com.aeroshide.riptide_outside_water.config.RiptideOutsideWaterConfig;
import com.aeroshide.rose_bush.api.compat.NetworkingCompat;
import net.fabricmc.api.ModInitializer;
import net.minecraft.server.level.ServerPlayer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.function.Consumer;

public class RiptideOutsideWater implements ModInitializer {
    public static final String MOD_ID = "riptide_outside_water";
    public static final String CHANNEL_ALLOW_MOD = "allow_mod";
    public static final Logger LOG = LogManager.getLogger("RiptideOutsideWater");
    public static final String VERSION = /*$ version*/ "2.0.0";

    @Override
    public void onInitialize() {
        RiptideOutsideWaterConfig.init();
        NetworkingCompat.registerS2C(MOD_ID, CHANNEL_ALLOW_MOD);
        NetworkingCompat.onPlayerJoin(new Consumer<ServerPlayer>() {
            @Override
            public void accept(ServerPlayer player) {
                ROWGameHandler.syncPlayer(player);
            }
        });
        RiptideOutsideWaterCommand.register();
    }
}
