package com.techmonkey.flooflandtweaks.mixin.common;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.techmonkey.flooflandtweaks.FlooflandTweaks;
import com.techmonkey.flooflandtweaks.keepapart.KeepApart;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Leaves out buildings that would touch a city, a village or another big place, and buildings that fail to generate. */
@Mixin(ChunkGenerator.class)
public class ChunkGeneratorMixin {
    @WrapOperation(method = "lambda$createStructuresForSets$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/structure/StructureSet;tryGenerateStartInChunk(Lnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/core/HolderGetter$Provider;Lnet/minecraft/world/level/chunk/ChunkGeneratorStructureState;Lnet/minecraft/world/level/ChunkPos;Lnet/minecraft/world/level/LevelHeightAccessor;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplateManager;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/world/level/biome/Climate$Sampler;)Lnet/minecraft/world/level/levelgen/structure/StructureStart;"))
    private StructureStart flooflandTweaks$keepApart(StructureSet set, ChunkGenerator generator, HolderGetter.Provider registries,
            ChunkGeneratorStructureState state, ChunkPos pos, LevelHeightAccessor heights, StructureTemplateManager templates,
            ResourceKey<Level> dimension, Climate.Sampler climate, Operation<StructureStart> original, @Local(argsOnly = true) Holder<StructureSet> holder) {
        StructureStart start;
        try {
            start = original.call(set, generator, registries, state, pos, heights, templates, dimension, climate);
            if (start != null && KeepApart.inTheWay(new KeepApart.Site(generator, registries, state, heights, templates, dimension, climate), holder, pos, start)) {
                return null;
            }
        } catch (RuntimeException | StackOverflowError e) {
            // Left alone, the game stops here, or waits forever for this chunk when it happens while a world is starting.
            FlooflandTweaks.LOGGER.error("A building from {} failed to generate at chunk {}, leaving it out", holder.getRegisteredName(), pos, e);
            return null;
        }
        return start;
    }
}
