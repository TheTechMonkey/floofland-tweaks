package com.techmonkey.flooflandtweaks.fog;

import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Keeps a fog block's settings and sends them to players. The fog itself is drawn by each player's own game. */
public final class FogBlockEntity extends BlockEntity {
    /** Set by the client side: makes the fog, and lets it fade when the block goes away. */
    public static Consumer<FogBlockEntity> clientTick = fog -> { };
    public static Consumer<FogBlockEntity> clientRemoved = fog -> { };

    private FogSettings settings = FogSettings.DEFAULT;
    /** The client's fog state for this block. */
    public Object clientFog;

    public FogBlockEntity(BlockPos pos, BlockState state) {
        super(FogBlocks.FOG_BLOCK_ENTITY, pos, state);
    }

    public FogSettings settings() {
        return settings;
    }

    /** Changes the settings. On the server this also saves them and sends them to everyone nearby. */
    public void setSettings(FogSettings settings) {
        this.settings = settings;
        if (level != null && !level.isClientSide()) {
            setChanged();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        settings = FogSettings.load(input);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        settings.save(output);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && level.isClientSide()) {
            clientRemoved.accept(this);
        }
    }
}
