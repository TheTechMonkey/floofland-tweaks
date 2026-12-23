package com.techmonkey.flooflandtweaks.mixin.common;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SolidBucketItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Placing powder snow swaps whatever is in the hand for one empty bucket, which would delete a stack. With some
 * left, the stack stays in the hand and the empty bucket goes to the inventory.
 */
@Mixin(SolidBucketItem.class)
public class SolidBucketItemMixin {
    @Redirect(method = "useOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setItemInHand(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;)V"))
    private void smartStacks$keepRestOfStack(Player player, InteractionHand hand, ItemStack replacement) {
        ItemStack held = player.getItemInHand(hand);
        if (player.hasInfiniteMaterials() || held.isEmpty()) {
            player.setItemInHand(hand, replacement);
        } else {
            player.handleExtraItemsCreatedOnUse(replacement);
        }
    }
}
