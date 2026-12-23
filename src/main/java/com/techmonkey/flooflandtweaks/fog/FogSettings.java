package com.techmonkey.flooflandtweaks.fog;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** One fog block's settings. Color is 0xRRGGBB; height and spread are in blocks; glow is the least light the fog shows (0 to 15). */
public record FogSettings(int color, int thickness, int height, int spread, int glow) {
    public static final int THICKNESS_MIN = 1, THICKNESS_MAX = 10;
    public static final int HEIGHT_MIN = 1, HEIGHT_MAX = 6;
    public static final int SPREAD_MIN = 2, SPREAD_MAX = 16;
    public static final int GLOW_MIN = 0, GLOW_MAX = 15;
    public static final FogSettings DEFAULT = new FogSettings(0xA8BDEB, 7, 2, 9, 7);

    /**
     * Ready-made fog colors (0xRRGGBB). A little bluer than they look, because lantern light turns them warm.
     * The order matters: 2.7.0 saved a place in the first eight instead of a color.
     */
    public static final int[] READY_MADE = {
            0xA8BDEB, 0xE0F0FF, 0x9E73F2, 0x5280FF, 0x40D9F2, 0x66D959, 0xD92E2E, 0xF28C40, 0xF2D25A, 0xF27BC2, 0x5A6070, 0x1C1E26 };

    public FogSettings {
        color &= 0xFFFFFF;
        thickness = clamp(thickness, THICKNESS_MIN, THICKNESS_MAX);
        height = clamp(height, HEIGHT_MIN, HEIGHT_MAX);
        spread = clamp(spread, SPREAD_MIN, SPREAD_MAX);
        glow = clamp(glow, GLOW_MIN, GLOW_MAX);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    static FogSettings load(ValueInput input) {
        int color = input.getIntOr("rgb", -1);
        if (color < 0) {
            color = READY_MADE[clamp(input.getIntOr("color", 0), 0, 7)];
        }
        return new FogSettings(color, input.getIntOr("thickness", DEFAULT.thickness),
                input.getIntOr("height", DEFAULT.height), input.getIntOr("spread", DEFAULT.spread), input.getIntOr("glow", DEFAULT.glow));
    }

    void save(ValueOutput output) {
        output.putInt("rgb", color);
        output.putInt("thickness", thickness);
        output.putInt("height", height);
        output.putInt("spread", spread);
        output.putInt("glow", glow);
    }
}
