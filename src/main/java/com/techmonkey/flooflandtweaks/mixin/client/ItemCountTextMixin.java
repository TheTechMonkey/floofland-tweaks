package com.techmonkey.flooflandtweaks.mixin.client;

import com.techmonkey.flooflandtweaks.smartstacks.client.SmartStacksClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Big counts are drawn shortened (12K, 1.2M) so they fit in the slot. */
@Mixin(GuiGraphicsExtractor.class)
public class ItemCountTextMixin {
    @Redirect(method = "itemCount", at = @At(value = "INVOKE", target = "Ljava/lang/String;valueOf(I)Ljava/lang/String;"))
    private String smartStacks$shortenCount(int count) {
        return SmartStacksClient.shortCount(count);
    }
}
