package com.techmonkey.flooflandtweaks;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/**
 * config/floofland_tweaks.json, the one settings file. Each tweak has its own section. The "client" section is this
 * computer's own; the others are the server's (sent to every player who joins) or, in singleplayer, the world's.
 */
public final class FlooflandConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private FlooflandConfig() {
    }

    public static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("floofland_tweaks.json");
    }

    /** The whole file, or an empty object if it is missing or broken. */
    public static synchronized JsonObject read() {
        Path file = file();
        if (!Files.isRegularFile(file)) {
            return new JsonObject();
        }
        try {
            JsonElement element = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
            return element.isJsonObject() ? element.getAsJsonObject() : new JsonObject();
        } catch (IOException | RuntimeException e) {
            FlooflandTweaks.LOGGER.warn("Could not read {}, using defaults", file, e);
            return new JsonObject();
        }
    }

    public static JsonObject section(JsonObject root, String name) {
        JsonElement element = root.get(name);
        return element != null && element.isJsonObject() ? element.getAsJsonObject() : new JsonObject();
    }

    /** Replaces the named sections and keeps every other section as it is in the file. */
    public static synchronized void writeSections(JsonObject sections) {
        JsonObject root = read();
        for (String key : sections.keySet()) {
            root.add(key, sections.get(key));
        }
        Path file = file();
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(root) + System.lineSeparator(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            FlooflandTweaks.LOGGER.warn("Could not write {}", file, e);
        }
    }

    public static int intOr(JsonObject json, String key, int fallback) {
        try {
            return json.has(key) ? (int) Math.round(json.get(key).getAsDouble()) : fallback;
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    public static double doubleOr(JsonObject json, String key, double fallback) {
        try {
            return json.has(key) ? json.get(key).getAsDouble() : fallback;
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    public static boolean boolOr(JsonObject json, String key, boolean fallback) {
        try {
            return json.has(key) ? json.get(key).getAsBoolean() : fallback;
        } catch (RuntimeException e) {
            return fallback;
        }
    }
}
