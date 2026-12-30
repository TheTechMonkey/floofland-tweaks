package com.techmonkey.flooflandtweaks.mixin.decocraft;

import com.razz.decocraft.common.blocks.DecoFillerBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Decocraft's own switch that keeps furniture whole while its filler pieces are swapped. */
@Mixin(value = DecoFillerBlock.class, remap = false)
public interface DecoFillerBlockAccessor {
	@Invoker("beginCleanup")
	static void floofland_tweaks$beginCleanup() { throw new AssertionError(); }

	@Invoker("endCleanup")
	static void floofland_tweaks$endCleanup() { throw new AssertionError(); }
}
