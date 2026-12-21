package com.techmonkey.flooflandtweaks.mixin.common;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A bow with Infinity can fire with no arrow in the inventory, like in creative mode. */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "getProjectile", at = @At("RETURN"), cancellable = true)
    private void freeEnchants$infinityNeedsNoArrow(ItemStack weapon, CallbackInfoReturnable<ItemStack> cir) {
        if (!cir.getReturnValue().isEmpty() || !(weapon.getItem() instanceof BowItem)) {
            return;
        }
        Player player = (Player) (Object) this;
        var infinity = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.INFINITY);
        if (infinity.isPresent() && EnchantmentHelper.getItemEnchantmentLevel(infinity.get(), weapon) > 0) {
            cir.setReturnValue(new ItemStack(Items.ARROW));
        }
    }
}
