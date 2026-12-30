package com.techmonkey.flooflandtweaks.mixin.client;

import com.techmonkey.flooflandtweaks.hiddenitems.HiddenItems;
import java.util.Collection;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hidden items: left out of every creative tab and the creative search. */
@Mixin(CreativeModeTab.class)
public abstract class CreativeModeTabMixin {
    @Inject(method = {"getDisplayItems", "getSearchTabDisplayItems"}, at = @At("RETURN"), cancellable = true)
    private void floofland_tweaks$withoutHidden(CallbackInfoReturnable<Collection<ItemStack>> cir) {
        Collection<ItemStack> all = cir.getReturnValue();
        Collection<ItemStack> visible = HiddenItems.withoutHidden(all);
        if (visible != all) {
            cir.setReturnValue(visible);
        }
    }
}
