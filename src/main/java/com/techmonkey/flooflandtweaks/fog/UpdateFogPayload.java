package com.techmonkey.flooflandtweaks.fog;

import com.techmonkey.flooflandtweaks.FlooflandTweaks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: new settings for one fog block. */
public record UpdateFogPayload(BlockPos pos, FogSettings settings) implements CustomPacketPayload {
    public static final Type<UpdateFogPayload> TYPE = new Type<>(FlooflandTweaks.id("update_fog"));
    private static final StreamCodec<RegistryFriendlyByteBuf, FogSettings> SETTINGS = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, FogSettings::color, ByteBufCodecs.VAR_INT, FogSettings::thickness, ByteBufCodecs.VAR_INT, FogSettings::height,
            ByteBufCodecs.VAR_INT, FogSettings::spread, ByteBufCodecs.VAR_INT, FogSettings::glow, FogSettings::new);
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateFogPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, UpdateFogPayload::pos, SETTINGS, UpdateFogPayload::settings, UpdateFogPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
