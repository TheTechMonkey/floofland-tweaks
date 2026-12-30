package com.techmonkey.flooflandtweaks.mixin.decocraft;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.techmonkey.flooflandtweaks.decorepair.DecoRepairQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Deco Freeze Fix: every block Decocraft changes while a chunk loads goes through {@link DecoRepairQueue}. */
@Mixin(targets = {"com.razz.decocraft.common.blocks.DecoFootprintRepair", "com.razz.decocraft.common.blocks.RoofRain"}, remap = false)
public abstract class DecoChunkRepairMixin {
	@WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/LevelChunk;setBlockState(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Lnet/minecraft/world/level/block/state/BlockState;"))
	private static BlockState floofland_tweaks$waitForNeighbor(LevelChunk chunk, BlockPos pos, BlockState state, int flags, Operation<BlockState> original) {
		return DecoRepairQueue.placeOrWait(chunk, pos, state, flags) ? null : original.call(chunk, pos, state, flags);
	}
}
