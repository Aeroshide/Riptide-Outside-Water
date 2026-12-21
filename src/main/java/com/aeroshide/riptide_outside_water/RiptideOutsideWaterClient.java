package com.aeroshide.riptide_outside_water;

import com.aeroshide.rose_bush.api.compat.ClientNetworkingCompat;
import net.fabricmc.api.ClientModInitializer;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class RiptideOutsideWaterClient implements ClientModInitializer {
    private static volatile boolean clientAllowed = false;

    public static boolean isClientAllowed() {
        return clientAllowed;
    }

    @Override
    public void onInitializeClient() {
        ROWGameHandler.setClientAllowedSupplier(new BooleanSupplier() {
            @Override
            public boolean getAsBoolean() {
                return clientAllowed;
            }
        });

        ClientNetworkingCompat.registerClientReceiver(
                RiptideOutsideWater.MOD_ID,
                RiptideOutsideWater.CHANNEL_ALLOW_MOD,
                new Consumer<byte[]>() {
                    @Override
                    public void accept(byte[] data) {
                        clientAllowed = data != null && data.length > 0 && data[0] != 0;
                    }
                }
        );

        ClientNetworkingCompat.onClientDisconnect(new Runnable() {
            @Override
            public void run() {
                clientAllowed = false;
            }
        });
    }
}
