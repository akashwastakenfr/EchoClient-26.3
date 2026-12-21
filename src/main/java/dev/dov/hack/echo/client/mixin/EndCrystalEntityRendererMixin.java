package dev.dov.hack.echo.client.mixin;

import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.modules.impl.render.NoRender;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EndCrystalRenderer.class)
public abstract class EndCrystalEntityRendererMixin {
    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("HEAD"))
    public void onRenderHead(EndCrystalRenderState state, PoseStack matrices, SubmitNodeCollector commands, CameraRenderState camera, CallbackInfo callback) {
        if (!EchoClient.eventsDisabled && EchoClient.ModuleManager != null) {
            NoRender noRender = (NoRender) EchoClient.ModuleManager.findFeature(NoRender.class);
            if (noRender != null && noRender.isEnabled() && NoRender.noCrystalBounce.getValue()) {
                state.ageInTicks = 0.0F;
            }
        }
    }
}
