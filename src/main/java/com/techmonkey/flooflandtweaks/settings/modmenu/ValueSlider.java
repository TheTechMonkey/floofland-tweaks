package com.techmonkey.flooflandtweaks.settings.modmenu;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

/** A slider for a number with a fixed step, showing "Label: value". */
public class ValueSlider extends AbstractSliderButton {
    private final String label;
    private final double min, max, step;
    private final DoubleFunction<String> format;
    private final DoubleConsumer onChange;

    public ValueSlider(int x, int y, int width, String label, double min, double max, double step, double initial,
            DoubleFunction<String> format, DoubleConsumer onChange) {
        super(x, y, width, 20, Component.empty(), (initial - min) / (max - min));
        this.label = label;
        this.min = min;
        this.max = max;
        this.step = step;
        this.format = format;
        this.onChange = onChange;
        this.value = toFraction(snapped());
        updateMessage();
    }

    public double current() {
        return snapped();
    }

    private double snapped() {
        double raw = min + value * (max - min);
        double steps = Math.round((raw - min) / step);
        return Math.round(Math.min(max, Math.max(min, min + steps * step)) * 1000.0) / 1000.0;
    }

    private double toFraction(double v) {
        return (v - min) / (max - min);
    }

    @Override
    protected void updateMessage() {
        setMessage(Component.literal(label + ": " + format.apply(snapped())));
    }

    @Override
    protected void applyValue() {
        onChange.accept(snapped());
    }
}
