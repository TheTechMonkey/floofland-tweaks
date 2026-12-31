package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.mobtweaks.MobTweaks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The one check that natural spawning, new chunks and spawners all make. Spawn eggs and commands skip it. */
@Mixin(SpawnPlacements.class)
public class SpawnPlacementsMixin {
    @Inject(method = "checkSpawnRules", at = @At("HEAD"), cancellable = true)
    private static void flooflandTweaks$noNetherSkeletons(EntityType<?> type, ServerLevelAccessor level, EntitySpawnReason reason,
            BlockPos pos, RandomSource random, CallbackInfoReturnable<Boolean> cir) {
        if (MobTweaks.keptOutOfNether(type, level.getLevel())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "checkSpawnRules", at = @At("RETURN"), cancellable = true)
    private static void flooflandTweaks$noExtraGhasts(EntityType<?> type, ServerLevelAccessor level, EntitySpawnReason reason,
            BlockPos pos, RandomSource random, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && MobTweaks.takesSkeletonPlace(type, level.getLevel(), reason, pos)) {
            cir.setReturnValue(false);
        }
    }
}
