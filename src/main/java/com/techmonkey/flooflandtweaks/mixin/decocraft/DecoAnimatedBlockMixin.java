package com.techmonkey.flooflandtweaks.mixin.decocraft;

import java.util.HashSet;
import java.util.Set;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.razz.decocraft.common.blocks.DecoAnimatedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * Decocraft decorations that "rest on the block below" (sinks) ask the block under them for its
 * collision shape. When that block is a Decocraft filler whose master leads back to the same
 * decoration, the two keep asking each other until the game crashes with a StackOverflowError.
 *
 * This remembers which positions are already being worked out on the current thread. If the same
 * position comes up again inside its own calculation, it answers "no offset" instead of looping.
 */
@Mixin(value = DecoAnimatedBlock.class, remap = false)
public abstract class DecoAnimatedBlockMixin {
	@Unique
	private static final ThreadLocal<Set<BlockPos>> DECO_LOOP_FIX_ACTIVE = ThreadLocal.withInitial(HashSet::new);

	@WrapMethod(method = "restOffset")
	private double decoLoopFix$guardRestOffset(BlockGetter level, BlockPos pos, Operation<Double> original) {
		if (pos == null) return original.call(level, pos);
		Set<BlockPos> active = DECO_LOOP_FIX_ACTIVE.get();
		BlockPos key = pos.immutable();
		if (!active.add(key)) return 0.0D;
		try {
			return original.call(level, pos);
		} finally {
			active.remove(key);
		}
	}
}
