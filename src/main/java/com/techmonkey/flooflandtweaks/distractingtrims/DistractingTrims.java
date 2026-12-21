package com.techmonkey.flooflandtweaks.distractingtrims;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterials;

/** Gold armor trims count as wearing gold, so piglins stay neutral. */
public final class DistractingTrims {
    private DistractingTrims() {
    }

    public static boolean isWearingGoldTrim(LivingEntity entity) {
        for (EquipmentSlot slot : EquipmentSlotGroup.ARMOR) {
            ItemStack stack = entity.getItemBySlot(slot);
            ArmorTrim trim = stack.get(DataComponents.TRIM);
            if (trim != null && trim.material().is(TrimMaterials.GOLD)) {
                return true;
            }
        }
        return false;
    }
}
