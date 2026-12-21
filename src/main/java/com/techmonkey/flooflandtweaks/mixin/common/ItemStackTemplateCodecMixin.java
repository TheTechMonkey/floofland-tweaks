package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.smartstacks.SmartStacks;
import net.minecraft.world.item.ItemStackTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Same as the item stack codec, for stacks stored inside other items (shulker boxes, bundles). */
@Mixin(ItemStackTemplate.class)
public class ItemStackTemplateCodecMixin {
    @ModifyConstant(method = "lambda$static$0", constant = @Constant(intValue = 99))
    private static int smartStacks$raiseSavedCountLimit(int vanillaLimit) {
        return SmartStacks.BIG_STACK_SIZE;
    }
}
