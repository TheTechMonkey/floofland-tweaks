package com.techmonkey.flooflandtweaks.keepapart;

import com.techmonkey.flooflandtweaks.mixin.common.JigsawStructureAccessor;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * Keeps buildings from different mods off each other. Every structure mod picks its spots without looking at the others,
 * so here the big ones come first, in the order of {@link #BIG_FIRST}: before anything on the surface is accepted, the
 * outlines of the bigger places around it are worked out (the game can do that for any chunk, from the seed alone, so
 * the result doesn't depend on which land was loaded first), and a building that would touch one is left out.
 */
public final class KeepApart {
    /** Structure sets that others give way to. Earlier ones win over later ones. */
    private static final List<Identifier> BIG_FIRST = List.of(
            Identifier.parse("epic:villages"),
            Identifier.parse("minecraft:villages"),
            Identifier.parse("minecraft:woodland_mansions"),
            Identifier.parse("nova_structures:stray_big_structures"),
            Identifier.parse("nova_structures:villages"),
            Identifier.parse("nova_structures:illager_manor"),
            Identifier.parse("nova_structures:ruin_town"));
    /** How far away, in chunks, the start of a bigger place can be and still reach here. */
    private static final int REACH = 16;
    private static final int MAX_REMEMBERED = 8192;

    private static volatile boolean enabled = true;
    private static volatile int gap = 24;
    private static volatile Memory memory;

    private record Spot(int rank, long chunk) {}

    /** Outlines already worked out for one world. */
    private record Memory(ChunkGeneratorStructureState state, Map<Spot, Optional<BoundingBox>> outlines) {}

    /** What the game needs to work out a structure for a chunk. */
    public record Site(ChunkGenerator generator, HolderGetter.Provider registries, ChunkGeneratorStructureState state,
                       LevelHeightAccessor heights, StructureTemplateManager templates, ResourceKey<Level> dimension, Climate.Sampler climate) {
        StructureStart start(StructureSet set, ChunkPos pos) {
            return set.tryGenerateStartInChunk(generator, registries, state, pos, heights, templates, dimension, climate);
        }
    }

    private KeepApart() {
    }

    public static void apply(boolean on, int blocks) {
        if (gap != blocks) {
            memory = null;
        }
        enabled = on;
        gap = blocks;
    }

    /** True when this building would touch a bigger place and should be left out. */
    public static boolean inTheWay(Site site, Holder<StructureSet> set, ChunkPos pos, StructureStart start) {
        if (!enabled || site.dimension() != Level.OVERWORLD || !(set.value().placement() instanceof RandomSpreadStructurePlacement) || !onSurface(start)) {
            return false;
        }
        return touchesBigger(site, rank(set), pos, start.getBoundingBox());
    }

    private static int rank(Holder<StructureSet> set) {
        int rank = set.unwrapKey().map(key -> BIG_FIRST.indexOf(key.identifier())).orElse(-1);
        return rank < 0 ? BIG_FIRST.size() : rank;
    }

    /** Mineshafts, trial chambers and other things underground may stay below a city. */
    private static boolean onSurface(StructureStart start) {
        return start.getStructure().step() == GenerationStep.Decoration.SURFACE_STRUCTURES
                || start.getStructure() instanceof JigsawStructure jigsaw && ((JigsawStructureAccessor) (Object) jigsaw).flooflandTweaks$heightmap().isPresent()
                || start.getBoundingBox().maxY() > 100 && start.getStructure() instanceof JigsawStructure;
    }

    private static boolean touchesBigger(Site site, int rank, ChunkPos pos, BoundingBox box) {
        if (rank == 0) {
            return false;
        }
        for (Holder<StructureSet> other : site.state().possibleStructureSets()) {
            int otherRank = rank(other);
            if (otherRank >= rank || !(other.value().placement() instanceof RandomSpreadStructurePlacement placement)) {
                continue;
            }
            int spacing = placement.spacing();
            for (int cellX = Math.floorDiv(pos.x() - REACH, spacing); cellX <= Math.floorDiv(pos.x() + REACH, spacing); cellX++) {
                for (int cellZ = Math.floorDiv(pos.z() - REACH, spacing); cellZ <= Math.floorDiv(pos.z() + REACH, spacing); cellZ++) {
                    ChunkPos bigger = placement.getPotentialStructureChunk(site.state().getLevelSeed(), cellX * spacing, cellZ * spacing);
                    if (bigger.getChessboardDistance(pos) > REACH) {
                        continue;
                    }
                    BoundingBox outline = outline(site, other.value(), otherRank, bigger);
                    if (outline != null && box.minX() - gap <= outline.maxX() && box.maxX() + gap >= outline.minX()
                            && box.minZ() - gap <= outline.maxZ() && box.maxZ() + gap >= outline.minZ()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /** The outline of the bigger place that starts in this chunk, or null when nothing gets built there. */
    private static BoundingBox outline(Site site, StructureSet set, int rank, ChunkPos pos) {
        Memory known = memory;
        if (known == null || known.state() != site.state() || known.outlines().size() > MAX_REMEMBERED) {
            memory = known = new Memory(site.state(), new ConcurrentHashMap<>());
        }
        Spot spot = new Spot(rank, pos.pack());
        Optional<BoundingBox> outline = known.outlines().get(spot);
        if (outline == null) {
            outline = Optional.empty();
            if (set.placement().isStructureChunk(site.state(), pos.x(), pos.z())) {
                StructureStart start = site.start(set, pos);
                if (start != null && !touchesBigger(site, rank, pos, start.getBoundingBox())) {
                    outline = Optional.of(start.getBoundingBox());
                }
            }
            known.outlines().put(spot, outline);
        }
        return outline.orElse(null);
    }
}
