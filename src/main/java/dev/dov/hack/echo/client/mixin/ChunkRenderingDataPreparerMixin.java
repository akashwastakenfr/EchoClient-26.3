package dev.dov.hack.echo.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.event.render.OcclusionGraphEvent;
import net.minecraft.client.renderer.SectionOcclusionGraph;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SectionOcclusionGraph.class)
public class ChunkRenderingDataPreparerMixin {
    @ModifyExpressionValue(method = "runPartialUpdate", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/renderer/state/level/CameraRenderState;smartCull:Z"))
    private boolean modifyUpdateSectionOcclusionGraph(boolean smartCull) {
        if (EchoClient.eventsDisabled) {
            return smartCull;
        }
        if (!smartCull) {
            return false;
        }
        OcclusionGraphEvent event = new OcclusionGraphEvent();
        event.post();
        return event.cancelled ? false : smartCull;
    }

    @ModifyExpressionValue(method = "lambda$scheduleFullUpdate$0", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/renderer/state/level/CameraRenderState;smartCull:Z"))
    private boolean modifyFullUpdateSmartCull(boolean smartCull) {
        return modifyUpdateSectionOcclusionGraph(smartCull);
    }
}
