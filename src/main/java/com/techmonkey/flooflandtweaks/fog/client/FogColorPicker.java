package com.techmonkey.flooflandtweaks.fog.client;

import com.techmonkey.flooflandtweaks.fog.FogSettings;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Picks a color: rows of swatches to click, and below them a shade square with a rainbow bar for any other color. */
public final class FogColorPicker extends AbstractWidget {
    public static final int COLUMNS = 12, ROWS = 6, CELL = 12;
    public static final int WIDTH = COLUMNS * CELL, SQUARE_TOP = ROWS * CELL + 4, SQUARE_HEIGHT = 40, BAR_TOP = SQUARE_TOP + SQUARE_HEIGHT + 4, BAR_HEIGHT = 10;
    public static final int HEIGHT = BAR_TOP + BAR_HEIGHT;
    /** Saturation and brightness of the swatch rows under the ready-made colors. */
    private static final float[][] SHADES = { { 0.25F, 1.0F }, { 0.5F, 1.0F }, { 0.9F, 1.0F }, { 0.9F, 0.65F }, { 0.8F, 0.35F } };
    private static final int WHITE = 0xFFFFFFFF, BLACK = 0xFF000000;

    private enum Part { NONE, SWATCHES, SQUARE, BAR }

    private final IntConsumer onPick;
    private int color;
    private float hue, saturation, brightness;
    private Part held = Part.NONE;

    public FogColorPicker(int x, int y, int color, IntConsumer onPick) {
        super(x, y, WIDTH, HEIGHT, Component.literal("Fog color"));
        this.onPick = onPick;
        show(color);
    }

    /** Shows this color without reporting it. */
    public void show(int color) {
        this.color = color;
        float red = (color >> 16 & 255) / 255.0F, green = (color >> 8 & 255) / 255.0F, blue = (color & 255) / 255.0F;
        float max = Math.max(red, Math.max(green, blue)), range = max - Math.min(red, Math.min(green, blue));
        brightness = max;
        saturation = max == 0 ? 0 : range / max;
        // A grey has no hue of its own, so the rainbow bar stays where it was.
        if (range > 0) {
            float sixth = max == red ? (green - blue) / range : max == green ? 2 + (blue - red) / range : 4 + (red - green) / range;
            hue = (sixth / 6 + 1) % 1;
        }
    }

    /** The color of one swatch. */
    public static int swatch(int column, int row) {
        return row == 0 ? FogSettings.READY_MADE[column] : fromHsv(column / (float) COLUMNS, SHADES[row - 1][0], SHADES[row - 1][1]);
    }

    private static int fromHsv(float hue, float saturation, float brightness) {
        int color = 0;
        for (int channel : new int[] { 5, 3, 1 }) {
            float k = (channel + hue * 6) % 6;
            color = color << 8 | Math.round((brightness - brightness * saturation * Math.max(0, Math.min(1, Math.min(k, 4 - k)))) * 255);
        }
        return color;
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        double y = event.y() - getY();
        held = y < ROWS * CELL ? Part.SWATCHES : y >= SQUARE_TOP && y < SQUARE_TOP + SQUARE_HEIGHT ? Part.SQUARE : y >= BAR_TOP ? Part.BAR : Part.NONE;
        pick(event.x(), event.y());
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        pick(event.x(), event.y());
    }

    @Override
    public void onRelease(MouseButtonEvent event) {
        held = Part.NONE;
    }

    private void pick(double mouseX, double mouseY) {
        double x = Math.max(0, Math.min(WIDTH - 1, mouseX - getX())), y = mouseY - getY();
        switch (held) {
            case SWATCHES -> show(swatch((int) x / CELL, (int) Math.max(0, Math.min(ROWS - 1, y / CELL))));
            case SQUARE -> {
                saturation = (float) (x / (WIDTH - 1));
                brightness = (float) (1 - Math.max(0, Math.min(1, (y - SQUARE_TOP) / (SQUARE_HEIGHT - 1))));
                color = fromHsv(hue, saturation, brightness);
            }
            case BAR -> {
                hue = (float) (x / WIDTH);
                // On a grey or black the bar would seem to do nothing, so start from a clear color.
                if (saturation < 0.05F || brightness < 0.05F) {
                    saturation = 0.7F;
                    brightness = Math.max(brightness, 0.9F);
                }
                color = fromHsv(hue, saturation, brightness);
            }
            default -> {
                return;
            }
        }
        onPick.accept(color);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        int left = getX(), top = getY();
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                int x = left + column * CELL, y = top + row * CELL, swatch = swatch(column, row);
                graphics.fill(x, y, x + CELL - 1, y + CELL - 1, BLACK | swatch);
                if (swatch == color) {
                    graphics.outline(x - 1, y - 1, CELL + 1, CELL + 1, WHITE);
                }
            }
        }
        int square = top + SQUARE_TOP, bar = top + BAR_TOP;
        for (int x = 0; x < WIDTH; x += 2) {
            graphics.fillGradient(left + x, square, left + x + 2, square + SQUARE_HEIGHT, BLACK | fromHsv(hue, x / (float) (WIDTH - 2), 1), BLACK);
            graphics.fill(left + x, bar, left + x + 2, bar + BAR_HEIGHT, BLACK | fromHsv(x / (float) WIDTH, 1, 1));
        }
        int x = left + Math.round(saturation * (WIDTH - 1)), y = square + Math.round((1 - brightness) * (SQUARE_HEIGHT - 1));
        graphics.outline(x - 3, y - 3, 7, 7, BLACK);
        graphics.outline(x - 2, y - 2, 5, 5, WHITE);
        int at = left + Math.min(WIDTH - 1, Math.round(hue * WIDTH));
        graphics.outline(at - 2, bar - 2, 5, BAR_HEIGHT + 4, BLACK);
        graphics.outline(at - 1, bar - 1, 3, BAR_HEIGHT + 2, WHITE);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
