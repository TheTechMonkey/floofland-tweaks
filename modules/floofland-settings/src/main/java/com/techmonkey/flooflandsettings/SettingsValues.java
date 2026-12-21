package com.techmonkey.flooflandsettings;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.techmonkey.elytradrag.ElytraDrag;
import com.techmonkey.grindstonedisenchantment.ToolsConfig;
import com.techmonkey.tosstofeed.FoodSeeker;
import com.techmonkey.widerhoppers.WiderHoppersConfig;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import net.fabricmc.loader.api.FabricLoader;

/**
 * The shared (server-synced) settings of the Floofland Tweaks modules. Each value lives in its module's own
 * config file, in that module's own format, so the files stay readable and editable by hand.
 */
public final class SettingsValues {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static final int RADIUS_MIN = 0, RADIUS_MAX = 8;
    public static final int RANGE_MIN = 1, RANGE_MAX = 32;
    public static final double DRAG_MIN = 0.01, DRAG_MAX = 0.30, DRAG_STEP = 0.01;
    public static final double SPEED_MIN = 0.0, SPEED_MAX = 1.0, SPEED_STEP = 0.05;
    public static final double FALL_MIN = 0.0, FALL_MAX = 20.0, FALL_STEP = 0.5;

    // Wider Hoppers
    public int hopperRadius = 2;
    public boolean hopperReachBelow = true;
    // Toss to Feed
    public int tossRange = 10;
    // Grindstone Disenchantment
    public boolean grindstoneAllowCurses = false;
    // Elytra Drag
    public double elytraDrag = 0.08;
    public double elytraMinimumSpeed = 0.15;
    public double elytraMaxFallDistance = 3.0;
    public boolean elytraCancelRockets = true;

    public SettingsValues copy() {
        return fromJson(toJson());
    }

    /** Keeps every value inside its allowed range and on its step, so the files and the screen agree. */
    public SettingsValues clamp() {
        hopperRadius = Math.max(RADIUS_MIN, Math.min(RADIUS_MAX, hopperRadius));
        tossRange = Math.max(RANGE_MIN, Math.min(RANGE_MAX, tossRange));
        elytraDrag = snap(elytraDrag, DRAG_MIN, DRAG_MAX, DRAG_STEP, 0.08);
        elytraMinimumSpeed = snap(elytraMinimumSpeed, SPEED_MIN, SPEED_MAX, SPEED_STEP, 0.15);
        elytraMaxFallDistance = snap(elytraMaxFallDistance, FALL_MIN, FALL_MAX, FALL_STEP, 3.0);
        return this;
    }

    public static double snap(double value, double min, double max, double step, double fallback) {
        if (!Double.isFinite(value)) {
            value = fallback;
        }
        double clamped = Math.max(min, Math.min(max, value));
        double steps = Math.round((clamped - min) / step);
        double snapped = min + steps * step;
        return Math.round(Math.min(max, snapped) * 1000.0) / 1000.0;
    }

