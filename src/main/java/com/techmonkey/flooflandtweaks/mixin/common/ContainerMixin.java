package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.smartstacks.SmartStacks;
import net.minecraft.world.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * Raises the default container slot limit (vanilla 99) so chests, barrels, hoppers and the player
 * inventory can hold big stacks. Containers that set their own smaller limit, like the jukebox or
 * lectern, override this method and are not affected.
 */
@Mixin(Container.class)
public interface ContainerMixin {
    /**
     * @author TechMonkey
     * @reason Interface default methods cannot be injected into; the vanilla body is a constant.
     */
    @Overwrite
    default int getMaxStackSize() {
        return SmartStacks.BIG_STACK_SIZE;
    }
}
