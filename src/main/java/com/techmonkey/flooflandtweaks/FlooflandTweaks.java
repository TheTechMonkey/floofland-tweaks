package com.techmonkey.flooflandtweaks;

import com.techmonkey.flooflandtweaks.grindstone.GrindstoneDisenchantment;
import com.techmonkey.flooflandtweaks.nosoliciting.NoSoliciting;
import com.techmonkey.flooflandtweaks.settings.FlooflandSettings;
import com.techmonkey.flooflandtweaks.smartstacks.SmartStacks;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Floofland Tweaks: TechMonkey's small tweaks for the Floofland pack in one mod. Each tweak lives in its own
 * package; this starts the ones that need setting up. Settings go last so the config file wins.
 */
public final class FlooflandTweaks implements ModInitializer {
    public static final String MOD_ID = "floofland_tweaks";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        new SmartStacks().onInitialize();
        new GrindstoneDisenchantment().onInitialize();
        new NoSoliciting().onInitialize();
        new FlooflandSettings().onInitialize();
    }
}
