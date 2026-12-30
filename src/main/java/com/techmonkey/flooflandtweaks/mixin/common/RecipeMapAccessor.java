package com.techmonkey.flooflandtweaks.mixin.common;

import com.google.common.collect.Multimap;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Recipe priority: the list the game searches when it looks for a recipe that fits. */
@Mixin(RecipeMap.class)
public interface RecipeMapAccessor {
    @Accessor("byType")
    Multimap<RecipeType<?>, RecipeHolder<?>> floofland_tweaks$getByType();

    @Mutable
    @Accessor("byType")
    void floofland_tweaks$setByType(Multimap<RecipeType<?>, RecipeHolder<?>> byType);
}
