package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.smartstacks.SmartStacks;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Taking the grindstone's result (its result slot is GrindstoneMenu$4) uses one enchanted book from each stack. */
@Mixin(targets = "net.minecraft.world.inventory.GrindstoneMenu$4")
public class GrindstoneResultSlotMixin {
    @Redirect(method = "onTake", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/Container;setItem(ILnet/minecraft/world/item/ItemStack;)V"))
    private void smartStacks$useOne(Container container, int slot, ItemStack empty) {
        ItemStack stack = container.getItem(slot);
        container.setItem(slot, SmartStacks.isStackOfSingles(stack) ? stack.copyWithCount(stack.getCount() - 1) : empty);
    }
}
