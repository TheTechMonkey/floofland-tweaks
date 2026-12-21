package com.techmonkey.flooflandtweaks.mixin.client;

import com.techmonkey.flooflandtweaks.guitweaks.DarkGuiText;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Every piece of GUI text (vanilla or a mod's own drawing code) becomes one of these; swap the colour as it is made. */
@Mixin(GuiTextRenderState.class)
public class GuiTextRenderStateMixin {
	@Shadow @Final @Mutable private int color;

	@Inject(method = "<init>", at = @At("RETURN"))
	private void flooflandGui$whiteLabels(CallbackInfo ci) {
		this.color = DarkGuiText.recolor(this.color);
	}
}
