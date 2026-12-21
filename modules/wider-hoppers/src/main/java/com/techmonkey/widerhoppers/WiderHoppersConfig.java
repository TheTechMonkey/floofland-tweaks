package com.techmonkey.widerhoppers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Loads config/wider_hoppers.json once and builds the pickup box from it.
 * Box coordinates are relative to the hopper block's corner, the same frame vanilla uses.
 */
public final class WiderHoppersConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("Wider Hoppers");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final int MAX_RADIUS = 8;
    private static volatile AABB cachedPickupArea;

    /** Fields are read and written by Gson. */
    private static final class Settings {
        int radius = 2;
        boolean reachBelow = true;
    }

    private WiderHoppersConfig() {
    }

    /**
     * Sets the pickup area from new values, for example from Floofland Tweaks' synced settings.
     * The config file is written by the caller; this only changes the area hoppers use from now on.
     */
    public static void apply(int radius, boolean reachBelow) {
        Settings settings = new Settings();
        settings.radius = radius;
        settings.reachBelow = reachBelow;
        cachedPickupArea = buildPickupArea(settings);
    }

    public static AABB pickupArea() {
        AABB pickupArea = cachedPickupArea;
        if (pickupArea == null) {
            pickupArea = buildPickupArea(loadSettings());
            cachedPickupArea = pickupArea;
        }
        return pickupArea;
    }

    private static AABB buildPickupArea(Settings settings) {
        int radius = Math.max(0, Math.min(MAX_RADIUS, settings.radius));
        if (radius == 0) {
            return Hopper.SUCK_AABB;
        }
        double bottom = settings.reachBelow ? -radius : Hopper.SUCK_AABB.minY;
        double top = Math.max(Hopper.SUCK_AABB.maxY, 1 + radius);
        AABB pickupArea = new AABB(-radius, bottom, -radius, 1 + radius, top, 1 + radius);
        LOGGER.info("Hopper pickup radius {} (reach below: {})", radius, settings.reachBelow);
        return pickupArea;
    }

    private static Settings loadSettings() {
        Path configFile = FabricLoader.getInstance().getConfigDir().resolve("wider_hoppers.json");
        Settings settings = null;
        if (Files.exists(configFile)) {
            try (Reader reader = Files.newBufferedReader(configFile)) {
                settings = GSON.fromJson(reader, Settings.class);
            } catch (IOException | RuntimeException exception) {
                LOGGER.warn("Could not read {}, using defaults", configFile, exception);
            }
        }
        if (settings == null) {
            settings = new Settings();
            try (Writer writer = Files.newBufferedWriter(configFile)) {
                GSON.toJson(settings, writer);
            } catch (IOException exception) {
                LOGGER.warn("Could not write default {}", configFile, exception);
            }
        }
        return settings;
    }
}
