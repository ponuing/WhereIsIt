package red.jackf.whereisit.client.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import red.jackf.whereisit.client.render.Rendering;
import red.jackf.whereisit.config.WhereIsItConfig;

@Mixin(SlotWidget.class)
public class SlotWidgetMixin {
    @Inject(method = "extractWidgetRenderState", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/inventory/SlotWidget;extractSlotHighlight(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;)V",
            ordinal = 0,
            shift = At.Shift.AFTER
    ))
    private void beforeItem(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (!WhereIsItConfig.INSTANCE.instance().getClient().renderHighlightAboveItems) {
            Rendering.renderSlotHighlight((SlotWidget) (Object) this, graphics, false);
        }
    }

    @Inject(method = "extractWidgetRenderState", at = @At("RETURN"))
    private void afterItem(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (WhereIsItConfig.INSTANCE.instance().getClient().renderHighlightAboveItems) {
            Rendering.renderSlotHighlight((SlotWidget) (Object) this, graphics, true);
        }
    }
}
