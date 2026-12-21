package com.techmonkey.flooflandtweaks.widerhoppers;

import com.techmonkey.flooflandtweaks.FlooflandTweaks;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.phys.AABB;

/**
 * Wider Hoppers: the pickup box hopper blocks use, built from the Floofland Tweaks settings.
 * Box coordinates are relative to the hopper block's corner, the same frame vanilla uses.
 */
public final class WiderHoppersConfig {
    public static final int MAX_RADIUS = 8;
    private static volatile AABB pickupArea = build(2, true);

    private WiderHoppersConfig() {
    }

    public static void apply(int radius, boolean reachBelow) {
        pickupArea = build(radius, reachBelow);
    }

    public static AABB pickupArea() {
        return pickupArea;
    }

    private static AABB build(int radius, boolean reachBelow) {
        radius = Math.max(0, Math.min(MAX_RADIUS, radius));
        if (radius == 0) {
            return Hopper.SUCK_AABB;
        }
        double bottom = reachBelow ? -radius : Hopper.SUCK_AABB.minY;
        double top = Math.max(Hopper.SUCK_AABB.maxY, 1 + radius);
        FlooflandTweaks.LOGGER.debug("Hopper pickup radius {} (reach below: {})", radius, reachBelow);
        return new AABB(-radius, bottom, -radius, 1 + radius, top, 1 + radius);
    }
}
