package com.techmonkey.flooflandtweaks.fog.client;

import com.techmonkey.flooflandtweaks.fog.FogSettings;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** One big, very faint sheet of fog: fades in and out slowly, drifts (or falls), and thins out right in front of the camera. */
public final class FogParticle extends SingleQuadParticle {
    /** How many times wider than tall the fog in the picture is. */
    static final float FLATNESS = 2.8F;
    static final float AVERAGE_LIFE = 320.0F;
    private static final float LIFE_SPAN = 160.0F, SWITCH_TICKS = 20.0F;
    /** Blocks a tick, after a slow start of about START_TICKS. */
    static final float FALL_SPEED = 0.055F;
    private static final float START_TICKS = 15.0F;

    private final FogEmitter emitter;
    private final int version;
    private final float strength;
    private final double driftX, driftZ;
    /** Fades the whole sheet in when it appears and out when its block is changed or removed. */
    private float shown, oldShown;
    private boolean falling, endless, blocked;
    private double startX, startY, startZ, outX, outZ;

    FogParticle(ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite, FogEmitter emitter, float size, float strength) {
        super(level, x, y, z, sprite);
        this.emitter = emitter;
        version = emitter == null ? 0 : emitter.version;
        recolor();
        this.strength = strength * (0.7F + random.nextFloat() * 0.6F);
        hasPhysics = false;
        gravity = 0.0F;
        quadSize = size;
        lifetime = (int) (AVERAGE_LIFE + (random.nextFloat() - 0.5F) * LIFE_SPAN);
        double angle = random.nextDouble() * Math.PI * 2, speed = 0.002 + random.nextDouble() * 0.006;
        driftX = Math.cos(angle) * speed;
        driftZ = Math.sin(angle) * speed;
        roll = oRoll = (random.nextFloat() - 0.5F) * 0.25F;
        alpha = 0;
    }

    private FogSettings settings() {
        return emitter == null ? FogSettings.DEFAULT : emitter.settings;
    }

    private void recolor() {
        int color = settings().color();
        setColor((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F);
    }

    /** For filling an empty area at once, so the sheets don't all fade together. */
    void startAnywhere() {
        age = random.nextInt(lifetime);
        if (falling) {
            followFall();
            xo = x;
            yo = y;
            zo = z;
        }
    }

    /** Makes this a tall streak that goes out over an edge and sinks this many blocks. Endless ones thin out on the way. */
    void fall(int blocks, int outX, int outZ, boolean endless) {
        falling = true;
        this.endless = endless;
        startX = x;
        startY = y;
        startZ = z;
        double out = 0.5 + random.nextDouble() * 0.5;
        this.outX = outX * out;
        this.outZ = outZ * out;
        lifetime = (int) (blocks / FALL_SPEED + START_TICKS);
        roll = oRoll = (float) (Math.PI / 2) + (random.nextFloat() - 0.5F) * 0.3F;
    }

    private void followFall() {
        double begun = 1.0 - Math.exp(-age / START_TICKS);
        setPos(startX + outX * begun + driftX * age * 0.3, startY - FALL_SPEED * (age - START_TICKS * begun), startZ + outZ * begun + driftZ * age * 0.3);
    }

    /** Moves by its own drift only, so wind from other mods doesn't blow the fog away. */
    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        oldShown = shown;
        if (falling && age % 10 == 0 && !FogEmitter.open(level, new BlockPos.MutableBlockPos(), Mth.floor(x), Mth.floor(y), Mth.floor(z))) {
            // Something was built in its way.
            blocked = true;
        }
        boolean leaving = blocked || emitter != null && (emitter.gone || emitter.version != version);
        shown = Math.max(0.0F, Math.min(1.0F, shown + (leaving ? -1 : 1) / SWITCH_TICKS));
        if (++age >= lifetime || (leaving && shown <= 0)) {
            remove();
            return;
        }
        recolor();
        if (falling) {
            followFall();
        } else {
            setPos(x + driftX, y, z + driftZ);
        }
    }

    @Override
    public void move(double dx, double dy, double dz) {
    }

    @Override
    protected int getLightCoords(float partial) {
        int light = super.getLightCoords(partial);
        return LightCoordsUtil.pack(Math.max(LightCoordsUtil.block(light), settings().glow()), LightCoordsUtil.sky(light));
    }

    @Override
    public void extract(QuadParticleRenderState state, Camera camera, float partial) {
        float part = Math.min(1.0F, (age + partial) / lifetime);
        float life = falling ? Math.min(1.0F, (age + partial) / 20.0F) * Math.min(1.0F, (1.0F - part) * (endless ? 1.4F : 5.0F)) : (float) Math.sin(part * Math.PI);
        float near = Math.max(0.0F, Math.min(1.0F, (float) (camera.position().distanceTo(new Vec3(x, y, z)) - 1.0) / 3.5F));
        alpha = strength * life * near * (oldShown + (shown - oldShown) * partial);
        if (alpha > 0.003F) {
            super.extract(state, camera, partial);
        }
    }

    @Override
    protected Layer getLayer() {
        return FogLayer.LAYER;
    }
}
