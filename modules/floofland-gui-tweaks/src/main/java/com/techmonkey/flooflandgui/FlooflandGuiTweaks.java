package com.techmonkey.flooflandgui;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class FlooflandGuiTweaks implements ClientModInitializer {
	public static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("floofland_gui_tweaks");

	@Override
	public void onInitializeClient() {
		if (FabricLoader.getInstance().isModLoaded("trashslot")) {
			TrashSlotSettingsReset.runOnce();
		}
	}
}
