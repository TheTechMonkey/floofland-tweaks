package com.techmonkey.flooflandtweaks.mixin.decocraft;

import com.razz.decocraft.client.screens.DecobenchScreen;
import com.techmonkey.flooflandtweaks.decobench.DecoBenchInventory;
import com.techmonkey.flooflandtweaks.decobench.DecoBenchPanel;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Makes room for the whole inventory on Decocraft's crafting bench screens. */
@Mixin(DecobenchScreen.class)
public abstract class DecobenchScreenMixin extends AbstractContainerScreen<AbstractContainerMenu> {
	@Unique private static final String flooflandTweaks$BLIT = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V";
	@Unique private static final int flooflandTweaks$BENCH_HEIGHT = 140;

	protected DecobenchScreenMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
	}

	/** The screen's height now counts the player panel too, which also keeps the whole thing centered. */
	@ModifyConstant(method = "<init>", constant = @Constant(intValue = flooflandTweaks$BENCH_HEIGHT))
	private static int flooflandTweaks$tallerScreen(int height) {
		return height + DecoBenchInventory.PANEL_HEIGHT;
	}

	@ModifyArg(method = "extractBackground", index = 7, at = @At(value = "INVOKE", ordinal = 0, target = flooflandTweaks$BLIT))
	private int flooflandTweaks$benchPicture(int height) {
		return flooflandTweaks$BENCH_HEIGHT;
	}

	@Redirect(method = "extractBackground", at = @At(value = "INVOKE", ordinal = 1, target = flooflandTweaks$BLIT))
	private void flooflandTweaks$inventoryPanel(GuiGraphicsExtractor graphics, GuiPipeline pipeline, Identifier picture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
		DecoBenchPanel.draw(graphics, pipeline, picture, x, y, u, v, textureWidth, textureHeight);
	}

	@Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
	private void flooflandTweaks$clickedOutside(double mouseX, double mouseY, CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(DecoBenchPanel.isOutside(mouseX, mouseY, this.leftPos, this.topPos, this.imageWidth, flooflandTweaks$BENCH_HEIGHT));
	}

	/** Decocraft turns every click on its first slots into a plain one, and takes any slot after them for its item list (11 to 38). */
	@Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
	private void flooflandTweaks$allowShiftClick(SlotWidget widget, int slot, int button, ContainerInput input, CallbackInfo ci) {
		if (slot >= 39 || slot >= 0 && slot < 11 && input == ContainerInput.QUICK_MOVE) {
			super.slotClicked(widget, slot, button, input);
			ci.cancel();
		}
	}
}
