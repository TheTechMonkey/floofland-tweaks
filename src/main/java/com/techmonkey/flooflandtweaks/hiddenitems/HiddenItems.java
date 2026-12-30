package com.techmonkey.flooflandtweaks.hiddenitems;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;

/**
 * Hidden items: things nobody uses are gone from the creative menu and JEI, and their recipes don't load.
 * The items still exist, so anything already placed or stored keeps working. Values come from the Floofland Tweaks settings.
 */
public final class HiddenItems {
    /** Parts of Tom's Simple Storage that never get used in the Floofland pack. */
    public static final List<String> DEFAULTS = List.of(
            "toms_storage:wireless_terminal",
            "toms_storage:adv_wireless_terminal",
            "toms_storage:inventory_proxy",
            "toms_storage:level_emitter",
            "toms_storage:inventory_configurator");
    /** Keeps the list well inside the settings packet's size limit. */
    private static final int MAX_CHARACTERS = 24000;

    private static volatile Set<Identifier> hidden = Set.of();
    private static volatile Runnable clientListener = () -> { };

    private HiddenItems() {
    }

    /** Valid ids only, lower case, no repeats, in the order given. */
    public static List<String> normalize(Collection<String> items) {
        Set<String> result = new LinkedHashSet<>();
        int characters = 0;
        for (String item : items) {
            Identifier id = item == null ? null : Identifier.tryParse(item.trim().toLowerCase(Locale.ROOT));
            if (id == null || id.getPath().isEmpty()) {
                continue;
            }
            characters += id.toString().length() + 3;
            if (characters > MAX_CHARACTERS) {
                break;
            }
            result.add(id.toString());
        }
        return new ArrayList<>(result);
    }

    public static void apply(boolean enabled, List<String> items) {
        Set<Identifier> next = new LinkedHashSet<>();
        if (enabled) {
            for (String item : items) {
                Identifier id = Identifier.tryParse(item);
                if (id != null) {
                    next.add(id);
                }
            }
        }
        if (next.equals(hidden)) {
            return;
        }
        hidden = Set.copyOf(next);
        clientListener.run();
    }

    /** The client uses this to refresh the creative menu and JEI. It can be called from any thread. */
    public static void onChange(Runnable listener) {
        clientListener = listener;
    }

    public static Set<Identifier> hidden() {
        return hidden;
    }

    public static boolean isHidden(ItemStack stack) {
        return !hidden.isEmpty() && !stack.isEmpty() && isHidden(stack.typeHolder());
    }

    private static boolean isHidden(Holder<Item> item) {
        return item.unwrapKey().map(key -> hidden.contains(key.identifier())).orElse(false);
    }

    /** True when everything this recipe makes is hidden. Recipes that don't say what they make are left alone. */
    public static boolean hidesRecipe(Recipe<?> recipe) {
        if (hidden.isEmpty()) {
            return false;
        }
        try {
            List<RecipeDisplay> displays = recipe.display();
            return !displays.isEmpty() && displays.stream().allMatch(display -> isHiddenResult(display.result()));
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static boolean isHiddenResult(SlotDisplay result) {
        if (result instanceof SlotDisplay.ItemStackSlotDisplay stack) {
            return isHidden(stack.stack().item());
        }
        return result instanceof SlotDisplay.ItemSlotDisplay item && isHidden(item.item());
    }

    /** The same collection when nothing in it is hidden, otherwise a copy without the hidden items. */
    public static Collection<ItemStack> withoutHidden(Collection<ItemStack> stacks) {
        if (hidden.isEmpty() || stacks.stream().noneMatch(HiddenItems::isHidden)) {
            return stacks;
        }
        List<ItemStack> visible = new ArrayList<>(stacks.size());
        for (ItemStack stack : stacks) {
            if (!isHidden(stack)) {
                visible.add(stack);
            }
        }
        return visible;
    }
}
