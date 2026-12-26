package com.techmonkey.flooflandtweaks.playertweaks;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.ServerRecipeBook;
import net.minecraft.world.item.crafting.RecipeHolder;

/** Player tweaks: everyone knows every recipe, advancements stay quiet, and three corner pop-ups are hidden. Values come from the Floofland Tweaks settings. */
public final class PlayerTweaks {
    /** How often to look for recipes a player doesn't have yet (after /reload, a Recipe Keeper edit or a settings change). */
    private static final int CHECK_TICKS = 100;
    private static volatile boolean unlockAllRecipes = true;
    private static volatile boolean quietAdvancements = true;
    private static volatile boolean hidePopUps = true;

    private PlayerTweaks() {
    }

    public static void init() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> unlockRecipes(handler.getPlayer()));
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % CHECK_TICKS == 0) {
                server.getPlayerList().getPlayers().forEach(PlayerTweaks::unlockRecipes);
            }
        });
    }

    public static void apply(boolean unlockAll, boolean quiet, boolean hide) {
        unlockAllRecipes = unlockAll;
        quietAdvancements = quiet;
        hidePopUps = hide;
    }

    public static boolean quietAdvancements() {
        return quietAdvancements;
    }

    public static boolean hidePopUps() {
        return hidePopUps;
    }

    /** Adds the missing recipes without the "new recipes" pop-ups, by resending the whole book as if the player just joined. */
    private static void unlockRecipes(ServerPlayer player) {
        if (!unlockAllRecipes) {
            return;
        }
        ServerRecipeBook book = player.getRecipeBook();
        boolean added = false;
        for (RecipeHolder<?> recipe : player.level().getServer().getRecipeManager().getLearnableRecipes()) {
            if (!book.contains(recipe.id())) {
                book.add(recipe.id());
                added = true;
            }
        }
        if (added) {
            book.sendInitialRecipeBook(player);
        }
    }
}
