package com.techmonkey.flooflandtweaks.guitweaks;

import java.util.Collection;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.server.packs.repository.Pack;

/**
 * Vanilla's dark grey label colour becomes white while an inventory/container screen is open, but only
 * when a dark GUI resource pack (Default Dark Mode or Floofland-Dark-Mod-GUIs) is switched on.
 * With the normal light GUI the labels stay dark grey.
 */
public final class DarkGuiText {
	private static final int LABEL_GREY = 0x404040;
	private static final int LABEL_GREY_ALT = 0x3F3F3F;
	private static final int WHITE = 0xFFFFFF;
	private static final String[] DARK_PACK_NAMES = { "default-dark-mode", "floofland-dark-mod-guis" };

	private static Collection<Pack> checkedPacks;
	private static boolean darkPackOn;

	private DarkGuiText() {}

	public static int recolor(int color) {
		int rgb = color & 0xFFFFFF;
		if (rgb != LABEL_GREY && rgb != LABEL_GREY_ALT) return color;
		Minecraft mc = Minecraft.getInstance();
		if (!(mc.gui.screen() instanceof AbstractContainerScreen<?>)) return color;
		if (!isDarkPackOn(mc)) return color;
		int alpha = color >>> 24;
		return ((alpha == 0 ? 0xFF : alpha) << 24) | WHITE;
	}

	/** Whether a dark GUI pack is among the selected resource packs. Worked out again only when the selection changes. */
	public static boolean isDarkPackOn(Minecraft mc) {
		Collection<Pack> selected = mc.getResourcePackRepository().getSelectedPacks();
		if (selected != checkedPacks) {
			boolean found = false;
			for (Pack pack : selected) {
				String id = pack.getId().toLowerCase(Locale.ROOT);
				for (String name : DARK_PACK_NAMES) if (id.contains(name)) found = true;
			}
			darkPackOn = found;
			checkedPacks = selected;
		}
		return darkPackOn;
	}
}
