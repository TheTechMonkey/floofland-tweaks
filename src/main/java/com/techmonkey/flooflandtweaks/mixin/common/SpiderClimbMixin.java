package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.mobtweaks.MobTweaks;
import net.minecraft.world.entity.monster.spider.Spider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Wet spiders can't climb: no wall climbing while in water or rain (cave spiders too). */
@Mixin(Spider.class)
public abstract class SpiderClimbMixin {
    @Inject(method = "onClimbable", at = @At("HEAD"), cancellable = true)
    private void floofland$slipWhenWet(CallbackInfoReturnable<Boolean> cir) {
        if (MobTweaks.wetSpidersCantClimb() && ((Spider) (Object) this).isInWaterOrRain()) {
            cir.setReturnValue(false);
        }
    }
}
