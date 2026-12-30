package com.techmonkey.flooflandtweaks.mixin.common;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMultimap;
import com.techmonkey.flooflandtweaks.hiddenitems.HiddenItems;
import net.minecraft.core.Holder;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hidden items: recipes that only make hidden items never get into the recipe list, so they are gone from crafting, JEI and the recipe book. */
@Mixin(RecipeMap.class)
public abstract class RecipeMapMixin {
    @Inject(method = "lambda$create$0", at = @At("HEAD"), cancellable = true)
    private static void floofland_tweaks$skipHidden(ImmutableMultimap.Builder<?, ?> byType, ImmutableMap.Builder<?, ?> byKey, Holder.Reference<Recipe<?>> recipe, CallbackInfo ci) {
        if (HiddenItems.hidesRecipe(recipe.value())) {
            ci.cancel();
        }
    }
}
