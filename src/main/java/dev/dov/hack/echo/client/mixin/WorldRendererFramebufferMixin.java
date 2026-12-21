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
    @Shadow private RenderTarget entityOutlineFramebuffer;
    @Shadow protected abstract boolean canDrawEntityOutlines();
    @Unique private boolean echo$skipNextOutlineDraw;

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ShaderManager;loadPostEffect(Lnet/minecraft/resources/Identifier;Ljava/util/Set;)Lnet/minecraft/client/renderer/PostChain;"))
    private PostChain loadOutlinePostEffect(ShaderManager loader, Identifier id, Set<Identifier> framebufferIds, Operation<PostChain> original) {
        OutlineFramebufferEvent.Render event = new OutlineFramebufferEvent.Render();
        event.post();
        return event.cancelled ? null : original.call(loader, id, framebufferIds);
    }

    @Inject(method = "drawEntityOutlinesFramebuffer", at = @At("HEAD"), cancellable = true)
    private void cancelPreparedOutlineDraw(CallbackInfo callback) {
        if (echo$skipNextOutlineDraw) {
            echo$skipNextOutlineDraw = false;
            callback.cancel();
        }
    }

    @Inject(method = "getEntityOutlinesFramebuffer", at = @At("RETURN"), cancellable = true)
    private void useHandChamsFramebuffer(CallbackInfoReturnable<RenderTarget> callback) {
        if (HandChamsRenderer.isFlushingOutlines()) {
            callback.setReturnValue(HandChamsRenderer.getFramebuffer());
        }
    }

    @Override
    public void updateOutlineFramebufferCancellation() {
        OutlineFramebufferEvent.Prepare event = new OutlineFramebufferEvent.Prepare(
                entityOutlineFramebuffer, canDrawEntityOutlines());
        event.post();
        echo$skipNextOutlineDraw = event.cancelled;
    }
}
