package com.techmonkey.flooflandtweaks.settings;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server to client: the server's settings, as the flat JSON from SettingsValues.toJson(). */
public record SettingsPayload(String json) implements CustomPacketPayload {
    public static final Type<SettingsPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("floofland_tweaks", "settings"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SettingsPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(32767), SettingsPayload::json, SettingsPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
