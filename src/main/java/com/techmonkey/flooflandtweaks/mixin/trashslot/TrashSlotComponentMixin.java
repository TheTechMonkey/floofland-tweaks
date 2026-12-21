package com.techmonkey.flooflandtweaks.mixin.trashslot;

import com.techmonkey.flooflandtweaks.mixin.client.AbstractContainerScreenAccessor;
import net.blay09.mods.trashslot.api.layout.TrashContainerLayout;
import net.blay09.mods.trashslot.api.layout.TrashSlotContainerContext;
import net.blay09.mods.trashslot.client.ContainerSettings;
import net.blay09.mods.trashslot.client.gui.TrashSlotComponent;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * TrashSlot saves the trash slot as a fixed offset per screen type. Screens that share a type but change
 * size (every Packed Up backpack tier is "packedup:container") then put it in the wrong place.
 * When the slot is snapped to a corner or edge, work its position out from the snap on the screen as it is now.
 * When it has no snap and still sits where TrashSlot puts an unplaced slot (152, 165), keep it on the
 * bottom right corner of the screen as it is now, which is where that spot is on a standard 176x166 screen.
 */
@Mixin(value = TrashSlotComponent.class, remap = false)
public class TrashSlotComponentMixin {
	@Shadow @Final private AbstractContainerScreen<?> screen;
	@Shadow @Final private TrashContainerLayout layout;
	@Shadow @Final private ContainerSettings settings;
	@Shadow @Final private TrashSlotContainerContext context;

	@Inject(method = "getAbsoluteSlotX", at = @At("HEAD"), cancellable = true)
	private void flooflandGui$snappedX(CallbackInfoReturnable<Integer> cir) {
		if (settings.getSnap() == null) {
			if (settings.getSlotX() == 152 && settings.getSlotY() == 165) {
				var acc = (AbstractContainerScreenAccessor) screen;
				cir.setReturnValue(acc.flooflandGui$getLeftPos() + acc.flooflandGui$getImageWidth() + (-24));
			}
			return;
		}
		int current = settings.getSlotX() + ((AbstractContainerScreenAccessor) screen).flooflandGui$getLeftPos();
		layout.getSnap(context, settings.getSnap()).flatMap(snap -> snap.x(context, current)).ifPresent(cir::setReturnValue);
	}

	@Inject(method = "getAbsoluteSlotY", at = @At("HEAD"), cancellable = true)
	private void flooflandGui$snappedY(CallbackInfoReturnable<Integer> cir) {
		if (settings.getSnap() == null) {
			if (settings.getSlotX() == 152 && settings.getSlotY() == 165) {
				var acc = (AbstractContainerScreenAccessor) screen;
				cir.setReturnValue(acc.flooflandGui$getTopPos() + acc.flooflandGui$getImageHeight() + (-1));
			}
			return;
		}
		int current = settings.getSlotY() + ((AbstractContainerScreenAccessor) screen).flooflandGui$getTopPos();
		layout.getSnap(context, settings.getSnap()).flatMap(snap -> snap.y(context, current)).ifPresent(cir::setReturnValue);
	}
}
