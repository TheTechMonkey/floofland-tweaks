package com.techmonkey.flooflandtweaks.mixin.common;

import net.minecraft.server.commands.GiveCommand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * /give allows at most 100 stacks of an item (stack size times 100). With big stacks that
 * multiplication overflows to -100, so /give refused every stackable item. When it overflows,
 * there is no limit instead.
 */
@Mixin(GiveCommand.class)
public class GiveCommandMixin {
    @ModifyVariable(method = "giveItem", at = @At("STORE"), index = 7)
    private static int smartStacks$fixGiveLimit(int maxAllowed) {
        return maxAllowed <= 0 ? Integer.MAX_VALUE : maxAllowed;
    }
}
