package com.techmonkey.flooflandtweaks.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.techmonkey.flooflandtweaks.playertweaks.PlayerTweaks;
import net.minecraft.client.multiplayer.ClientAdvancements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Quiet advancements: no pop-up (and no sound, which belongs to the pop-up) in the corner of the screen. */
@Mixin(ClientAdvancements.class)
public class ClientAdvancementsMixin {
    @ModifyExpressionValue(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/advancements/DisplayInfo;showToast()Z"))
    private boolean flooflandTweaks$noToast(boolean showToast) {
        return showToast && !PlayerTweaks.quietAdvancements();
    }
}
