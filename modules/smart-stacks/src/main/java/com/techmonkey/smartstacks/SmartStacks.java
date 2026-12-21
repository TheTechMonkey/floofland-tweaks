package com.techmonkey.smartstacks;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Every item that can already stack (vanilla stack size above 1) stacks up to {@link #BIG_STACK_SIZE}.
 * Items that do not stack, like tools, armor, potions and filled buckets, are left alone.
 */
public final class SmartStacks implements ModInitializer {
    public static final String MOD_ID = "smart_stacks";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** Half of the largest int, so adding two full stacks together can never overflow. */
    public static final int BIG_STACK_SIZE = Integer.MAX_VALUE / 2;

    /** Each raised item's stack size before this mod changed it. Used where vanilla balance matters. */
    private static final Map<Item, Integer> ORIGINAL_STACK_SIZES = new ConcurrentHashMap<>();

    @Override
    public void onInitialize() {
        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(
                SmartStacks::shouldRaiseStackSize,
                (components, item) -> components.set(DataComponents.MAX_STACK_SIZE, BIG_STACK_SIZE)));
        LOGGER.info("Smart Stacks: stackable items now stack to {}", BIG_STACK_SIZE);
    }

    private static boolean shouldRaiseStackSize(Item item) {
        int currentStackSize = item.components().getOrDefault(DataComponents.MAX_STACK_SIZE, 1);
        boolean damageable = item.components().has(DataComponents.MAX_DAMAGE);
        if (damageable || currentStackSize <= 1) {
            return false;
        }
        if (currentStackSize != BIG_STACK_SIZE) {
            ORIGINAL_STACK_SIZES.put(item, currentStackSize);
        }
        return true;
    }

    /**
     * The stack size this item would have without Smart Stacks. A stack that carries its own
     * max stack size component (from a command or another mod) keeps that value.
     */
    public static int vanillaMaxStackSize(ItemInstance itemInstance) {
        int currentStackSize = itemInstance.getMaxStackSize();
        if (currentStackSize != BIG_STACK_SIZE) {
            return currentStackSize;
        }
        return ORIGINAL_STACK_SIZES.getOrDefault(itemInstance.typeHolder().value(), 64);
    }
}
