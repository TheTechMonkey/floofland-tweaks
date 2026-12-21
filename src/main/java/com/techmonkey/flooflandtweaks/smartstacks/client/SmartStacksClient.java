package com.techmonkey.flooflandtweaks.smartstacks.client;

import java.text.NumberFormat;
import java.util.Locale;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** Shows the exact count in the tooltip once the slot number is shortened (1000 and up). */
public final class SmartStacksClient implements ClientModInitializer {
    private static final int SHORTEN_FROM = 1000;

    @Override
    public void onInitializeClient() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipFlag, lines) -> {
            if (stack.getCount() >= SHORTEN_FROM) {
                String exactCount = NumberFormat.getIntegerInstance(Locale.ROOT).format(stack.getCount());
                lines.add(1, Component.literal("Count: " + exactCount).withStyle(ChatFormatting.GRAY));
            }
        });
    }

    /** 999, 1.2K, 12K, 123K, 1.2M, 12M, 123M, 1.0B: never more than 4 characters, so it fits a slot. */
    public static String shortCount(int count) {
        if (count < SHORTEN_FROM) {
            return Integer.toString(count);
        }
        String[] suffixes = {"K", "M", "B"};
        double value = count;
        int suffixIndex = -1;
        while (value >= 1000 && suffixIndex < suffixes.length - 1) {
            value /= 1000;
            suffixIndex++;
        }
        if (value < 10) {
            return String.format(Locale.ROOT, "%.1f%s", Math.floor(value * 10) / 10, suffixes[suffixIndex]);
        }
        return ((int) value) + suffixes[suffixIndex];
    }
}
