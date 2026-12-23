package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.smartstacks.SmartStacks;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The anvil uses one enchanted book from a stack per job. Vanilla empties both slots. */
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {
    @Unique
    private boolean smartStacks$usedSecondSlot;

    private AnvilMenuMixin(MenuType<?> menuType, int containerId, Inventory inventory, ContainerLevelAccess access, ItemCombinerMenuSlotDefinition definition) {
        super(menuType, containerId, inventory, access, definition);
    }

    /** Combining works on one book from the first slot. Renaming alone still renames the whole stack. */
    @ModifyVariable(method = "createResult", at = @At("STORE"), ordinal = 0)
    private ItemStack smartStacks$combineOne(ItemStack input) {
        return SmartStacks.isStackOfSingles(input) && !inputSlots.getItem(1).isEmpty() ? input.copyWithCount(1) : input;
    }

    @Inject(method = "onTake", at = @At("HEAD"))
    private void smartStacks$rememberSecondSlot(Player player, ItemStack carried, CallbackInfo ci) {
        smartStacks$usedSecondSlot = !inputSlots.getItem(1).isEmpty();
    }

    @Redirect(method = "onTake", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/Container;setItem(ILnet/minecraft/world/item/ItemStack;)V", ordinal = 2))
    private void smartStacks$useOneBook(Container container, int slot, ItemStack empty) {
        smartStacks$takeOne(container, slot, empty);
    }

    @Redirect(method = "onTake", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/Container;setItem(ILnet/minecraft/world/item/ItemStack;)V", ordinal = 3))
    private void smartStacks$useOneInput(Container container, int slot, ItemStack empty) {
        if (smartStacks$usedSecondSlot) {
            smartStacks$takeOne(container, slot, empty);
        } else {
            container.setItem(slot, empty);
        }
    }

    @Unique
    private static void smartStacks$takeOne(Container container, int slot, ItemStack empty) {
        ItemStack stack = container.getItem(slot);
        container.setItem(slot, SmartStacks.isStackOfSingles(stack) ? stack.copyWithCount(stack.getCount() - 1) : empty);
    }
}
