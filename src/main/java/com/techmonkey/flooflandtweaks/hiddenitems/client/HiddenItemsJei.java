package com.techmonkey.flooflandtweaks.hiddenitems.client;

import com.techmonkey.flooflandtweaks.FlooflandTweaks;
import com.techmonkey.flooflandtweaks.hiddenitems.HiddenItems;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** JEI plugin (loaded by JEI only): takes hidden items out of JEI's item list, and puts them back when they are shown again. */
public final class HiddenItemsJei implements IModPlugin {
    private static IJeiRuntime runtime;
    private static final List<ItemStack> removed = new ArrayList<>();
    private static Set<Identifier> lastHidden = Set.of();

    @Override
    public Identifier getPluginUid() {
        return FlooflandTweaks.id("hidden_items");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
        removed.clear();
        lastHidden = Set.of();
        refresh();
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
        removed.clear();
        lastHidden = Set.of();
    }

    static void refresh() {
        if (runtime == null) {
            return;
        }
        IIngredientManager manager = runtime.getIngredientManager();
        Set<Identifier> hidden = HiddenItems.hidden();

        List<ItemStack> back = new ArrayList<>();
        for (Identifier id : lastHidden) {
            if (hidden.contains(id)) {
                continue;
            }
            Item item = BuiltInRegistries.ITEM.getOptional(id).orElse(null);
            if (item == null) {
                continue;
            }
            List<ItemStack> stacks = removed.stream().filter(stack -> stack.is(item)).toList();
            // Hidden before JEI started, so JEI never listed it.
            back.addAll(stacks.isEmpty() ? List.of(item.getDefaultInstance()) : stacks);
        }
        removed.removeIf(stack -> !HiddenItems.isHidden(stack));
        if (!back.isEmpty()) {
            manager.addIngredientsAtRuntime(VanillaTypes.ITEM_STACK, back);
        }

        Collection<ItemStack> gone = manager.getAllItemStacks().stream().filter(HiddenItems::isHidden).toList();
        if (!gone.isEmpty()) {
            removed.addAll(gone);
            manager.removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, gone);
        }
        lastHidden = hidden;
    }
}
