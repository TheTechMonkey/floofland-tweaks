package com.techmonkey.flooflandtweaks.fog.client;

import com.techmonkey.flooflandtweaks.fog.FogBlockEntity;
import com.techmonkey.flooflandtweaks.fog.FogSettings;
import java.util.ArrayDeque;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The fog of one fog block, on this player's computer. Every two seconds it works out where the fog can flow from the
 * open space above the block: along the floor, up or down a few steps, around things and through doorways, but not
 * through walls. It then keeps an even number of fog sheets alive there.
 */
public final class FogEmitter {
    static SpriteSet sprites;
    private static final int SCAN_TICKS = 40, SETTLE_TICKS = 5, VIEW_DISTANCE = 64, MAX_SHEETS = 400;
    private static final int STEP_UP = 3, STEP_DOWN = 3, FLOOR_THICKNESS = 5;
    private static final int NO_FLOOR = Integer.MIN_VALUE;

    /** Goes up when the settings change; older sheets then fade out. */
    int version;
    boolean gone;
    FogSettings settings;
    private FogSettings wanted;
    private int settle, untilScan;
    private boolean filled;
    private float due;
    private int reach, columnCount;
    private int[] floors = new int[0];
    private int[] columns = new int[0];

    static void tick(FogBlockEntity block) {
        if (!(block.getLevel() instanceof ClientLevel level) || sprites == null) {
            return;
        }
        FogEmitter emitter = block.clientFog instanceof FogEmitter existing && !existing.gone ? existing : new FogEmitter();
        block.clientFog = emitter;
        emitter.tick(level, block);
    }

    static void removed(FogBlockEntity block) {
        if (block.clientFog instanceof FogEmitter emitter) {
            emitter.gone = true;
        }
    }

    /** How many floor spots the fog covers (the dev test reads this). */
    public int spots() {
        return columnCount;
    }

    private void tick(ClientLevel level, FogBlockEntity block) {
        BlockPos pos = block.getBlockPos();
        // Wait until a slider stops moving before the fog changes.
        if (!block.settings().equals(wanted)) {
            wanted = block.settings();
            settle = settings == null ? 0 : SETTLE_TICKS;
            if (settings != null) {
                // Color and glow show at once, on the fog that is already there.
                settings = new FogSettings(wanted.color(), settings.thickness(), settings.height(), settings.spread(), wanted.glow());
            }
        }
        if (!wanted.equals(settings) && settle-- <= 0) {
            settings = wanted;
            version++;
            filled = false;
            untilScan = 0;
        }
        if (settings == null) {
            return;
        }
        double range = settings.spread() + VIEW_DISTANCE;
        if (Minecraft.getInstance().gameRenderer.mainCamera().position().distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > range * range) {
            filled = false;
            return;
        }
        if (untilScan-- <= 0) {
            float before = sheets();
            scan(level, pos);
            untilScan = SCAN_TICKS;
            // A door or wall was opened: fill the new space instead of waiting for the old sheets to be replaced.
            if (filled && sheets() > before * 1.2F) {
                for (float missing = sheets() - before; missing > 0; missing--) {
                    spawn(level, pos, level.getRandom(), true);
                }
            }
        }
        if (columnCount == 0) {
            return;
        }
        RandomSource random = level.getRandom();
        float sheets = sheets();
        if (!filled) {
            for (int i = 0; i < sheets; i++) {
                spawn(level, pos, random, true);
            }
            filled = true;
            return;
        }
        for (due += sheets / FogParticle.AVERAGE_LIFE; due >= 1; due--) {
            spawn(level, pos, random, false);
        }
    }

    /** How many sheets to keep alive. */
    private float sheets() {
        return columnCount == 0 ? 0 : Math.min(MAX_SHEETS, Math.max(6, columnCount * 0.55F * Math.max(1.0F, settings.height() / 3.0F)));
    }

