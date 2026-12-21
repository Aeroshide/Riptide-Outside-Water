package com.aeroshide.riptide_outside_water.mixin;

import com.aeroshide.riptide_outside_water.ROWGameHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;

//? if >=1.21.2 {
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//?} else {
/*import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}

@Mixin(TridentItem.class)
public abstract class TridentItemMixin {
    @Redirect(
            method = "use",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isInWaterOrRain()Z")
    )
    private boolean riptideOutsideWater$allowUseOutsideWater(Player player) {
        return player.isInWaterOrRain() || ROWGameHandler.canRiptideOutsideWater(player);
    }

    @Redirect(
            method = "releaseUsing",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isInWaterOrRain()Z")
    )
    private boolean riptideOutsideWater$allowReleaseOutsideWater(Player player) {
        return player.isInWaterOrRain() || ROWGameHandler.canRiptideOutsideWater(player);
    }

    @Inject(
            method = "releaseUsing",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;push(DDD)V")
    )
    private void riptideOutsideWater$applyCooldownOnLaunch(
            ItemStack stack,
            Level level,
            LivingEntity entity,
            int timeLeft,
            //? if >=1.21.2 {
            CallbackInfoReturnable<Boolean> cir
            //?} else {
            /*CallbackInfo ci
            *///?}
    ) {
        if (entity instanceof ServerPlayer && !entity.isInWaterOrRain()) {
            ROWGameHandler.applyOutsideWaterCooldown((ServerPlayer) entity, stack);
        }
    }
}
