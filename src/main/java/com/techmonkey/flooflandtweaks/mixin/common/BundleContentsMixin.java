package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.smartstacks.SmartStacks;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.component.BundleContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Bundles weigh items by their vanilla stack size. Without this a bundle could hold about a
 * billion of anything, because each item would weigh almost nothing.
 */
@Mixin(BundleContents.class)
public class BundleContentsMixin {
    @Redirect(method = "getWeight", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemInstance;getMaxStackSize()I"))
    private static int smartStacks$weighByVanillaStackSize(ItemInstance itemInstance) {
        return SmartStacks.vanillaMaxStackSize(itemInstance);
    }
}
