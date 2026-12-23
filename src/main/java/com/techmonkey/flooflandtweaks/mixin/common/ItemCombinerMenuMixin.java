package com.techmonkey.flooflandtweaks.mixin.common;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Shift-clicking the anvil result does one job. The game repeats a shift-click while the result slot refills, and with
 * stacked books it would run through all of them, only checking the player's levels the first time.
 */
@Mixin(ItemCombinerMenu.class)
public abstract class ItemCombinerMenuMixin {
    @Inject(method = "quickMoveStack", at = @At("RETURN"), cancellable = true)
    private void smartStacks$oneAnvilJobPerClick(Player player, int slotIndex, CallbackInfoReturnable<ItemStack> cir) {
        ItemCombinerMenu menu = (ItemCombinerMenu) (Object) this;
        if (menu instanceof AnvilMenu && slotIndex == menu.getResultSlot()) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }
}
