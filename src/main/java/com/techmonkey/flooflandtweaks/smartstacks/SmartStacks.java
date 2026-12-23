package com.techmonkey.flooflandtweaks.smartstacks;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MinecartItem;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.CakeBlock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Every item that can already stack (vanilla stack size above 1) stacks up to {@link #BIG_STACK_SIZE}.
 * So do the single items in {@link #isSmartSingle}, like potions, stews, filled buckets, boats and beds: using one takes
 * only one from the stack (mixins fix the few places where the game replaces the whole stack). That part can be turned
 * off while playing. Tools, weapons, armor, discs, totems and anything that holds other items always stay single.
 */
public final class SmartStacks implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("floofland_tweaks");

    /** Half of the largest int, so adding two full stacks together can never overflow. */
    public static final int BIG_STACK_SIZE = Integer.MAX_VALUE / 2;

    /** Each raised item's stack size before this mod changed it. Used where vanilla balance matters. */
    private static final Map<Item, Integer> ORIGINAL_STACK_SIZES = new ConcurrentHashMap<>();

    /** Items vanilla never stacks that this mod does. */
    private static final Set<Item> SMART_SINGLES = ConcurrentHashMap.newKeySet();

    private static volatile boolean stackSingles = true;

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
        if (damageable) {
            return false;
        }
        if (currentStackSize <= 1) {
            if (!isSmartSingle(item)) {
                return false;
            }
            SMART_SINGLES.add(item);
        }
        if (currentStackSize != BIG_STACK_SIZE) {
            ORIGINAL_STACK_SIZES.put(item, currentStackSize);
        }
        return true;
    }

    private static boolean isSmartSingle(Item item) {
        // Boats, minecarts, beds and cakes from any mod work like the vanilla ones.
        if (item.getClass() == BoatItem.class || item.getClass() == MinecartItem.class) {
            return true;
        }
        if (item instanceof BlockItem blockItem && (blockItem.getBlock() instanceof BedBlock || blockItem.getBlock() instanceof CakeBlock)) {
            return true;
        }
        if (item == Items.POTION || item == Items.SPLASH_POTION || item == Items.LINGERING_POTION
                || item == Items.MUSHROOM_STEW || item == Items.RABBIT_STEW || item == Items.BEETROOT_SOUP || item == Items.SUSPICIOUS_STEW
                || item == Items.WATER_BUCKET || item == Items.LAVA_BUCKET || item == Items.POWDER_SNOW_BUCKET || item == Items.MILK_BUCKET
                || item == Items.SADDLE || item == Items.ENCHANTED_BOOK || item == Items.GOAT_HORN) {
            return true;
        }
        Identifier id = BuiltInRegistries.ITEM.getKey(item);
        return id.getNamespace().equals("minecraft") && id.getPath().endsWith("_banner_pattern");
    }

    /** Turns stacking of the normally single items on or off. Items that already stack in vanilla are not affected. */
    public static void apply(boolean stackSingleItems) {
        stackSingles = stackSingleItems;
    }

    /** The stack size to use right now for an item whose component says {@code componentSize}. */
    public static int currentMaxStackSize(Item item, int componentSize) {
        return !stackSingles && componentSize == BIG_STACK_SIZE && SMART_SINGLES.contains(item) ? 1 : componentSize;
    }

    /** True for a stack of more than one of a normally single item, which vanilla code doesn't expect. */
    public static boolean isStackOfSingles(ItemStack stack) {
        return stack.getCount() > 1 && SMART_SINGLES.contains(stack.getItem());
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
