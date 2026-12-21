package com.techmonkey.flooflandtweaks.grindstone;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/** Lists the item's enchantments so one can be picked to move onto a book. */
public final class EnchantmentSelectionScreen extends Screen {
    private final Screen parent;
    private final int containerId;
    private final List<Choice> choices;

    public EnchantmentSelectionScreen(Screen parent, int containerId, ItemStack source) {
        super(Component.translatable("floofland_tweaks.grindstone.screen.choose"));
        this.parent = parent;
        this.containerId = containerId;
        this.choices = new ArrayList<>();
        for (var entry : EnchantmentHelper.getEnchantmentsForCrafting(source).entrySet()) {
            Holder<Enchantment> enchantment = entry.getKey();
            choices.add(new Choice(enchantment.getRegisteredName(), Enchantment.getFullname(enchantment, entry.getIntValue())));
        }
    }

    @Override
    protected void init() {
        int buttonWidth = 220;
        int x = (width - buttonWidth) / 2;
        int y = 42;
        for (Choice choice : choices) {
            addRenderableWidget(Button.builder(choice.name(), ignored -> {
                ClientController.extract(containerId, choice.id());
                this.minecraft.gui.setScreen(parent);
            }).bounds(x, y, buttonWidth, 20).build());
            y += 24;
        }
        addRenderableWidget(Button.builder(Component.translatable("floofland_tweaks.grindstone.button.cancel"), ignored -> onClose())
            .bounds(x, Math.min(height - 28, y + 8), buttonWidth, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(font, title, width / 2, 18, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }

    private record Choice(String id, Component name) {
    }
}
