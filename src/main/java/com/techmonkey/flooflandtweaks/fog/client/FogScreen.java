package com.techmonkey.flooflandtweaks.fog.client;

import com.techmonkey.flooflandtweaks.fog.FogBlockEntity;
import com.techmonkey.flooflandtweaks.fog.FogSettings;
import com.techmonkey.flooflandtweaks.fog.UpdateFogPayload;
import com.techmonkey.flooflandtweaks.settings.modmenu.ValueSlider;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** A fog block's settings. The fog changes while you move the sliders; Done saves it for everyone, Cancel puts it back. */
public final class FogScreen extends Screen {
    private static final int PANEL_WIDTH = 170, ROW = 24, MARGIN = 10;
    private static final int BACKGROUND = 0xC0202020, WHITE = 0xFFFFFFFF;

    private final FogBlockEntity fog;
    private final FogSettings original;
    private int color, thickness, height, spread, glow;
    private boolean saved;
    private int top;

    public FogScreen(FogBlockEntity fog) {
        super(Component.translatable("block.floofland_tweaks.fog_block"));
        this.fog = fog;
        original = fog.settings();
        color = original.color();
        thickness = original.thickness();
        height = original.height();
        spread = original.spread();
        glow = original.glow();
    }

    @Override
    protected void init() {
        int x = MARGIN * 2, w = PANEL_WIDTH - MARGIN * 2;
        top = Math.max(4, (super.height - (ROW * 6 + 30)) / 2);
        int y = top + 22;
        add(CycleButton.<FogSettings.Color>builder(c -> Component.literal(c.label), FogSettings.Color.values()[color]).withValues(List.of(FogSettings.Color.values()))
                .create(x, y, w, 20, Component.literal("Color"), (button, value) -> { color = value.ordinal(); preview(); }), "Click for the next color, Shift-click for the one before.");
        add(new ValueSlider(x, y += ROW, w, "Thickness", FogSettings.THICKNESS_MIN, FogSettings.THICKNESS_MAX, 1, thickness, FogScreen::whole,
                v -> { thickness = (int) v; preview(); }), "1 is a light haze, 10 hides what's behind it.");
        add(new ValueSlider(x, y += ROW, w, "Height", FogSettings.HEIGHT_MIN, FogSettings.HEIGHT_MAX, 1, height, FogScreen::whole,
                v -> { height = (int) v; preview(); }), "About how many blocks up from the floor the fog reaches.");
        add(new ValueSlider(x, y += ROW, w, "Spread", FogSettings.SPREAD_MIN, FogSettings.SPREAD_MAX, 1, spread, FogScreen::whole,
                v -> { spread = (int) v; preview(); }), "How many blocks the fog reaches out to each side. It flows around things and through doorways, not through walls.");
        add(new ValueSlider(x, y += ROW, w, "Glow", FogSettings.GLOW_MIN, FogSettings.GLOW_MAX, 1, glow, v -> v == 0 ? "off" : whole(v),
                v -> { glow = (int) v; preview(); }), "How bright the fog is in the dark. It doesn't light up blocks or stop mobs. Off means it is only as bright as the place around it.");
        y += ROW;
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> { save(); onClose(); }).bounds(x, y, w / 2 - 2, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"), button -> onClose()).bounds(x + w / 2 + 2, y, w / 2 - 2, 20).build());
    }

    private static String whole(double value) {
        return Integer.toString((int) value);
    }

    private void add(AbstractWidget widget, String help) {
        widget.setTooltip(Tooltip.create(Component.literal(help)));
        addRenderableWidget(widget);
    }

    private FogSettings chosen() {
        return new FogSettings(color, thickness, height, spread, glow);
    }

    /** Only on this computer until Done is pressed. */
    private void preview() {
        fog.setSettings(chosen());
    }

    private void save() {
        saved = true;
        if (!chosen().equals(original)) {
            ClientPlayNetworking.send(new UpdateFogPayload(fog.getBlockPos(), chosen()));
        }
    }

    @Override
    public void removed() {
        if (!saved) {
            fog.setSettings(original);
        }
        super.removed();
    }

    /** No blur or dark overlay, so you can see the fog behind the panel. */
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        graphics.fill(MARGIN, top, MARGIN + PANEL_WIDTH, top + ROW * 6 + 30, BACKGROUND);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(font, title, MARGIN + PANEL_WIDTH / 2, top + 8, WHITE);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
