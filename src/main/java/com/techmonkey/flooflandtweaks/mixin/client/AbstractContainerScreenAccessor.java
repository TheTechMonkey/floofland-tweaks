package com.techmonkey.flooflandtweaks.mixin.client;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
	@Accessor("leftPos") int flooflandGui$getLeftPos();
	@Accessor("topPos") int flooflandGui$getTopPos();
	@Accessor("imageWidth") int flooflandGui$getImageWidth();
	@Accessor("imageHeight") int flooflandGui$getImageHeight();
}
