package com.techmonkey.flooflandtweaks.settings.modmenu;

import com.techmonkey.flooflandtweaks.hiddenitems.HiddenItems;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** The list of hidden items: type an id or hold the item to add it, or take one off the list. The settings screen saves it. */
public class HiddenItemsScreen extends Screen {
    private static final int PANEL_WIDTH = 310;
    private static final int ROW = 22;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY = 0xFFA0A0A0;

    private final Screen parent;
    private final List<String> items;
    private final boolean editable;
    private final Consumer<List<String>> onDone;
    private EditBox input;
    private String typed = "";
    private String message = "";
    private int page;
    private int rows;
    private int left;
    private int listY;

    public HiddenItemsScreen(Screen parent, List<String> items, boolean editable, Consumer<List<String>> onDone) {
        super(Component.literal("Hidden items"));
        this.parent = parent;
        this.items = new ArrayList<>(items);
        this.editable = editable;
        this.onDone = onDone;
    }

    @Override
    protected void init() {
        left = (width - PANEL_WIDTH) / 2;
        int inputY = 40;
        input = new EditBox(font, left, inputY, 160, 20, Component.literal("Item id"));
        input.setMaxLength(128);
        input.setHint(Component.literal("mod:item"));
        input.setValue(typed);
        input.setResponder(text -> typed = text);
        input.active = editable;
        addRenderableWidget(input);
        Button add = Button.builder(Component.literal("Add"), button -> add(typed)).bounds(left + 165, inputY, 45, 20).build();
        add.active = editable;
        addRenderableWidget(add);
        Button addHeld = Button.builder(Component.literal("Add held item"), button -> addHeld()).bounds(left + 215, inputY, 95, 20).build();
        addHeld.active = editable && minecraft.player != null && !minecraft.player.getMainHandItem().isEmpty();
        addRenderableWidget(addHeld);

        listY = inputY + 40;
        int buttonsY = height - 28;
        rows = Math.max(1, (buttonsY - 6 - listY) / ROW);
        int pages = Math.max(1, (items.size() + rows - 1) / rows);
        page = Math.clamp(page, 0, pages - 1);
        for (int i = 0; i < rows && page * rows + i < items.size(); i++) {
            String id = items.get(page * rows + i);
            Button show = Button.builder(Component.literal("Show again"), button -> {
                items.remove(id);
                message = "";
                rebuildWidgets();
            }).bounds(left + PANEL_WIDTH - 80, listY + i * ROW, 80, 20).build();
            show.active = editable;
            addRenderableWidget(show);
        }
        Button previous = Button.builder(Component.literal("<"), button -> turn(-1)).bounds(left, buttonsY, 20, 20).build();
        previous.active = page > 0;
        addRenderableWidget(previous);
        Button next = Button.builder(Component.literal(">"), button -> turn(1)).bounds(left + PANEL_WIDTH - 20, buttonsY, 20, 20).build();
        next.active = page < pages - 1;
        addRenderableWidget(next);
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).bounds(width / 2 - 75, buttonsY, 150, 20).build());
    }

    private void turn(int by) {
        page += by;
        rebuildWidgets();
    }

    private void addHeld() {
        if (minecraft.player != null) {
            add(BuiltInRegistries.ITEM.getKey(minecraft.player.getMainHandItem().getItem()).toString());
        }
    }

    private void add(String text) {
        List<String> normal = HiddenItems.normalize(List.of(text));
        Identifier id = normal.isEmpty() ? null : Identifier.tryParse(normal.get(0));
        if (id == null || !BuiltInRegistries.ITEM.containsKey(id)) {
            message = "No item called \"" + text.trim() + "\".";
            return;
        }
        if (items.contains(id.toString())) {
            message = "Already hidden.";
            return;
        }
        items.add(id.toString());
        typed = "";
        message = "";
        page = Integer.MAX_VALUE;
        rebuildWidgets();
    }

    /** Done, Escape: back to the settings with the new list. Nothing is saved until Done is pressed there. */
    @Override
    public void onClose() {
        onDone.accept(items);
        this.minecraft.gui.setScreen(parent);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(font, title, width / 2, 10, WHITE);
        graphics.centeredText(font, "Gone from JEI, creative and crafting. Placed ones still work.", width / 2, 23, GRAY);
        graphics.text(font, message.isEmpty() && items.isEmpty() ? "Nothing is hidden." : message, left, listY - 14, GRAY);
        for (int i = 0; i < rows && page * rows + i < items.size(); i++) {
            String id = items.get(page * rows + i);
            int y = listY + i * ROW;
            ItemStack stack = BuiltInRegistries.ITEM.getOptional(Identifier.parse(id)).map(item -> item.getDefaultInstance()).orElse(ItemStack.EMPTY);
            if (!stack.isEmpty()) {
                graphics.item(stack, left, y + 2);
            }
            graphics.text(font, font.plainSubstrByWidth(stack.isEmpty() ? "(not installed)" : stack.getHoverName().getString(), 200), left + 22, y + 1, WHITE);
            graphics.text(font, font.plainSubstrByWidth(id, 200), left + 22, y + 11, GRAY);
        }
    }
}
