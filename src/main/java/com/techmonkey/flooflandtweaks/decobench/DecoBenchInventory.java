package com.techmonkey.flooflandtweaks.decobench;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Decocraft's benches and decomposers only show the hotbar and turn shift-click off. This is the part both menus share:
 * how much taller the screen gets, and where a shift-clicked item goes.
 */
public final class DecoBenchInventory {
	/** Three rows of slots and the same small gap above the hotbar that every vanilla screen has. */
	public static final int EXTRA_HEIGHT = 3 * 18 + 4;
	/** The player panel as Decocraft draws it (hotbar only), and with the whole inventory. */
	public static final int OLD_PANEL_HEIGHT = 29;
	public static final int PANEL_HEIGHT = OLD_PANEL_HEIGHT + EXTRA_HEIGHT;
	public static final int PANEL_WIDTH = 171;
	public static final int HOTBAR_SLOTS = 9;
	public static final int MAIN_SLOTS = 27;

	private DecoBenchInventory() {
	}

	/** The menu's own moveItemStackTo, which only the menu itself may call. */
	public interface Mover {
		boolean move(ItemStack stack, int from, int to, boolean backwards);
	}

	/**
	 * @param main    index of the first main inventory slot (the hotbar is always 0 to 8)
	 * @param machine the bench's own slots that take items, in the order to try them
	 */
	public static ItemStack quickMove(AbstractContainerMenu menu, Player player, int index, int main, int[] machine, Mover mover) {
		if (index < 0 || index >= menu.slots.size()) {
			return ItemStack.EMPTY;
		}
		Slot slot = menu.getSlot(index);
		// The bench's item list is made of slots too, and those must never hand anything out.
		if (!slot.hasItem() || !slot.mayPickup(player)) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack before = stack.copy();
		boolean playerSlot = slot.container == player.getInventory();
		boolean moved = false;
		if (!playerSlot) {
			moved = mover.move(stack, main, main + MAIN_SLOTS, false);
			if (!stack.isEmpty()) {
				moved |= mover.move(stack, 0, HOTBAR_SLOTS, false);
			}
		} else {
			boolean material = false;
			for (int target : machine) {
				if (!stack.isEmpty() && menu.getSlot(target).mayPlace(stack)) {
					material = true;
					moved |= mover.move(stack, target, target + 1, false);
				}
			}
			// Materials that don't fit stay where they are, like fuel in a full furnace.
			if (!material) {
				moved = index < HOTBAR_SLOTS ? mover.move(stack, main, main + MAIN_SLOTS, false) : mover.move(stack, 0, HOTBAR_SLOTS, false);
			}
		}
		if (!moved) {
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		if (!playerSlot) {
			slot.onTake(player, before);
		}
		return before;
	}
}
