package com.techmonkey.flooflandtweaks.guitweaks;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * One time only: TrashSlot remembers each container's trash slot as "off" and at a fixed spot the first
 * time you open it. Forget what it remembered for modded containers so they start over with the
 * Floofland defaults (on, snapped to the bottom right corner). Vanilla entries are left alone.
 */
final class TrashSlotSettingsReset {
	private static final Logger LOGGER = LoggerFactory.getLogger("floofland_tweaks");

	private TrashSlotSettingsReset() {}

	static void runOnce() {
		Path gameDir = FabricLoader.getInstance().getGameDir();
		Path marker = FabricLoader.getInstance().getConfigDir().resolve("floofland_tweaks").resolve("trashslot-reset-1.done");
		if (Files.exists(marker)) return;
		Path saveFile = gameDir.resolve("TrashSlotSaveState.json");
		try {
			if (Files.exists(saveFile)) {
				JsonObject root;
				try (Reader reader = Files.newBufferedReader(saveFile, StandardCharsets.UTF_8)) {
					root = JsonParser.parseReader(reader).getAsJsonObject();
				}
				JsonObject settings = root.getAsJsonObject("settings");
				int removed = 0;
				if (settings != null) {
					for (String key : settings.keySet().toArray(String[]::new)) {
						if (!key.startsWith("minecraft:")) { settings.remove(key); removed++; }
					}
				}
				Gson gson = new GsonBuilder().create();
				try (Writer writer = Files.newBufferedWriter(saveFile, StandardCharsets.UTF_8)) {
					gson.toJson(root, writer);
				}
				LOGGER.info("Reset TrashSlot settings for {} modded containers", removed);
			}
			Files.createDirectories(marker.getParent());
			Files.writeString(marker, "TrashSlot settings for modded containers were reset once.\n");
		} catch (Exception e) {
			LOGGER.warn("Could not reset TrashSlot settings", e);
		}
	}
}
