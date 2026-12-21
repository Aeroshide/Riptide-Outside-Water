package com.aeroshide.riptide_outside_water.test.mixin;

import com.aeroshide.riptide_outside_water.test.RiptideOutsideWaterTestClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class TestClientTickMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void onClientTick(CallbackInfo ci) {
        RiptideOutsideWaterTestClient.onTick((Minecraft) (Object) this);
    }
}
