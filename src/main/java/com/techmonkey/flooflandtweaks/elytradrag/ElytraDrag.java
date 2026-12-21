package com.techmonkey.flooflandtweaks.elytradrag;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Elytra Drag: hold sneak while gliding to brake. Values come from the Floofland Tweaks settings. */
public final class ElytraDrag {
    public static volatile Config config = new Config();

    private ElytraDrag() {
    }

    /** Must match on the server and every client, so the server sends its values to everyone. */
    public static final class Config {
        /** Share of speed lost each tick while braking. 0.08 stops a fast glide in about 2 seconds. */
        public double dragPerTick = 0.08;
        /** Below this speed (blocks per tick) braking does nothing, so you can still glide slowly. */
        public double minimumSpeed = 0.15;
        /** While braking, fall distance never builds past this many blocks, so landing hurts less. */
        public double maxFallDistance = 3.0;
        /** Braking also stops an active firework rocket boost. */
        public boolean cancelRockets = true;
    }

    public static boolean isBraking(LivingEntity entity) {
        return entity instanceof Player player && player.isFallFlying() && player.isShiftKeyDown();
    }
}
