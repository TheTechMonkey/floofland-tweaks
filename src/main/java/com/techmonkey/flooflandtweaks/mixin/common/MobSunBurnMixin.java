package com.techmonkey.flooflandtweaks.mixin.common;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.techmonkey.flooflandtweaks.mobtweaks.MobTweaks;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Sunburn for more monsters: they go through the same daylight check as mobs in #minecraft:burn_in_daylight. */
@Mixin(Mob.class)
public abstract class MobSunBurnMixin {
    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean floofland$moreMonstersBurn(boolean burnsInDaylight) {
        return burnsInDaylight || MobTweaks.burnsInDaylight((Mob) (Object) this);
    }
}
