package dev.dov.hack.echo.client.mixin;
import dev.dov.hack.echo.client.platform.Platform;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.dov.hack.echo.client.event.render.OutlineFramebufferEvent;
import dev.dov.hack.echo.client.gfx.HandChamsRenderer;
import java.util.Set;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelRenderer.class)
public abstract class WorldRendererFramebufferMixin implements Platform.SceneBuffer {
    @Shadow private RenderTarget entityOutlineTarget;
    @Shadow private boolean currentFrameRendersEntityOutline;
    @Unique private boolean echo$skipNextOutlineDraw;

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ShaderManager;getPostChain(Lnet/minecraft/resources/Identifier;Ljava/util/Set;)Lnet/minecraft/client/renderer/PostChain;"))
    private PostChain loadOutlinePostEffect(ShaderManager loader, Identifier id, Set<Identifier> framebufferIds, Operation<PostChain> original) {
        OutlineFramebufferEvent.Render event = new OutlineFramebufferEvent.Render();
        event.post();
        return event.cancelled ? null : original.call(loader, id, framebufferIds);
    }

    @Inject(method = "blitEntityOutline", at = @At("HEAD"), cancellable = true)
    private void cancelPreparedOutlineDraw(CallbackInfo callback) {
        if (echo$skipNextOutlineDraw) {
            echo$skipNextOutlineDraw = false;
            callback.cancel();
        }
    }

    @WrapOperation(method = "blitEntityOutline", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/pipeline/RenderTarget;getColorTextureView()Lcom/mojang/renderpearl/api/textures/GpuTextureView;"))
    private com.mojang.renderpearl.api.textures.GpuTextureView useHandChamsOutlineTexture(RenderTarget target, Operation<com.mojang.renderpearl.api.textures.GpuTextureView> original) {
        if (HandChamsRenderer.isFlushingOutlines() && HandChamsRenderer.getFramebuffer() != null) {
            return HandChamsRenderer.getFramebuffer().getColorTextureView();
        }
        return original.call(target);
    }

    @Override
    public void updateOutlineFramebufferCancellation() {
        OutlineFramebufferEvent.Prepare event = new OutlineFramebufferEvent.Prepare(
                entityOutlineTarget, currentFrameRendersEntityOutline);
        event.post();
        echo$skipNextOutlineDraw = event.cancelled;
    }
}
