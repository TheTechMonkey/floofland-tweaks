package com.techmonkey.flooflandtweaks.grindstone;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/** Pick, split or combine enchantments into books at a grindstone. */
public final class GrindstoneDisenchantment implements ModInitializer {
    @Override
    public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(ExtractRequestPayload.TYPE, ExtractRequestPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ExtractResultPayload.TYPE, ExtractResultPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ExtractRequestPayload.TYPE,
            (payload, context) -> ExtractionService.handle(context.player(), payload));
    }
}
