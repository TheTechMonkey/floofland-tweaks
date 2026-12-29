package com.techmonkey.flooflandtweaks.widerhoppers;

import com.techmonkey.flooflandtweaks.FlooflandTweaks;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.phys.AABB;

/**
 * Wider Hoppers: the pickup boxes hopper blocks and hopper minecarts use, built from the Floofland Tweaks settings.
 * Box coordinates are relative to the hopper block's corner, the same frame vanilla uses.
 */
public final class WiderHoppersConfig {
    public static final int MAX_RADIUS = 8;
    public static final int MAX_MINECART_REACH = 2;
    private static volatile AABB pickupArea = build(2, true);
    private static volatile AABB minecartArea = buildMinecart(2);

    private WiderHoppersConfig() {
    }

    public static void apply(int radius, boolean reachBelow, int minecartReach) {
        pickupArea = build(radius, reachBelow);
        minecartArea = buildMinecart(minecartReach);
    }

    public static AABB pickupArea() {
        return pickupArea;
    }

    public static AABB minecartArea() {
        return minecartArea;
    }

    /** Measured from the middle of the cart: this far to each side, this far above the cart, never below its wheels. */
    private static AABB buildMinecart(int reach) {
        reach = Math.max(0, Math.min(MAX_MINECART_REACH, reach));
        if (reach == 0) {
            return Hopper.SUCK_AABB;
        }
        return new AABB(0.5 - reach, 0, 0.5 - reach, 0.5 + reach, 1 + reach, 0.5 + reach);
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
