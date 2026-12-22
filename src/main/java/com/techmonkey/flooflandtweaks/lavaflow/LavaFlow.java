package com.techmonkey.flooflandtweaks.lavaflow;

/**
 * Lava Flow: how fast lava flows, set separately for the Overworld (and the End) and for the Nether (any dimension
 * where lava is normally fast). How far lava spreads stays vanilla. Values come from the Floofland Tweaks settings.
 * Vanilla: Overworld 30 ticks per block, Nether 10.
 */
public final class LavaFlow {
    private static volatile int overworldDelay = 30;
    private static volatile int netherDelay = 30;

    private LavaFlow() {
    }

    public static void apply(int overworldTicks, int netherTicks) {
        overworldDelay = overworldTicks;
        netherDelay = netherTicks;
    }

    /** Ticks between each step of flowing lava. */
    public static int tickDelay(boolean nether) {
        return nether ? netherDelay : overworldDelay;
    }
}
