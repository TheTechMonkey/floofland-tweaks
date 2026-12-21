package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.smartstacks.SmartStacks;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Comparators read containers as if stacks were vanilla sized, so item sorters and fill meters keep
 * working. A slot holding more than a vanilla stack counts as full.
 */
@Mixin(AbstractContainerMenu.class)
public class ComparatorSignalMixin {
    @Redirect(method = "getRedstoneSignalFromContainer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/Container;getMaxStackSize(Lnet/minecraft/world/item/ItemStack;)I"))
    private static int smartStacks$vanillaSlotLimit(Container container, ItemStack stack) {
        return Math.min(container.getMaxStackSize(stack), SmartStacks.vanillaMaxStackSize(stack));
    }

    @Redirect(method = "getRedstoneSignalFromContainer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getCount()I"))
    private static int smartStacks$countUpToVanillaStack(ItemStack stack) {
        return Math.min(stack.getCount(), SmartStacks.vanillaMaxStackSize(stack));
    }
}
