package com.techmonkey.flooflandtweaks.mixin.client;

import com.techmonkey.flooflandtweaks.playertweaks.PlayerTweaks;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No "Interact with other players / Press P" pop-up when joining a server for the first time. */
@Mixin(Gui.class)
public class GuiMixin {
    @Inject(method = "addSocialInteractionsToast", at = @At("HEAD"), cancellable = true)
    private void flooflandTweaks$noOtherPlayersPopUp(CallbackInfo ci) {
        if (PlayerTweaks.hidePopUps()) {
            ci.cancel();
        }
    }
}
