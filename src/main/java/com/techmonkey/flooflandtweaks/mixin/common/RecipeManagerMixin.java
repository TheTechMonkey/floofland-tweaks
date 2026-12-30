package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.recipepriority.RecipePriority;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Recipe priority: sorts the recipes once per load, after tags are ready, so crafting is no slower. */
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
    @Shadow
    @Final
    private RecipeMap recipes;

    @Inject(method = "finalizeRecipeLoading", at = @At("TAIL"))
    private void floofland_tweaks$specificFirst(FeatureFlagSet enabledFeatures, CallbackInfo ci) {
        RecipeMapAccessor map = (RecipeMapAccessor) (Object) recipes;
        map.floofland_tweaks$setByType(RecipePriority.specificFirst(map.floofland_tweaks$getByType()));
    }
}
