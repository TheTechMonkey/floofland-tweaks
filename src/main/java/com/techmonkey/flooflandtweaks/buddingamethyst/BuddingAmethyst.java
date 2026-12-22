package com.techmonkey.flooflandtweaks.buddingamethyst;

import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/**
 * Silk Touch picks up budding amethyst, which drops nothing at all in vanilla. The value comes from the Floofland
 * Tweaks settings and is read on every break, so switching it needs no reload.
 */
public final class BuddingAmethyst {
    private static volatile boolean silkTouchDrops = true;

    private BuddingAmethyst() {
    }

    public static void apply(boolean silkTouch) {
        silkTouchDrops = silkTouch;
    }

    /** The drops for this break. Unchanged unless it is budding amethyst, Silk Touch was used and nothing else dropped. */
    public static List<ItemStack> drops(BlockState state, LootParams.Builder params, List<ItemStack> vanilla) {
        if (!silkTouchDrops || state.getBlock() != Blocks.BUDDING_AMETHYST || !vanilla.isEmpty()) {
            return vanilla;
        }
        ItemInstance tool = params.getOptionalParameter(LootContextParams.TOOL);
        if (tool == null) {
            return vanilla;
        }
        var silkTouch = params.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH);
        return EnchantmentHelper.getItemEnchantmentLevel(silkTouch, tool) > 0 ? List.of(new ItemStack(Items.BUDDING_AMETHYST)) : vanilla;
    }
}
