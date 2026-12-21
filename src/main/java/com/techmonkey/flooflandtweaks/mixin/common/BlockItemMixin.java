package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.railplacementfix.RailPlacementFix;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.BaseRailBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Marks a rail placement by a sneaking player so the rail and its neighbors keep their shapes. */
@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
    @Inject(method = "place", at = @At("HEAD"))
    private void railPlacementFix$startQuietPlacement(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        BlockItem self = (BlockItem) (Object) this;
        if (self.getBlock() instanceof BaseRailBlock && !context.getLevel().isClientSide() && context.isSecondaryUseActive()) {
            RailPlacementFix.QUIET_PLACEMENT.set(true);
        }
    }

    @Inject(method = "place", at = @At("RETURN"))
    private void railPlacementFix$endQuietPlacement(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        RailPlacementFix.QUIET_PLACEMENT.set(false);
    }
}
