package com.techmonkey.flooflandtweaks.mixin.common;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.techmonkey.flooflandtweaks.playertweaks.PlayerTweaks;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.server.PlayerAdvancements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Quiet advancements: this call only sends the "has made the advancement" chat line. Rewards are given before it. */
@Mixin(PlayerAdvancements.class)
public class PlayerAdvancementsMixin {
    @WrapOperation(method = "award", at = @At(value = "INVOKE", target = "Ljava/util/Optional;ifPresent(Ljava/util/function/Consumer;)V"))
    private void flooflandTweaks$noChatAnnouncement(Optional<?> display, Consumer<?> announce, Operation<Void> original) {
        if (!PlayerTweaks.quietAdvancements()) {
            original.call(display, announce);
        }
    }
}
