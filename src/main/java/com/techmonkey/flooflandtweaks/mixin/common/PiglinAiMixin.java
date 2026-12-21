package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.distractingtrims.DistractingTrims;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PiglinAi.class)
public abstract class PiglinAiMixin {
    @Inject(method = "isWearingSafeArmor", at = @At("RETURN"), cancellable = true)
    private static void distractingTrims$goldTrimCounts(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && DistractingTrims.isWearingGoldTrim(entity)) {
            cir.setReturnValue(true);
        }
    }
}
