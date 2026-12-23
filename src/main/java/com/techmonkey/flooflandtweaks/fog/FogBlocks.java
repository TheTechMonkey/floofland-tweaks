package com.techmonkey.flooflandtweaks.fog;

import com.techmonkey.flooflandtweaks.FlooflandTweaks;
import java.util.Set;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** The fog block: registration and the server side of its settings screen. */
public final class FogBlocks implements ModInitializer {
    public static FogBlock FOG_BLOCK;
    public static Item FOG_BLOCK_ITEM;
    public static BlockEntityType<FogBlockEntity> FOG_BLOCK_ENTITY;
    public static final SimpleParticleType FOG = FabricParticleTypes.simple(true);

    @Override
    public void onInitialize() {
        Identifier id = FlooflandTweaks.id("fog_block");
        FOG_BLOCK = Registry.register(BuiltInRegistries.BLOCK, id, new FogBlock(BlockBehaviour.Properties.of()
                .setId(ResourceKey.create(Registries.BLOCK, id)).strength(0.5F).sound(BlockSoundSets.WOOL)));
        FOG_BLOCK_ITEM = Registry.register(BuiltInRegistries.ITEM, id,
                new BlockItem(FOG_BLOCK, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
        FOG_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, new BlockEntityType<>(FogBlockEntity::new, Set.of(FOG_BLOCK)));
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, FlooflandTweaks.id("fog"), FOG);
        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("functional_blocks")))
                .register(entries -> entries.accept(FOG_BLOCK_ITEM));

        PayloadTypeRegistry.serverboundPlay().register(UpdateFogPayload.TYPE, UpdateFogPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(UpdateFogPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            if (player.mayBuild() && player.isWithinBlockInteractionRange(payload.pos(), 4.0) && player.level().mayInteract(player, payload.pos())
                    && player.level().getBlockEntity(payload.pos()) instanceof FogBlockEntity fog) {
                fog.setSettings(payload.settings());
            }
        });
    }
}
