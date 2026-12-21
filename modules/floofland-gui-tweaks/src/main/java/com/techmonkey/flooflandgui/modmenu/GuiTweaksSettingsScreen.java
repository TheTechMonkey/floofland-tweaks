package com.techmonkey.flooflandgui.modmenu;

import com.techmonkey.flooflandgui.GuiTweaksSettings;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** One switch: show or hide Sort It Out's sort buttons. Takes effect the next time a container is opened. */
public class GuiTweaksSettingsScreen extends Screen {
	private final Screen parent;

	public GuiTweaksSettingsScreen(Screen parent) {
		super(Component.literal("Floofland GUI Tweaks"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int x = this.width / 2 - 100;
		int y = this.height / 2 - 24;
		this.addRenderableWidget(CycleButton.booleanBuilder(Component.literal("Shown"), Component.literal("Hidden"), GuiTweaksSettings.showSortButtons())
				.create(x, y, 200, 20, Component.literal("Sort buttons"), (button, show) -> GuiTweaksSettings.setShowSortButtons(show)));
		this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose()).bounds(x, y + 28, 200, 20).build());
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.parent);
	}
}
