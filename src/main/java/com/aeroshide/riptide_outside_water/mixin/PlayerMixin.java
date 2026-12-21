package com.aeroshide.riptide_outside_water.mixin;

import com.aeroshide.riptide_outside_water.ROWGameHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void riptideOutsideWater$refreshCooldownInWater(CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer) {
            ServerPlayer player = (ServerPlayer) (Object) this;
            if (player.isInWaterOrRain()) {
                ROWGameHandler.refreshTridentCooldowns(player);
            }
        }
    }
}
