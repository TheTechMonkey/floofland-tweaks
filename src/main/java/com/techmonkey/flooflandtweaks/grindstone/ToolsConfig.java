package com.techmonkey.flooflandtweaks.grindstone;

/** Grindstone setting, set from the Floofland Tweaks settings (config/floofland_tweaks.json, synced from the server). */
public final class ToolsConfig {
    private static volatile boolean allowCurses = false;

    private ToolsConfig() {
    }

    public static void setAllowCurses(boolean allow) {
        allowCurses = allow;
    }

    public static boolean allowCurses() {
        return allowCurses;
    }
}
