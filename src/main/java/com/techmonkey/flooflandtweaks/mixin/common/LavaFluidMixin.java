package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.lavaflow.LavaFlow;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.LavaFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lava Flow: lava speed and reach come from the settings, per dimension. */
@Mixin(LavaFluid.class)
public abstract class LavaFluidMixin {
    @Shadow
    private static boolean isFastLava(LevelReader level) {
        throw new AssertionError();
    }

    @Inject(method = "getTickDelay", at = @At("HEAD"), cancellable = true)
    private void floofland$lavaSpeed(LevelReader level, CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(LavaFlow.tickDelay(isFastLava(level)));
    }

    @Inject(method = "getDropOff", at = @At("HEAD"), cancellable = true)
    private void floofland$lavaReach(LevelReader level, CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(LavaFlow.dropOff(isFastLava(level)));
    }

    @Inject(method = "getSlopeFindDistance", at = @At("HEAD"), cancellable = true)
    private void floofland$lavaSlope(LevelReader level, CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(LavaFlow.slopeFindDistance(isFastLava(level)));
    }
}
