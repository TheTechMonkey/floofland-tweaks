package com.techmonkey.flooflandtweaks.fog.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.ShaderType;
import com.techmonkey.flooflandtweaks.FlooflandTweaks;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.resources.Identifier;

/**
 * The game's see-through particle drawing with two changes: fog doesn't write depth, so sheets never cut each other off,
 * and very faint parts are kept (the game drops anything under 10%). With shaders on, Iris draws it as a see-through
 * particle; the shader pack then has to keep faint particles too (see the README).
 */
final class FogLayer {
    private static final Map<OitStage, RenderPipeline> PIPELINES = new HashMap<>();
    static final SingleQuadParticle.Layer LAYER = new SingleQuadParticle.Layer(true, SingleQuadParticle.Layer.TRANSLUCENT.textureAtlasLocation(), FogLayer::pipeline);

    private FogLayer() {
    }

    static void init() {
        pipeline(null);
        for (OitStage stage : OitStage.values()) {
            pipeline(stage);
        }
    }

    private static synchronized RenderPipeline pipeline(OitStage stage) {
        RenderPipeline known = PIPELINES.get(stage);
        if (known != null) {
            return known;
        }
        RenderPipeline base = SingleQuadParticle.Layer.TRANSLUCENT.pipelineProvider().apply(stage);
        DepthStencilState depth = base.getDepthStencilState();
        DepthStencilState noWrite = depth == null ? null
                : new DepthStencilState(depth.depthTest(), false, depth.depthBiasScaleFactor(), depth.depthBiasConstant(), depth.stencilTest());
        Map<ShaderType, Identifier> shaders = new HashMap<>(base.getShaders());
        shaders.put(ShaderType.FRAGMENT, FlooflandTweaks.id("core/fog"));
        RenderPipeline fog = new RenderPipeline(FlooflandTweaks.id("pipeline/fog" + (stage == null ? "" : "_" + stage.name().toLowerCase(Locale.ROOT))),
                Map.copyOf(shaders), base.getShaderDefines(), base.getBindGroupLayouts(), base.getColorTargetStates().toArray(new ColorTargetState[0]), noWrite,
                base.getPolygonMode(), base.isCull(), base.getVertexFormatBindings().toArray(new VertexFormat[0]), base.getPrimitiveTopology(),
                base.pushConstantSize()) { };
        PIPELINES.put(stage, fog);
        if (FabricLoader.getInstance().isModLoaded("iris")) {
            try {
                Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                Class<?> program = Class.forName("net.irisshaders.iris.api.v0.IrisProgram");
                api.getMethod("assignPipeline", RenderPipeline.class, program)
                        .invoke(api.getMethod("getInstance").invoke(null), fog, program.getField("PARTICLES_TRANSLUCENT").get(null));
            } catch (ReflectiveOperationException e) {
                FlooflandTweaks.LOGGER.warn("Could not tell Iris how to draw fog, so it may not show with shaders", e);
            }
        }
        return fog;
    }
}
