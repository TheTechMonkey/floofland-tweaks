package com.techmonkey.flooflandtweaks.grindstone;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.GrindstoneScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/** Adds the Pick, Split and All buttons beside the grindstone screen. */
public final class GrindstoneDisenchantmentClient implements ClientModInitializer {
    private static final int GRINDSTONE_WIDTH = 176;
    private static final int GRINDSTONE_HEIGHT = 166;

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(ExtractResultPayload.TYPE, (payload, context) -> ClientController.handleResult(payload));

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof GrindstoneScreen grindstoneScreen)) {
                return;
            }
            int left = (scaledWidth - GRINDSTONE_WIDTH) / 2;
            int top = (scaledHeight - GRINDSTONE_HEIGHT) / 2;
            int buttonX = Math.max(4, left - 80);

            Screens.getWidgets(screen).add(Button.builder(Component.translatable("floofland_tweaks.grindstone.button.pick"), ignored -> {
                ItemStack source = grindstoneScreen.getMenu().getSlot(0).getItem();
                if (source.isEmpty() || EnchantmentHelper.getEnchantmentsForCrafting(source).isEmpty()) {
                    ClientController.handleResult(new ExtractResultPayload(ExtractResultPayload.INVALID, 0));
                    return;
                }
                client.gui.setScreen(new EnchantmentSelectionScreen(grindstoneScreen, grindstoneScreen.getMenu().containerId, source.copy()));
            }).bounds(buttonX, top + 4, 76, 20).build());

            Screens.getWidgets(screen).add(Button.builder(Component.translatable("floofland_tweaks.grindstone.button.split"),
                ignored -> ClientController.split(grindstoneScreen)).bounds(buttonX, top + 28, 76, 20).build());

            Screens.getWidgets(screen).add(Button.builder(Component.translatable("floofland_tweaks.grindstone.button.all"),
                ignored -> ClientController.all(grindstoneScreen)).bounds(buttonX, top + 52, 76, 20).build());

            ScreenEvents.afterExtract(screen).register((ignored, graphics) -> {
                Component status = ClientController.status();
                if (status == null) {
                    return;
                }
                graphics.nextStratum();
                Font font = client.font;
                int textWidth = Math.max(40, Math.min(140, scaledWidth - buttonX - 8));
                var lines = font.split(status, textWidth);
                int statusY = top + 78;
                for (int i = 0; i < lines.size(); i++) {
                    graphics.text(font, lines.get(i), buttonX, statusY + i * font.lineHeight, 0xFFFFFF55);
                }
            });
        });
    }
}
