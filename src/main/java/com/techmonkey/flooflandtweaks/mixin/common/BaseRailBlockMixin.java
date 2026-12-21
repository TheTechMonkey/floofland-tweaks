package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.railplacementfix.RailPlacementFix;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RailShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BaseRailBlock.class)
public abstract class BaseRailBlockMixin {
    @Shadow
    public abstract Property<RailShape> getShapeProperty();

    /** Sneaking: use the shape picked from where the player aimed. */
    @Inject(method = "getStateForPlacement", at = @At("RETURN"), cancellable = true)
    private void railPlacementFix$chooseShape(BlockPlaceContext context, CallbackInfoReturnable<BlockState> cir) {
        BlockState state = cir.getReturnValue();
        if (state == null || !context.isSecondaryUseActive()) {
            return;
        }
        Property<RailShape> shapeProperty = getShapeProperty();
        RailShape shape = RailPlacementFix.chooseShape(context);
        if (!shapeProperty.getPossibleValues().contains(shape)) {
            // Powered, detector and activator rails cannot curve.
            shape = RailPlacementFix.straightFor(shape, context.getHorizontalDirection());
        }
        if (shapeProperty.getPossibleValues().contains(shape)) {
            BlockState shaped = state.setValue(shapeProperty, shape);
            if (shaped.canSurvive(context.getLevel(), context.getClickedPos())) {
                cir.setReturnValue(shaped);
            }
        }
    }

    /** During a sneaking placement, rails do not reshape themselves or their neighbors. */
    @Inject(method = "updateDir", at = @At("HEAD"), cancellable = true)
    private void railPlacementFix$keepShape(Level level, BlockPos pos, BlockState state, boolean placing, CallbackInfoReturnable<BlockState> cir) {
        if (RailPlacementFix.QUIET_PLACEMENT.get()) {
            cir.setReturnValue(state);
        }
    }
}
