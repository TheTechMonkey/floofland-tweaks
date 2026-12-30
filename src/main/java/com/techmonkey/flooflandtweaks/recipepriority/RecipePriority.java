package com.techmonkey.flooflandtweaks.recipepriority;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/**
 * When two crafting recipes fit the same grid, the game takes whichever loaded first. This puts the more specific one
 * first, so sycamore planks make Cluttered's sycamore bookshelf and "any planks" makes the plain one.
 */
public final class RecipePriority {
    private RecipePriority() {
    }

    /** The same recipes with plain crafting recipes sorted from specific to general. Everything else keeps its place. */
    public static Multimap<RecipeType<?>, RecipeHolder<?>> specificFirst(Multimap<RecipeType<?>, RecipeHolder<?>> byType) {
        ImmutableMultimap.Builder<RecipeType<?>, RecipeHolder<?>> result = ImmutableMultimap.builder();
        for (RecipeType<?> type : byType.keySet()) {
            Collection<RecipeHolder<?>> recipes = byType.get(type);
            result.putAll(type, type == RecipeType.CRAFTING ? sorted(recipes) : recipes);
        }
        return result.build();
    }

    private static List<RecipeHolder<?>> sorted(Collection<RecipeHolder<?>> recipes) {
        Map<RecipeHolder<?>, Long> choices = new HashMap<>();
        List<RecipeHolder<?>> plain = new ArrayList<>();
        for (RecipeHolder<?> holder : recipes) {
            if (isPlain(holder.value())) {
                choices.put(holder, choices(holder.value()));
                plain.add(holder);
            }
        }
        // A stable sort: recipes that are equally specific keep the order they had.
        plain.sort(Comparator.comparingLong(choices::get));
        List<RecipeHolder<?>> result = new ArrayList<>(recipes.size());
        int next = 0;
        for (RecipeHolder<?> holder : recipes) {
            result.add(isPlain(holder.value()) ? plain.get(next++) : holder);
        }
        return result;
    }

    private static boolean isPlain(Recipe<?> recipe) {
        return recipe.getClass() == ShapedRecipe.class || recipe.getClass() == ShapelessRecipe.class;
    }

    /** How many different sets of items fit the recipe, as a rounded logarithm. 0 means every slot takes exactly one item. */
    private static long choices(Recipe<?> recipe) {
        Stream<Ingredient> ingredients = recipe instanceof ShapedRecipe shaped
                ? shaped.getIngredients().stream().flatMap(Optional::stream)
                : recipe.placementInfo().ingredients().stream();
        return Math.round(ingredients.mapToDouble(ingredient -> Math.log(Math.max(1, ingredient.items().distinct().count()))).sum() * 1_000_000);
    }
}
