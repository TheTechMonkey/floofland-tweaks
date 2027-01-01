package com.techmonkey.flooflandtweaks.decobench;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

/**
 * Draws the player panel under a Decocraft bench with all four rows. It is put together from strips of the hotbar panel
 * in the bench's own picture, so it matches every bench and every resource pack.
 */
public final class DecoBenchPanel {
	private DecoBenchPanel() {
	}

	public static void draw(GuiGraphicsExtractor graphics, GuiPipeline pipeline, Identifier picture, int x, int y, float u, float v, int textureWidth, int textureHeight) {
		// {first line in the hotbar panel, number of lines}: top edge, three rows, the last row's bottom line, gap, hotbar and bottom edge.
		int[][] strips = {{0, 5}, {5, 18}, {5, 18}, {5, 18}, {23, 1}, {2, 3}, {5, 24}};
		for (int[] strip : strips) {
			graphics.blit(pipeline, picture, x, y, u, v + strip[0], DecoBenchInventory.PANEL_WIDTH, strip[1], textureWidth, textureHeight);
			y += strip[1];
		}
	}

	/** Whether a click is off both the bench and the player panel, so a held item should be dropped. */
	public static boolean isOutside(double mouseX, double mouseY, int left, int top, int width, int benchHeight) {
		boolean onBench = mouseX >= left && mouseX < left + width && mouseY >= top && mouseY < top + benchHeight;
		int panelLeft = left + width / 2 - 85;
		int panelTop = top + benchHeight;
		boolean onPanel = mouseX >= panelLeft && mouseX < panelLeft + DecoBenchInventory.PANEL_WIDTH && mouseY >= panelTop && mouseY < panelTop + DecoBenchInventory.PANEL_HEIGHT;
		return !onBench && !onPanel;
	}
}
