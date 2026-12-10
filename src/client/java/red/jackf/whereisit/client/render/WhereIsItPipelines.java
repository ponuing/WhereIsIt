package red.jackf.whereisit.client.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import red.jackf.whereisit.WhereIsIt;

import java.util.Optional;

public final class WhereIsItPipelines {
    private static RenderType debugQuadsNoDepth;

    public static void initRenderTypes(RenderPipeline.Snippet globals) {
        var pipeline = RenderPipeline.builder(globals)
                .withLocation(WhereIsIt.id("pipeline/debug_quads_no_depth"))
                .withVertexShader("core/position_color")
                .withFragmentShader("core/position_color")
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                .withDepthStencilState(Optional.empty())
                .withCull(false)
                .build();

        debugQuadsNoDepth = RenderType.create(
                "whereisit_debug_quads_no_depth",
                RenderSetup.nonOitBuilder(pipeline).createRenderSetup()
        );
    }

    public static RenderType debugQuadsNoDepth() {
        return debugQuadsNoDepth;
    }

    private WhereIsItPipelines() {}
}
