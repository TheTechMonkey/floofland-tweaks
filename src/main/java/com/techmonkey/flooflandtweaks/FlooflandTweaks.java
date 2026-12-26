package com.techmonkey.flooflandtweaks;

import com.techmonkey.flooflandtweaks.fog.FogBlocks;
import com.techmonkey.flooflandtweaks.grindstone.GrindstoneDisenchantment;
import com.techmonkey.flooflandtweaks.nosoliciting.NoSoliciting;
import com.techmonkey.flooflandtweaks.playertweaks.PlayerTweaks;
import com.techmonkey.flooflandtweaks.settings.FlooflandSettings;
import com.techmonkey.flooflandtweaks.smartstacks.SmartStacks;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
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
        new FogBlocks().onInitialize();
        PlayerTweaks.init();
        // Living Wind's anemometer used the copper pickaxe's shape and took that recipe over. Its own recipe file loads
        // after ours as a plain mod data file, so the fix ships as an always-on built-in data pack, which loads on top.
        if (FabricLoader.getInstance().isModLoaded("livingwind")) {
            FabricLoader.getInstance().getModContainer(MOD_ID).ifPresent(container -> ResourceLoader.registerBuiltinPack(id("living_wind_fix"), container,
                    Component.literal("Floofland Tweaks: Living Wind fixes"), PackActivationType.ALWAYS_ENABLED));
        }
        // Katters Structures without the buildings that hang in the sky (sky villages, sky dungeons, sky decorations, skyrtles).
        if (FabricLoader.getInstance().isModLoaded("mr_katters_structures")) {
            FabricLoader.getInstance().getModContainer(MOD_ID).ifPresent(container -> ResourceLoader.registerBuiltinPack(id("no_sky_buildings"), container,
                    Component.literal("Floofland Tweaks: no sky buildings"), PackActivationType.ALWAYS_ENABLED));
        }
        new FlooflandSettings().onInitialize();
    }
}
