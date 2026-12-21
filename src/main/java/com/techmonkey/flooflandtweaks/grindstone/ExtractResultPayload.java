package com.techmonkey.flooflandtweaks.grindstone;

import com.techmonkey.flooflandtweaks.FlooflandTweaks;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ExtractResultPayload(int status, int extracted) implements CustomPacketPayload {
    public static final int COMPLETE = 0;
    public static final int PARTIAL = 1;
    public static final int INVALID = 2;
    public static final int NO_BOOKS = 3;
    public static final int NO_SPACE = 4;
    public static final int NOT_FOUND = 5;
    public static final int NONE = 6;

    public static final Type<ExtractResultPayload> TYPE = new Type<>(FlooflandTweaks.id("grindstone_result"));
    public static final StreamCodec<ByteBuf, ExtractResultPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, ExtractResultPayload::status,
        ByteBufCodecs.VAR_INT, ExtractResultPayload::extracted,
        ExtractResultPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
