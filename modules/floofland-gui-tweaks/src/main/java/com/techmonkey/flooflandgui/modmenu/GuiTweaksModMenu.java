package com.techmonkey.flooflandgui.modmenu;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Puts the settings screen behind the Configure button in Mod Menu. */
public class GuiTweaksModMenu implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return GuiTweaksSettingsScreen::new;
	}
}
