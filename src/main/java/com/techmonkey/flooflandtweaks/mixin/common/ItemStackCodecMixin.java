package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.smartstacks.SmartStacks;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Saved item stacks accept counts above 99, so big stacks survive saving and loading. */
@Mixin(ItemStack.class)
public class ItemStackCodecMixin {
    @ModifyConstant(method = "lambda$static$1", constant = @Constant(intValue = 99))
    private static int smartStacks$raiseSavedCountLimit(int vanillaLimit) {
        return SmartStacks.BIG_STACK_SIZE;
    }
}
