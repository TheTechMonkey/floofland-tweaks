package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.elytradrag.ElytraDrag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A rocket boosting a braking player fizzles out instead of pushing them on. */
@Mixin(FireworkRocketEntity.class)
public abstract class FireworkRocketEntityMixin {
    @Shadow
    private LivingEntity attachedToEntity;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void elytraDrag$cancelBoost(CallbackInfo ci) {
        if (ElytraDrag.config.cancelRockets && attachedToEntity != null && ElytraDrag.isBraking(attachedToEntity)) {
            ((FireworkRocketEntity) (Object) this).discard();
            ci.cancel();
        }
    }
}