    private void spawn(ClientLevel level, BlockPos pos, RandomSource random, boolean anyAge) {
        int column = columns[random.nextInt(columnCount)];
        int side = reach * 2 + 1;
        int dx = column % side - reach, dz = column / side - reach;
        double away = Math.sqrt(dx * dx + dz * dz) / (reach + 0.5);
        float tall = Math.max(0.6F, Math.min(1.4F, settings.height() / 2.0F));
        // Sheets near a wall are smaller, so they don't show in the next room.
        float size = Math.min((2.0F + random.nextFloat() * 1.5F) * tall, Math.min(clearance(dx, dz) + 1.0F, Math.max(1.2F, reach * 0.6F)));
        double y = floors[column] + size / FogParticle.FLATNESS * 0.8 + random.nextDouble() * Math.max(0.3, settings.height() - 1.5);
        FogParticle sheet = new FogParticle(level, pos.getX() + dx + random.nextDouble(), y, pos.getZ() + dz + random.nextDouble(), sprites.get(random), this,
                size, settings.thickness() * 0.05F * (float) (1.0 - 0.6 * away * away * away));
        if (anyAge) {
            sheet.startAnywhere();
        }
        Minecraft.getInstance().particleEngine.add(sheet);
    }

    /** Blocks to the nearest spot the fog can't reach, up to 4. The outer edge of the spread doesn't count. */
    private int clearance(int dx, int dz) {
        for (int ring = 1; ring <= 4; ring++) {
            for (int a = -ring; a <= ring; a++) {
                if (wall(dx + a, dz - ring) || wall(dx + a, dz + ring) || wall(dx - ring, dz + a) || wall(dx + ring, dz + a)) {
                    return ring - 1;
                }
            }
        }
        return 4;
    }

    private boolean wall(int dx, int dz) {
        return inside(dx, dz) && floors[(dz + reach) * (reach * 2 + 1) + dx + reach] == NO_FLOOR;
    }

    private boolean inside(int dx, int dz) {
        return dx * dx + dz * dz <= (reach + 0.5) * (reach + 0.5);
    }

    private void scan(ClientLevel level, BlockPos pos) {
        reach = settings.spread();
        int side = reach * 2 + 1;
        floors = new int[side * side];
        columns = new int[side * side];
        columnCount = 0;
        Arrays.fill(floors, NO_FLOOR);
        BlockPos.MutableBlockPos cell = new BlockPos.MutableBlockPos();
        int start = NO_FLOOR;
        for (int up = 1; up <= FLOOR_THICKNESS && start == NO_FLOOR; up++) {
            if (open(level, cell, pos.getX(), pos.getY() + up, pos.getZ())) {
                start = pos.getY() + up;
            }
        }
        if (start == NO_FLOOR) {
            return;
        }
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        floors[reach * side + reach] = start;
        queue.add(new int[] { 0, 0, 0 });
        int longest = (int) Math.ceil(reach * 1.45);
        while (!queue.isEmpty()) {
            int[] at = queue.poll();
            int index = (at[1] + reach) * side + at[0] + reach;
            columns[columnCount++] = index;
            // Fog that had to go around corners runs out sooner.
            for (int turn = 0; turn < 4 && at[2] < longest; turn++) {
                int dx = at[0] + (turn == 0 ? 1 : turn == 1 ? -1 : 0), dz = at[1] + (turn == 2 ? 1 : turn == 3 ? -1 : 0);
                if (!inside(dx, dz) || floors[(dz + reach) * side + dx + reach] != NO_FLOOR) {
                    continue;
                }
                int floor = step(level, cell, pos.getX() + at[0], pos.getZ() + at[1], pos.getX() + dx, pos.getZ() + dz, floors[index]);
                if (floor != NO_FLOOR) {
                    floors[(dz + reach) * side + dx + reach] = floor;
                    queue.add(new int[] { dx, dz, at[2] + 1 });
                }
            }
        }
    }

    /** The floor the fog finds when it moves one block over from (x, y, z), or NO_FLOOR for a wall or a long drop. */
    private static int step(ClientLevel level, BlockPos.MutableBlockPos cell, int x, int z, int nextX, int nextZ, int y) {
        for (int up = 0; up <= STEP_UP; up++) {
            if (up > 0 && !open(level, cell, x, y + up, z)) {
                return NO_FLOOR;
            }
            if (open(level, cell, nextX, y + up, nextZ)) {
                if (up > 0) {
                    return y + up;
                }
                for (int down = 0; down <= STEP_DOWN; down++) {
                    if (!open(level, cell, nextX, y - down - 1, nextZ)) {
                        return y - down;
                    }
                }
                return NO_FLOOR;
            }
        }
        return NO_FLOOR;
    }

    private static boolean open(ClientLevel level, BlockPos.MutableBlockPos cell, int x, int y, int z) {
        BlockState state = level.getBlockState(cell.set(x, y, z));
        return state.isAir() || (state.getFluidState().isEmpty() && !state.isCollisionShapeFullBlock(level, cell));
    }
}
