package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.smartstacks.SmartStacks;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

/** Lets the "stack single items" setting take effect right away, without a restart. */
@Mixin(ItemStack.class)
public abstract class ItemStackSizeMixin implements ItemInstance {
    @Override
    public int getMaxStackSize() {
        ItemStack stack = (ItemStack) (Object) this;
        return SmartStacks.currentMaxStackSize(stack.getItem(), stack.getOrDefault(DataComponents.MAX_STACK_SIZE, 1));
    }
}
