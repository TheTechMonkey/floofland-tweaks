package com.techmonkey.flooflandtweaks.mixin.client;

import com.techmonkey.flooflandtweaks.playertweaks.PlayerTweaks;
import net.minecraft.client.gui.components.toasts.RecipeToast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No "New Recipes Unlocked!" pop-up in the corner of the screen. */
@Mixin(RecipeToast.class)
public class RecipeToastMixin {
    @Inject(method = "addOrUpdate", at = @At("HEAD"), cancellable = true)
    private static void flooflandTweaks$noRecipePopUp(ToastManager toastManager, RecipeDisplay recipe, CallbackInfo ci) {
        if (PlayerTweaks.hidePopUps()) {
            ci.cancel();
        }
    }
}
