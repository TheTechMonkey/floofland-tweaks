package com.techmonkey.flooflandtweaks.grindstone;

import com.techmonkey.flooflandtweaks.FlooflandTweaks;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ExtractRequestPayload(int containerId, int mode, String enchantmentId) implements CustomPacketPayload {
    public static final int MODE_SPLIT = 0;
    public static final int MODE_PICK = 1;
    public static final int MODE_ALL = 2;

    public static final Type<ExtractRequestPayload> TYPE = new Type<>(FlooflandTweaks.id("grindstone_extract"));
    public static final StreamCodec<ByteBuf, ExtractRequestPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, ExtractRequestPayload::containerId,
        ByteBufCodecs.VAR_INT, ExtractRequestPayload::mode,
        ByteBufCodecs.STRING_UTF8, ExtractRequestPayload::enchantmentId,
        ExtractRequestPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
