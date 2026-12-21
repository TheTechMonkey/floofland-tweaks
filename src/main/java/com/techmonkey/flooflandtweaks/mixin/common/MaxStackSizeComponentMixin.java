package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.smartstacks.SmartStacks;
import net.minecraft.core.component.DataComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** The max_stack_size item component accepts the raised value when it is saved or synced. */
@Mixin(DataComponents.class)
public class MaxStackSizeComponentMixin {
    @ModifyConstant(method = "lambda$static$1", constant = @Constant(intValue = 99))
    private static int smartStacks$raiseComponentLimit(int vanillaLimit) {
        return SmartStacks.BIG_STACK_SIZE;
    }
}
