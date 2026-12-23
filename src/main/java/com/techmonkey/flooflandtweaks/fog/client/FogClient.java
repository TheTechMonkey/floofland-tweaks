package com.techmonkey.flooflandtweaks.fog.client;

import com.techmonkey.flooflandtweaks.fog.FogBlock;
import com.techmonkey.flooflandtweaks.fog.FogBlockEntity;
import com.techmonkey.flooflandtweaks.fog.FogBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.Minecraft;

/** Client side of the fog block. */
public final class FogClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FogLayer.init();
        // Also works with /particle, as one plain grey sheet.
        ParticleProviderRegistry.getInstance().register(FogBlocks.FOG, sprites -> {
            FogEmitter.sprites = sprites;
            return (type, level, x, y, z, xd, yd, zd, random) -> new FogParticle(level, x, y, z, sprites.get(random), null, 2.0F + random.nextFloat() * 1.5F, 0.3F);
        });
        FogBlockEntity.clientTick = FogEmitter::tick;
        FogBlockEntity.clientRemoved = FogEmitter::removed;
        FogBlock.openScreen = pos -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null && mc.level.getBlockEntity(pos) instanceof FogBlockEntity fog) {
                mc.setScreenAndShow(new FogScreen(fog));
            }
        };
    }
}
