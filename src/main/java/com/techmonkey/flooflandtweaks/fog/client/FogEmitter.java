package com.techmonkey.flooflandtweaks.fog.client;

import com.techmonkey.flooflandtweaks.fog.FogBlockEntity;
import com.techmonkey.flooflandtweaks.fog.FogSettings;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The fog of one fog block, on this player's computer. Every two seconds it works out where the fog can flow from the
 * open space above the block: along the floor, up or down a few steps, around things and through doorways, but not
 * through walls. Over a longer drop it pours down and spreads out below. It then keeps an even number of fog sheets there.
 */
public final class FogEmitter {
    static SpriteSet sprites;
    private static final int SCAN_TICKS = 40, SETTLE_TICKS = 5, VIEW_DISTANCE = 64, MAX_SHEETS = 400, MAX_FALLING = 160;
    private static final int STEP_UP = 3, STEP_DOWN = 3, FLOOR_THICKNESS = 5, LONGEST_FALL = 32, ENDLESS_LENGTH = 14;
    private static final float FALL_DENSITY = 1.1F;
    private static final int NO_FLOOR = Integer.MIN_VALUE;

    /** Goes up when the settings change; older sheets then fade out. */
    int version;
    boolean gone;
    FogSettings settings;
    private FogSettings wanted;
    private int settle, untilScan;
    private boolean filled;
    private float due, fallsDue;
    private int reach;
    /** The first floor spot of each column; there can be more floors below it. */
    private Spot[] columns = new Spot[0];
    private final List<Spot> spots = new ArrayList<>(), cloud = new ArrayList<>();
    private final List<Fall> falls = new ArrayList<>();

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
        return spots.size();
    }

    /** How many edges the fog pours over (the dev test reads this). */
    public int falls() {
        return falls.size();
    }

    /** How many places the cloud around a block up in the air has (the dev test reads this). */
    public int cloud() {
        return cloud.size();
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
            int fallsBefore = falls.size();
            scan(level, pos);
            untilScan = SCAN_TICKS;
            // A door or wall was opened: fill the new space instead of waiting for the old sheets to be replaced.
            if (filled && sheets() > before * 1.2F) {
                for (float missing = sheets() - before; missing > 0; missing--) {
                    spawn(level, pos, level.getRandom(), true);
                }
            }
            if (filled && fallsBefore == 0) {
                fillFalls(level, pos, level.getRandom());
            }
        }
        if (spots.isEmpty() && cloud.isEmpty()) {
            return;
        }
        RandomSource random = level.getRandom();
        float sheets = sheets();
        if (!filled) {
            for (int i = 0; i < sheets; i++) {
                spawn(level, pos, random, true);
            }
            fillFalls(level, pos, random);
            filled = true;
            return;
        }
        for (due += sheets / FogParticle.AVERAGE_LIFE; due >= 1; due--) {
            spawn(level, pos, random, false);
        }
        if (!falls.isEmpty()) {
            for (fallsDue += falls.size() * fallDensity() * FogParticle.FALL_SPEED; fallsDue >= 1; fallsDue--) {
                pour(level, pos, falls.get(random.nextInt(falls.size())), random, false);
            }
        }
    }

    /** How many sheets to keep alive along the floors and around the block. */
    private float sheets() {
        int places = spots.size() + cloud.size();
        return places == 0 ? 0 : Math.min(MAX_SHEETS, Math.max(6, places * 0.55F * Math.max(1.0F, settings.height() / 3.0F)));
    }

    /** Falling sheets for each block of a drop; less when there are many drops. */
    private float fallDensity() {
        float blocks = 0;
        for (Fall fall : falls) {
            blocks += fall.length;
        }
        return blocks == 0 ? 0 : Math.min(FALL_DENSITY, MAX_FALLING / blocks);
    }

    /** Fills all drops at once. */
    private void fillFalls(ClientLevel level, BlockPos pos, RandomSource random) {
        float density = fallDensity(), count = 0;
        for (Fall fall : falls) {
            for (count += fall.length * density; count >= 1; count--) {
                pour(level, pos, fall, random, true);
            }
        }
    }

    private void pour(ClientLevel level, BlockPos pos, Fall fall, RandomSource random, boolean anyAge) {
        // From the edge, a little to the left or right.
        double side = (random.nextDouble() - 0.5) * 1.1;
        double x = pos.getX() + fall.dx + 0.5 - fall.outX * 0.5 + (fall.outX == 0 ? side : 0);
        double z = pos.getZ() + fall.dz + 0.5 - fall.outZ * 0.5 + (fall.outZ == 0 ? side : 0);
        float size = Math.min(1.5F + random.nextFloat(), 0.8F + fall.length * 0.2F);
        FogParticle sheet = new FogParticle(level, x, fall.top + 0.3 + random.nextDouble() * 0.5, z, sprites.get(random), this, size, settings.thickness() * 0.055F);
        sheet.fall(fall.length, fall.outX, fall.outZ, fall.endless);
        if (anyAge) {
            sheet.startAnywhere();
        }
        Minecraft.getInstance().particleEngine.add(sheet);
    }

    private void spawn(ClientLevel level, BlockPos pos, RandomSource random, boolean anyAge) {
        int pick = random.nextInt(spots.size() + cloud.size());
        boolean floating = pick >= spots.size();
        Spot spot = floating ? cloud.get(pick - spots.size()) : spots.get(pick);
        double away = Math.sqrt(spot.dx * spot.dx + spot.dz * spot.dz) / (reach + 0.5);
        float tall = Math.max(0.6F, Math.min(1.4F, settings.height() / 2.0F));
        // Sheets near a wall are smaller, so they don't show in the next room.
        float size = floating ? 1.4F + random.nextFloat() * 0.8F
                : Math.min((2.0F + random.nextFloat() * 1.5F) * tall, Math.min(clearance(spot) + 1.0F, Math.max(1.2F, reach * 0.6F)));
        double y = floating ? spot.y - 0.9 + random.nextDouble() * 1.6
                : spot.y + size / FogParticle.FLATNESS * 0.8 + random.nextDouble() * Math.max(0.3, settings.height() - 1.5);
        FogParticle sheet = new FogParticle(level, pos.getX() + spot.dx + random.nextDouble(), y, pos.getZ() + spot.dz + random.nextDouble(), sprites.get(random), this,
                size, settings.thickness() * 0.05F * (float) (1.0 - 0.6 * away * away * away));
        if (anyAge) {
            sheet.startAnywhere();
        }
        Minecraft.getInstance().particleEngine.add(sheet);
    }

    /** Blocks to the nearest place the fog can't reach, up to 4. The outer edge of the spread doesn't count. */
    private int clearance(Spot spot) {
        for (int ring = 1; ring <= 4; ring++) {
            for (int a = -ring; a <= ring; a++) {
                if (wall(spot, a, -ring) || wall(spot, a, ring) || wall(spot, -ring, a) || wall(spot, ring, a)) {
                    return ring - 1;
                }
            }
        }
        return 4;
    }

    private boolean wall(Spot from, int x, int z) {
        int dx = from.dx + x, dz = from.dz + z;
        if (!inside(dx, dz)) {
            return false;
        }
        for (Spot spot = columns[column(dx, dz)]; spot != null; spot = spot.next) {
            if (from.y >= spot.y - STEP_UP * 2 && from.y <= spot.top + STEP_UP * 2) {
                return false;
            }
        }
        return true;
    }

    private boolean inside(int dx, int dz) {
        return dx * dx + dz * dz <= (reach + 0.5) * (reach + 0.5);
    }

    private int column(int dx, int dz) {
        return (dz + reach) * (reach * 2 + 1) + dx + reach;
    }

    private void scan(ClientLevel level, BlockPos pos) {
        reach = settings.spread();
        columns = new Spot[(reach * 2 + 1) * (reach * 2 + 1)];
        spots.clear();
        cloud.clear();
        falls.clear();
        BlockPos.MutableBlockPos cell = new BlockPos.MutableBlockPos();
        ArrayDeque<Spot> queue = new ArrayDeque<>();
        int start = NO_FLOOR;
        for (int up = 1; up <= FLOOR_THICKNESS && start == NO_FLOOR; up++) {
            if (open(level, cell, pos.getX(), pos.getY() + up, pos.getZ())) {
                start = pos.getY() + up;
            }
        }
        if (start != NO_FLOOR) {
            reached(queue, 0, 0, start, start, 0);
        } else if (open(level, cell, pos.getX(), pos.getY() - 1, pos.getZ())) {
            // Nothing open above: a block in a ceiling lets its fog down into the room below.
            start = pos.getY() - 1;
            land(queue, 0, 0, start, drop(level, cell, pos.getX(), start, pos.getZ()), 0, 0, 0);
        } else {
            return;
        }
        int longest = (int) Math.ceil(reach * 1.45);
        while (!queue.isEmpty()) {
            Spot at = queue.poll();
            // Fog that had to go around corners runs out sooner.
            for (int turn = 0; turn < 4 && at.steps < longest; turn++) {
                int outX = turn == 0 ? 1 : turn == 1 ? -1 : 0, outZ = turn == 2 ? 1 : turn == 3 ? -1 : 0;
                int dx = at.dx + outX, dz = at.dz + outZ;
                if (!inside(dx, dz)) {
                    continue;
                }
                int x = pos.getX() + dx, z = pos.getZ() + dz;
                int from = over(level, cell, x - outX, z - outZ, x, z, at.y);
                if (from > at.y) {
                    reached(queue, dx, dz, from, from, at.steps + 1);
                } else if (from == at.y) {
                    land(queue, dx, dz, from, drop(level, cell, x, from, z), outX, outZ, at.steps + 1);
                }
            }
        }
        if (!falls.isEmpty()) {
            gather(level, cell, pos, start);
        }
    }

    /** Fog comes into this column at height from and sinks to floor; a long way down is a fall. */
    private void land(ArrayDeque<Spot> queue, int dx, int dz, int from, int floor, int outX, int outZ, int steps) {
        if (floor == NO_FLOOR) {
            falls.add(new Fall(dx, dz, from, ENDLESS_LENGTH, outX, outZ, true));
            return;
        }
        if (from - floor > STEP_DOWN) {
            falls.add(new Fall(dx, dz, from, from - floor, outX, outZ, false));
        }
        reached(queue, dx, dz, floor, from, steps);
    }

    private void reached(ArrayDeque<Spot> queue, int dx, int dz, int y, int top, int steps) {
        int column = column(dx, dz);
        for (Spot spot = columns[column]; spot != null; spot = spot.next) {
            if (spot.y == y) {
                spot.top = Math.max(spot.top, top);
                return;
            }
        }
        Spot spot = new Spot(dx, dz, y, top, steps, columns[column]);
        columns[column] = spot;
        spots.add(spot);
        queue.add(spot);
    }

    /** A block up in the air, or on a small pillar, keeps a cloud around itself. */
    private void gather(ClientLevel level, BlockPos.MutableBlockPos cell, BlockPos pos, int y) {
        double radius = Math.min(reach, 1.0 + reach / 6.0);
        int side = reach * 2 + 1;
        boolean[] seen = new boolean[side * side];
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        seen[column(0, 0)] = true;
        queue.add(new int[] { 0, 0 });
        while (!queue.isEmpty()) {
            int[] at = queue.poll();
            if (!open(level, cell, pos.getX() + at[0], y - 1, pos.getZ() + at[1]) && (at[0] != 0 || at[1] != 0)) {
                // There is a floor here, which has its own fog.
            } else {
                cloud.add(new Spot(at[0], at[1], y, y, 0, null));
            }
            for (int turn = 0; turn < 4; turn++) {
                int dx = at[0] + (turn == 0 ? 1 : turn == 1 ? -1 : 0), dz = at[1] + (turn == 2 ? 1 : turn == 3 ? -1 : 0);
                if (dx * dx + dz * dz <= radius * radius && !seen[column(dx, dz)] && open(level, cell, pos.getX() + dx, y, pos.getZ() + dz)) {
                    seen[column(dx, dz)] = true;
                    queue.add(new int[] { dx, dz });
                }
            }
        }
    }

    /** The height at which fog at (x, y, z) gets into the next column: y, up to 3 blocks more, or NO_FLOOR for a wall. */
    private static int over(ClientLevel level, BlockPos.MutableBlockPos cell, int x, int z, int nextX, int nextZ, int y) {
        for (int up = 0; up <= STEP_UP; up++) {
            if (up > 0 && !open(level, cell, x, y + up, z)) {
                return NO_FLOOR;
            }
            if (open(level, cell, nextX, y + up, nextZ)) {
                return y + up;
            }
        }
        return NO_FLOOR;
    }

    /** The floor under the open space at (x, y, z), or NO_FLOOR if it is too far down. */
    private static int drop(ClientLevel level, BlockPos.MutableBlockPos cell, int x, int y, int z) {
        for (int down = 0; down <= LONGEST_FALL; down++) {
            if (!open(level, cell, x, y - down - 1, z)) {
                return y - down;
            }
        }
        return NO_FLOOR;
    }

    /** A floor spot the fog reaches. Top is the height it came in from, if it fell. */
    private static final class Spot {
        final int dx, dz, y, steps;
        final Spot next;
        int top;

        Spot(int dx, int dz, int y, int top, int steps, Spot next) {
            this.dx = dx;
            this.dz = dz;
            this.y = y;
            this.top = top;
            this.steps = steps;
            this.next = next;
        }
    }

    /** An edge that fog pours over. */
    private record Fall(int dx, int dz, int top, int length, int outX, int outZ, boolean endless) {
    }

    static boolean open(ClientLevel level, BlockPos.MutableBlockPos cell, int x, int y, int z) {
        BlockState state = level.getBlockState(cell.set(x, y, z));
        return state.isAir() || (state.getFluidState().isEmpty() && !state.isCollisionShapeFullBlock(level, cell));
    }
}
