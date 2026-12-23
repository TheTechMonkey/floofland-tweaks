package com.techmonkey.flooflandtweaks.fog;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** One fog block's settings. Height and spread are in blocks; glow is the least light the fog shows (0 to 15). */
public record FogSettings(int color, int thickness, int height, int spread, int glow) {
    public static final int THICKNESS_MIN = 1, THICKNESS_MAX = 10;
    public static final int HEIGHT_MIN = 1, HEIGHT_MAX = 6;
    public static final int SPREAD_MIN = 2, SPREAD_MAX = 16;
    public static final int GLOW_MIN = 0, GLOW_MAX = 15;
    public static final FogSettings DEFAULT = new FogSettings(0, 7, 2, 9, 7);

    /** Fog colors. A little bluer than they look, because lantern light turns them warm. */
    public enum Color {
        GREY("Grey", 0.66F, 0.74F, 0.92F),
        WHITE("White", 0.88F, 0.94F, 1.00F),
        PURPLE("Purple", 0.62F, 0.45F, 0.95F),
        BLUE("Blue", 0.32F, 0.50F, 1.00F),
        TEAL("Soul teal", 0.25F, 0.85F, 0.95F),
        GREEN("Sickly green", 0.40F, 0.85F, 0.35F),
        RED("Blood red", 0.85F, 0.18F, 0.18F),
        ORANGE("Orange", 0.95F, 0.55F, 0.25F);

        public final String label;
        public final float red, green, blue;

        Color(String label, float red, float green, float blue) {
            this.label = label;
            this.red = red;
            this.green = green;
            this.blue = blue;
        }
    }

    public FogSettings {
        color = clamp(color, 0, Color.values().length - 1);
        thickness = clamp(thickness, THICKNESS_MIN, THICKNESS_MAX);
        height = clamp(height, HEIGHT_MIN, HEIGHT_MAX);
        spread = clamp(spread, SPREAD_MIN, SPREAD_MAX);
        glow = clamp(glow, GLOW_MIN, GLOW_MAX);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public Color fogColor() {
        return Color.values()[color];
    }

    static FogSettings load(ValueInput input) {
        return new FogSettings(input.getIntOr("color", DEFAULT.color), input.getIntOr("thickness", DEFAULT.thickness),
                input.getIntOr("height", DEFAULT.height), input.getIntOr("spread", DEFAULT.spread), input.getIntOr("glow", DEFAULT.glow));
    }

    void save(ValueOutput output) {
        output.putInt("color", color);
        output.putInt("thickness", thickness);
        output.putInt("height", height);
        output.putInt("spread", spread);
        output.putInt("glow", glow);
    }
}
