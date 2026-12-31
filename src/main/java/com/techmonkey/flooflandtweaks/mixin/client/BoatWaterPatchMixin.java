package com.techmonkey.flooflandtweaks.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.renderer.entity.BoatRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Boats carry an invisible shape that keeps water out of them. Fresh Animations replaces that shape and moves it with
 * values only its animated boats set. Boats from other mods never set them, so the shape floats beside the player's
 * head and hides the water behind it. Those boats get the game's own shape.
 */
@Mixin(BoatRenderer.class)
public class BoatWaterPatchMixin {
	@ModifyExpressionValue(method = "<init>", at = @At(value = "INVOKE", ordinal = 0,
			target = "Lnet/minecraft/client/renderer/entity/EntityRendererProvider$Context;bakeLayer(Lnet/minecraft/client/model/geom/ModelLayerLocation;)Lnet/minecraft/client/model/geom/ModelPart;"))
	private ModelPart flooflandTweaks$plainWaterPatch(ModelPart patch, @Local(argsOnly = true) ModelLayerLocation boat) {
		return "minecraft".equals(boat.model().getNamespace()) ? patch : BoatModel.createWaterPatch().bakeRoot();
	}
}
