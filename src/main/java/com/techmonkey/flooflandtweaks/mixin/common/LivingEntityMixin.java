package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.elytradrag.ElytraDrag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Applies drag to the elytra glide while the player holds sneak. This runs on the client for the
 * player's own movement and on the server for everything else, so both sides need the mod.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "updateFallFlyingMovement", at = @At("RETURN"), cancellable = true)
    private void elytraDrag$brake(Vec3 movement, CallbackInfoReturnable<Vec3> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!ElytraDrag.isBraking(self)) {
            return;
        }
        ElytraDrag.Config config = ElytraDrag.config;
        if (self.fallDistance > config.maxFallDistance) {
            self.fallDistance = config.maxFallDistance;
        }
        Vec3 newMovement = cir.getReturnValue();
        if (newMovement.length() < config.minimumSpeed) {
            return;
        }
        double keep = Math.max(0.0, 1.0 - config.dragPerTick);
        cir.setReturnValue(newMovement.scale(keep));
    }
}
