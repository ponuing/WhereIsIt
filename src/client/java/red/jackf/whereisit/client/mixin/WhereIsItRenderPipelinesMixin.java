package red.jackf.whereisit.client.mixin;

import net.minecraft.client.renderer.pipeline.RenderPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import red.jackf.whereisit.client.render.WhereIsItPipelines;

@Mixin(RenderPipelines.class)
public class WhereIsItRenderPipelinesMixin {
    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void whereisit$initRenderTypes(CallbackInfo ci) {
        WhereIsItPipelines.initRenderTypes(RenderPipelines.GLOBALS_SNIPPET);
    }
}
