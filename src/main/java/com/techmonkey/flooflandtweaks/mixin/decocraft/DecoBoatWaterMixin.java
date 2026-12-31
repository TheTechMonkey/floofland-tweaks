package com.techmonkey.flooflandtweaks.mixin.decocraft;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Boats draw a "no water here" shape into the water mask, and the water leaves those spots out. The game hands the mask
 * to its main render pass once, but Decocraft closes that pass before the water is drawn and opens a new one without it,
 * so water showed inside every boat. This hands the mask over again right before the water.
 */
@Mixin(LevelRenderer.class)
public class DecoBoatWaterMixin {
	@Shadow @Final private LevelTargetBundle targets;

	@ModifyArg(method = "executeClassicTransparency", index = 1, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;renderGroup(Lnet/minecraft/client/renderer/chunk/ChunkSectionLayerGroup;Lcom/mojang/renderpearl/api/commands/RenderPass;Lcom/mojang/renderpearl/api/textures/GpuSampler;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender$ImprovedFogTextures;ZZ)V"))
	private RenderPass flooflandTweaks$keepWaterMask(RenderPass pass) {
		if (this.targets.waterMask != null) {
			pass.setUniform("WaterMaskSampler", this.targets.waterMask.get().getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
		}
		return pass;
	}
}
