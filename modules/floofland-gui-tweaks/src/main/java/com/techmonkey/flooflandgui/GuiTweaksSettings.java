package com.techmonkey.flooflandgui;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** Settings kept in config/floofland_gui_tweaks.properties. Changed from Mod Menu or by editing the file. */
public final class GuiTweaksSettings {
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("floofland_gui_tweaks.properties");
	private static boolean showSortButtons = false;
	private static boolean loaded;

	private GuiTweaksSettings() {}

	/** Whether Sort It Out's sort buttons are shown. Off by default: sort with the sort key or by double-clicking an empty slot. */
	public static boolean showSortButtons() {
		load();
		return showSortButtons;
	}

	public static void setShowSortButtons(boolean show) {
		load();
		showSortButtons = show;
		save();
	}

	private static void load() {
		if (loaded) return;
		loaded = true;
		if (!Files.exists(FILE)) { save(); return; }
		Properties properties = new Properties();
		try (Reader reader = Files.newBufferedReader(FILE)) {
			properties.load(reader);
			showSortButtons = Boolean.parseBoolean(properties.getProperty("showSortButtons", "false"));
		} catch (IOException e) {
			FlooflandGuiTweaks.LOGGER.warn("Could not read {}", FILE, e);
		}
	}

	private static void save() {
		Properties properties = new Properties();
		properties.setProperty("showSortButtons", Boolean.toString(showSortButtons));
		try {
			Files.createDirectories(FILE.getParent());
			try (Writer writer = Files.newBufferedWriter(FILE)) {
				properties.store(writer, "Floofland GUI Tweaks. showSortButtons: true shows Sort It Out's sort buttons, false hides them.");
			}
		} catch (IOException e) {
			FlooflandGuiTweaks.LOGGER.warn("Could not write {}", FILE, e);
		}
	}
}
