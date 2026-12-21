package com.techmonkey.flooflandtweaks.mixin.common;

import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Any two different enchantments can go on the same item (enchanting table and anvil). */
@Mixin(Enchantment.class)
public abstract class EnchantmentMixin {
    @Inject(method = "areCompatible", at = @At("HEAD"), cancellable = true)
    private static void freeEnchants$allowAnyCombination(Holder<Enchantment> first, Holder<Enchantment> second, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(!first.equals(second));
    }
}
