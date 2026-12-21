package com.techmonkey.flooflandtweaks.guitweaks;

import com.google.gson.JsonObject;
import com.techmonkey.flooflandtweaks.FlooflandConfig;

/** This computer's own GUI setting, in the "client" section of config/floofland_tweaks.json. Never synced. */
public final class GuiTweaksSettings {
	private static volatile Boolean showSortButtons;

	private GuiTweaksSettings() {}

	/** Whether Sort It Out's sort buttons are shown. Off by default: sort with the sort key or by double-clicking an empty slot. */
	public static boolean showSortButtons() {
		Boolean value = showSortButtons;
		if (value == null) {
			value = FlooflandConfig.boolOr(FlooflandConfig.section(FlooflandConfig.read(), "client"), "showSortButtons", false);
			showSortButtons = value;
		}
		return value;
	}

	public static void setShowSortButtons(boolean show) {
		showSortButtons = show;
		JsonObject client = FlooflandConfig.section(FlooflandConfig.read(), "client");
		client.addProperty("showSortButtons", show);
		JsonObject sections = new JsonObject();
		sections.add("client", client);
		FlooflandConfig.writeSections(sections);
	}
}
