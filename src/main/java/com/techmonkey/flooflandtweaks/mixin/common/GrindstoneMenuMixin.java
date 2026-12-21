package com.techmonkey.flooflandtweaks.mixin.common;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Grindstone Disenchantment: the lower grindstone slot also takes blank books. */
@Mixin(GrindstoneMenu.class)
public abstract class GrindstoneMenuMixin {
    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V", at = @At("RETURN"))
    private void grindstoneDisenchantment$allowBooksInLowerSlot(int containerId, Inventory inventory, ContainerLevelAccess access, CallbackInfo ci) {
        GrindstoneMenu menu = (GrindstoneMenu) (Object) this;
        Slot original = menu.slots.get(1);
        Slot replacement = new Slot(original.container, original.getContainerSlot(), original.x, original.y, original.getSection()) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.BOOK) || stack.isDamageableItem() || !EnchantmentHelper.getEnchantmentsForCrafting(stack).isEmpty();
            }
        };
        replacement.index = original.index;
        menu.slots.set(1, replacement);
    }
}
