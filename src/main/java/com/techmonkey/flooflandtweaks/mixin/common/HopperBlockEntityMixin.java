package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.widerhoppers.WiderHoppersConfig;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Hopper blocks read their item pickup area from Hopper.getSuckAabb(), which vanilla
 * leaves as the interface default. Adding this override to HopperBlockEntity widens the
 * area for hopper blocks only; hopper minecarts have their own in MinecartHopperMixin.
 */
@Mixin(HopperBlockEntity.class)
public abstract class HopperBlockEntityMixin implements Hopper {
    @Override
    public AABB getSuckAabb() {
        return WiderHoppersConfig.pickupArea();
    }
}
