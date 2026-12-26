package com.techmonkey.flooflandtweaks.mixin.client;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.techmonkey.flooflandtweaks.playertweaks.PlayerTweaks;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** No "Chat messages can't be verified" pop-up when joining a server that doesn't require signed chat. */
@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @WrapWithCondition(method = "handleLogin", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/toasts/ToastManager;addToast(Lnet/minecraft/client/gui/components/toasts/Toast;)V"))
    private boolean flooflandTweaks$noChatWarning(ToastManager toastManager, Toast toast) {
        return !PlayerTweaks.hidePopUps();
    }
}
