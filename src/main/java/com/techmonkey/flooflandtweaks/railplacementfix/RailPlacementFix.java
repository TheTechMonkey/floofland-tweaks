package com.techmonkey.flooflandtweaks.railplacementfix;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;

public final class RailPlacementFix implements ModInitializer {
    /** True while the server is placing a rail for a sneaking player. Server thread only. */
    public static final ThreadLocal<Boolean> QUIET_PLACEMENT = ThreadLocal.withInitial(() -> false);

    @Override
    public void onInitialize() {
    }

    /**
     * Picks a shape from where the player aimed on the block's top face, split into a 3 by 3 grid:
     * a corner gives a curve joining those two sides, an edge gives a slope rising toward that
     * side, and the middle gives a straight rail along the way the player faces.
     */
    public static RailShape chooseShape(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection();
        RailShape straight = (facing == Direction.EAST || facing == Direction.WEST) ? RailShape.EAST_WEST : RailShape.NORTH_SOUTH;
        if (context.getClickedFace() != Direction.UP) {
            return straight;
        }
        Vec3 hit = context.getClickLocation();
        double x = hit.x - context.getClickedPos().getX();
        double z = hit.z - context.getClickedPos().getZ();
        int column = x < 1.0 / 3.0 ? -1 : (x > 2.0 / 3.0 ? 1 : 0);
        int row = z < 1.0 / 3.0 ? -1 : (z > 2.0 / 3.0 ? 1 : 0);
        if (column != 0 && row != 0) {
            if (row < 0) {
                return column < 0 ? RailShape.NORTH_WEST : RailShape.NORTH_EAST;
            }
            return column < 0 ? RailShape.SOUTH_WEST : RailShape.SOUTH_EAST;
        }
        if (column > 0) {
            return RailShape.ASCENDING_EAST;
        }
        if (column < 0) {
            return RailShape.ASCENDING_WEST;
        }
        if (row > 0) {
            return RailShape.ASCENDING_SOUTH;
        }
        if (row < 0) {
            return RailShape.ASCENDING_NORTH;
        }
        return straight;
    }

    public static RailShape straightFor(RailShape shape, Direction facing) {
        if (shape.isSlope()) {
            return shape;
        }
        return (facing == Direction.EAST || facing == Direction.WEST) ? RailShape.EAST_WEST : RailShape.NORTH_SOUTH;
    }
}
