package com.techmonkey.flooflandtweaks.settings;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client to server: an operator's new settings. The server checks permission and ranges before using them. */
public record UpdateSettingsPayload(String json) implements CustomPacketPayload {
    public static final Type<UpdateSettingsPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("floofland_tweaks", "update_settings"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateSettingsPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(32767), UpdateSettingsPayload::json, UpdateSettingsPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
