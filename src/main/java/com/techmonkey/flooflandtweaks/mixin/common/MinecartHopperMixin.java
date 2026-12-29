package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.widerhoppers.WiderHoppersConfig;
import net.minecraft.world.entity.vehicle.minecart.MinecartHopper;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;

/** Gives hopper minecarts their own, shorter pickup area than hopper blocks. */
@Mixin(MinecartHopper.class)
public abstract class MinecartHopperMixin implements Hopper {
    @Override
    public AABB getSuckAabb() {
        return WiderHoppersConfig.minecartArea();
    }
}
