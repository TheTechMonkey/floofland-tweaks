package com.techmonkey.flooflandtweaks.lavaflow;

/**
 * Lava Flow: how fast lava flows and how far it reaches, set separately for the Overworld (and the End) and for
 * the Nether (any dimension where lava is normally fast). Values come from the Floofland Tweaks settings.
 * Vanilla: Overworld 30 ticks per block and 3 blocks of reach, Nether 10 ticks and 7 blocks.
 */
public final class LavaFlow {
    /** The reaches lava can have: each block out loses the same amount from 8, so only these come out even. */
    public static final int[] REACH_CHOICES = {1, 2, 3, 7};

    private static volatile int overworldDelay = 30;
    private static volatile int overworldReach = 3;
    private static volatile int netherDelay = 30;
    private static volatile int netherReach = 3;

    private LavaFlow() {
    }

    public static void apply(int overworldTicks, int overworldBlocks, int netherTicks, int netherBlocks) {
        overworldDelay = overworldTicks;
        overworldReach = overworldBlocks;
        netherDelay = netherTicks;
        netherReach = netherBlocks;
    }

    /** Ticks between each step of flowing lava. */
    public static int tickDelay(boolean nether) {
        return nether ? netherDelay : overworldDelay;
    }

    /** How much lava loses with each block it flows out (vanilla: 1 in the Nether, 2 elsewhere). */
    public static int dropOff(boolean nether) {
        return switch (nether ? netherReach : overworldReach) {
            case 7 -> 1;
            case 3 -> 2;
            case 2 -> 3;
            default -> 4;
        };
    }

    /** How far lava looks for a drop to flow toward (vanilla: 4 in the Nether, 2 elsewhere). */
    public static int slopeFindDistance(boolean nether) {
        return (nether ? netherReach : overworldReach) >= 7 ? 4 : 2;
    }

    /** The nearest allowed reach. */
    public static int snapReach(int blocks) {
        int best = REACH_CHOICES[0];
        for (int choice : REACH_CHOICES) {
            if (Math.abs(choice - blocks) < Math.abs(best - blocks)) {
                best = choice;
            }
        }
        return best;
    }
}
