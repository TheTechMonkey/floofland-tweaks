package com.techmonkey.flooflandtweaks.mixin.decocraft;

import com.razz.decocraft.common.containers.DecomposerScreenHandler;
import com.techmonkey.flooflandtweaks.decobench.DecoBenchInventory;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Gives Decocraft's decomposers the rest of the player's inventory, and shift-click. */
@Mixin(DecomposerScreenHandler.class)
public abstract class DecomposerMenuMixin extends AbstractContainerMenu {
	@Unique private static final String flooflandTweaks$INIT = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;Ljava/lang/String;)V";
	@Unique private int flooflandTweaks$main;

	protected DecomposerMenuMixin(MenuType<?> type, int id) {
		super(type, id);
	}

	/** The hotbar moves down to make room for the three rows above it. */
	@ModifyConstant(method = flooflandTweaks$INIT, constant = @Constant(intValue = 116))
	private int flooflandTweaks$lowerHotbar(int y) {
		return y + DecoBenchInventory.EXTRA_HEIGHT;
	}

	/** Added last, so every slot number Decocraft relies on stays the same. */
	@Inject(method = flooflandTweaks$INIT, at = @At("TAIL"))
	private void flooflandTweaks$addInventory(int id, Inventory inventory, ContainerLevelAccess access, String bench, CallbackInfo ci) {
		this.flooflandTweaks$main = this.slots.size();
		this.addInventoryExtendedSlots(inventory, -26, 116);
	}

	@Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
	private void flooflandTweaks$shiftClick(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
		cir.setReturnValue(DecoBenchInventory.quickMove(this, player, index, this.flooflandTweaks$main, new int[] {11, 9}, this::moveItemStackTo));
	}
}