    // ---- network form: one flat JSON object ----

    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("wider_hoppers.radius", hopperRadius);
        json.addProperty("wider_hoppers.reachBelow", hopperReachBelow);
        json.addProperty("toss_to_feed.searchRange", tossRange);
        json.addProperty("grindstone_disenchantment.allow_curses", grindstoneAllowCurses);
        json.addProperty("elytra_drag.dragPerTick", elytraDrag);
        json.addProperty("elytra_drag.minimumSpeed", elytraMinimumSpeed);
        json.addProperty("elytra_drag.maxFallDistance", elytraMaxFallDistance);
        json.addProperty("elytra_drag.cancelRockets", elytraCancelRockets);
        return json;
    }

    /** Reads the network form. Missing or broken values keep their defaults. */
    public static SettingsValues fromJson(JsonObject json) {
        SettingsValues v = new SettingsValues();
        v.hopperRadius = intOr(json, "wider_hoppers.radius", v.hopperRadius);
        v.hopperReachBelow = boolOr(json, "wider_hoppers.reachBelow", v.hopperReachBelow);
        v.tossRange = intOr(json, "toss_to_feed.searchRange", v.tossRange);
        v.grindstoneAllowCurses = boolOr(json, "grindstone_disenchantment.allow_curses", v.grindstoneAllowCurses);
        v.elytraDrag = doubleOr(json, "elytra_drag.dragPerTick", v.elytraDrag);
        v.elytraMinimumSpeed = doubleOr(json, "elytra_drag.minimumSpeed", v.elytraMinimumSpeed);
        v.elytraMaxFallDistance = doubleOr(json, "elytra_drag.maxFallDistance", v.elytraMaxFallDistance);
        v.elytraCancelRockets = boolOr(json, "elytra_drag.cancelRockets", v.elytraCancelRockets);
        return v.clamp();
    }

    public static SettingsValues fromJsonString(String text) {
        JsonElement element = JsonParser.parseString(text);
        return fromJson(element.isJsonObject() ? element.getAsJsonObject() : new JsonObject());
    }

    // ---- files ----

    private static Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    /** Reads every module's config file from this game's config folder. Missing files mean defaults. */
    public static SettingsValues loadFiles() {
        SettingsValues v = new SettingsValues();
        JsonObject hoppers = readFile("wider_hoppers.json");
        v.hopperRadius = intOr(hoppers, "radius", v.hopperRadius);
        v.hopperReachBelow = boolOr(hoppers, "reachBelow", v.hopperReachBelow);
        JsonObject toss = readFile("toss-to-feed.json");
        v.tossRange = intOr(toss, "searchRange", v.tossRange);
        JsonObject grindstone = readFile("grindstone-disenchantment.json");
        v.grindstoneAllowCurses = boolOr(grindstone, "allow_curses", v.grindstoneAllowCurses);
        JsonObject elytra = readFile("elytra-drag.json");
        v.elytraDrag = doubleOr(elytra, "dragPerTick", v.elytraDrag);
        v.elytraMinimumSpeed = doubleOr(elytra, "minimumSpeed", v.elytraMinimumSpeed);
        v.elytraMaxFallDistance = doubleOr(elytra, "maxFallDistance", v.elytraMaxFallDistance);
        v.elytraCancelRockets = boolOr(elytra, "cancelRockets", v.elytraCancelRockets);
        return v.clamp();
    }

    /** Writes every module's config file, keeping each module's own format. */
    public void saveFiles() {
        JsonObject hoppers = new JsonObject();
        hoppers.addProperty("radius", hopperRadius);
        hoppers.addProperty("reachBelow", hopperReachBelow);
        writeFile("wider_hoppers.json", hoppers);
        JsonObject toss = new JsonObject();
        toss.addProperty("searchRange", tossRange);
        writeFile("toss-to-feed.json", toss);
        JsonObject grindstone = new JsonObject();
        grindstone.addProperty("allow_curses", grindstoneAllowCurses);
        writeFile("grindstone-disenchantment.json", grindstone);
        JsonObject elytra = new JsonObject();
        elytra.addProperty("dragPerTick", elytraDrag);
        elytra.addProperty("minimumSpeed", elytraMinimumSpeed);
        elytra.addProperty("maxFallDistance", elytraMaxFallDistance);
        elytra.addProperty("cancelRockets", elytraCancelRockets);
        writeFile("elytra-drag.json", elytra);
    }

    /** Puts these values into effect in the running game (server and client share these in singleplayer). */
    public void applyToGame() {
        WiderHoppersConfig.apply(hopperRadius, hopperReachBelow);
        FoodSeeker.setSearchRange(tossRange);
        ToolsConfig.setAllowCurses(grindstoneAllowCurses);
        ElytraDrag.Config elytra = new ElytraDrag.Config();
        elytra.dragPerTick = elytraDrag;
        elytra.minimumSpeed = elytraMinimumSpeed;
        elytra.maxFallDistance = elytraMaxFallDistance;
        elytra.cancelRockets = elytraCancelRockets;
        ElytraDrag.config = elytra;
    }

    private static JsonObject readFile(String name) {
        Path file = configDir().resolve(name);
        if (!Files.isRegularFile(file)) {
            return new JsonObject();
        }
        try {
            JsonElement element = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
            return element.isJsonObject() ? element.getAsJsonObject() : new JsonObject();
        } catch (IOException | RuntimeException e) {
            FlooflandSettings.LOGGER.warn("Could not read {}, using defaults for it", file, e);
            return new JsonObject();
        }
    }

    private static void writeFile(String name, JsonObject json) {
        Path file = configDir().resolve(name);
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(json) + System.lineSeparator(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            FlooflandSettings.LOGGER.warn("Could not write {}", file, e);
        }
    }

    private static int intOr(JsonObject json, String key, int fallback) {
        try {
            return json.has(key) ? (int) Math.round(json.get(key).getAsDouble()) : fallback;
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    private static double doubleOr(JsonObject json, String key, double fallback) {
        try {
            return json.has(key) ? json.get(key).getAsDouble() : fallback;
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    private static boolean boolOr(JsonObject json, String key, boolean fallback) {
        try {
            return json.has(key) ? json.get(key).getAsBoolean() : fallback;
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof SettingsValues v && toJson().equals(v.toJson());
    }

    @Override
    public int hashCode() {
        return Objects.hash(toJson().toString());
    }

    @Override
    public String toString() {
        return toJson().toString();
    }
}
