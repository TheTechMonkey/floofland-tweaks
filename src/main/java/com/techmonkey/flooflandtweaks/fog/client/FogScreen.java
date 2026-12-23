package com.techmonkey.flooflandtweaks.fog.client;

import com.techmonkey.flooflandtweaks.fog.FogBlockEntity;
import com.techmonkey.flooflandtweaks.fog.FogSettings;
import com.techmonkey.flooflandtweaks.fog.UpdateFogPayload;
import com.techmonkey.flooflandtweaks.settings.modmenu.ValueSlider;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** A fog block's settings. The fog changes while you move the sliders; Done saves it for everyone, Cancel puts it back. */
public final class FogScreen extends Screen {
    private static final int ROW = 24, MARGIN = 10, SLIDER_WIDTH = 140, CODE_LABEL = 32;
    private static final int PANEL_WIDTH = MARGIN * 3 + SLIDER_WIDTH + FogColorPicker.WIDTH, PANEL_HEIGHT = 22 + FogColorPicker.HEIGHT + 36;
    private static final int BACKGROUND = 0xC0202020, WHITE = 0xFFFFFFFF;

    private final FogBlockEntity fog;
    private final FogSettings original;
    private int color, thickness, height, spread, glow;
    private boolean saved;
    private int top;
    private FogColorPicker picker;
    private EditBox code;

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
        int x = MARGIN * 2, w = SLIDER_WIDTH;
        top = Math.max(4, (super.height - PANEL_HEIGHT) / 2);
        int y = top + 22;
        add(new ValueSlider(x, y, w, "Thickness", FogSettings.THICKNESS_MIN, FogSettings.THICKNESS_MAX, 1, thickness, FogScreen::whole,
                v -> { thickness = (int) v; preview(); }), "1 is a light haze, 10 hides what's behind it.");
        add(new ValueSlider(x, y += ROW, w, "Height", FogSettings.HEIGHT_MIN, FogSettings.HEIGHT_MAX, 1, height, FogScreen::whole,
                v -> { height = (int) v; preview(); }), "About how many blocks up from the floor the fog reaches.");
        add(new ValueSlider(x, y += ROW, w, "Spread", FogSettings.SPREAD_MIN, FogSettings.SPREAD_MAX, 1, spread, FogScreen::whole,
                v -> { spread = (int) v; preview(); }), "How many blocks the fog reaches out along the floor. It flows around things and through doorways, not through walls. Up high, it pours over the edge and spreads out below.");
        add(new ValueSlider(x, y += ROW, w, "Glow", FogSettings.GLOW_MIN, FogSettings.GLOW_MAX, 1, glow, v -> v == 0 ? "off" : whole(v),
                v -> { glow = (int) v; preview(); }), "How bright the fog is in the dark. It doesn't light up blocks or stop mobs. Off means it is only as bright as the place around it.");
        int bottom = top + PANEL_HEIGHT - 28;
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> { save(); onClose(); }).bounds(x, bottom, w / 2 - 2, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"), button -> onClose()).bounds(x + w / 2 + 2, bottom, w / 2 - 2, 20).build());

        int colorX = x + w + MARGIN;
        picker = new FogColorPicker(colorX, top + 22, color, picked -> {
            color = picked;
            showCode();
            preview();
        });
        addRenderableWidget(picker);
        code = new EditBox(font, colorX + CODE_LABEL, bottom + 2, FogColorPicker.WIDTH - CODE_LABEL - 24, 16, Component.literal("Color code"));
        code.setMaxLength(7);
        showCode();
        code.setResponder(this::typed);
        code.setTooltip(Tooltip.create(Component.literal("The color as a web code, such as #9E73F2. Copy it to use the same color in another fog block.")));
        addRenderableWidget(code);
    }

    private void showCode() {
        String text = String.format("#%06X", color);
        if (!code.getValue().equals(text)) {
            code.setValue(text);
        }
    }

    private void typed(String text) {
        String digits = text.startsWith("#") ? text.substring(1) : text;
        if (digits.matches("[0-9a-fA-F]{6}") && Integer.parseInt(digits, 16) != color) {
            color = Integer.parseInt(digits, 16);
            picker.show(color);
            preview();
        }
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
        graphics.fill(MARGIN, top, MARGIN + PANEL_WIDTH, top + PANEL_HEIGHT, BACKGROUND);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(font, title, MARGIN + PANEL_WIDTH / 2, top + 8, WHITE);
        graphics.text(font, "Color", code.getX() - CODE_LABEL, code.getY() + 4, WHITE);
        int sample = code.getX() + code.getWidth() + 4;
        graphics.fill(sample, code.getY() - 2, sample + 20, code.getY() + 18, WHITE);
        graphics.fill(sample + 1, code.getY() - 1, sample + 19, code.getY() + 17, 0xFF000000 | color);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
