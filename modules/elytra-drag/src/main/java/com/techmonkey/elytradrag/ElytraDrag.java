package com.techmonkey.elytradrag;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ElytraDrag implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("elytra_drag");
    private static final Path CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("elytra-drag.json");
    public static Config config = new Config();

    /** Settings in config/elytra-drag.json. Must match on the server and every client. */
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

    @Override
    public void onInitialize() {
        loadConfig();
    }

    public static boolean isBraking(LivingEntity entity) {
        return entity instanceof Player player && player.isFallFlying() && player.isShiftKeyDown();
    }

    private static void loadConfig() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try {
            if (Files.isRegularFile(CONFIG_FILE)) {
                try (Reader reader = Files.newBufferedReader(CONFIG_FILE, StandardCharsets.UTF_8)) {
                    Config loaded = gson.fromJson(reader, Config.class);
                    if (loaded != null) {
                        config = loaded;
                    }
                }
            }
            try (Writer writer = Files.newBufferedWriter(CONFIG_FILE, StandardCharsets.UTF_8)) {
                gson.toJson(config, writer);
            }
        } catch (Exception e) {
            LOGGER.warn("Elytra Drag: could not read {}, using defaults", CONFIG_FILE, e);
        }
    }
}
