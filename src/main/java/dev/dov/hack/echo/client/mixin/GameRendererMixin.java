package dev.dov.hack.echo.client.mixin;
import dev.dov.hack.echo.client.platform.Platform;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.event.render.WorldRenderEvent;
import dev.dov.hack.echo.client.gfx.FullscreenEffects;
import dev.dov.hack.echo.client.render.bridge.MinecraftRenderState;
import dev.dov.hack.echo.client.render.world.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.fog.FogRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin implements Platform.RenderLoop {
    @Shadow @Final private FogRenderer fogRenderer;
    @Shadow @Final private GuiRenderer guiRenderer;
    @Shadow protected abstract void bobView(net.minecraft.client.renderer.state.level.CameraRenderState cameraRenderState, PoseStack matrices);
    @Shadow protected abstract void bobHurt(net.minecraft.client.renderer.state.level.CameraRenderState cameraRenderState, PoseStack matrices);

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V", ordinal = 0))
    private void captureProjection(CallbackInfo callback, @Local(ordinal = 0) Matrix4f projection) {
        FullscreenEffects.captureProjection(projection);
    }

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;render(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;ZLnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;Lorg/joml/Vector4f;ZZ)V", shift = At.Shift.BEFORE))
    private void renderWorldOverlays(CallbackInfo callback, @Local(ordinal = 0) Matrix4f projection, @Local PoseStack matrices) {
        if (!EchoClient.eventsDisabled && EchoClient.worldRenderer != null && EchoClient.commandEncoder != null) {
            Minecraft client = Minecraft.getInstance();
            Camera camera = MinecraftRenderState.getCamera(Minecraft.getInstance());
            net.minecraft.client.renderer.state.GameRenderState renderState = ((GameRenderer) (Object) this).gameRenderState();
            net.minecraft.client.renderer.state.level.LevelRenderState levelState = renderState.levelRenderState;
            Matrix4f view = new Matrix4f(levelState.cameraRenderState.viewRotationMatrix);
            float tickProgress = levelState.worldPartialTicks;
            RenderSystem.getModelViewStack().pushMatrix().mul(view);
            PoseStack viewEffects = new PoseStack();
            echo$applyViewEffects(viewEffects, levelState.cameraRenderState);
            RenderSystem.getModelViewStack().mul(viewEffects.last().pose().invert());
            WorldRenderContext context = EchoClient.worldRenderer;
            context.setMatrices(view, projection);
            context.beginFrame();
            new WorldRenderEvent(matrices, tickProgress, client.getDeltaTracker().getGameTimeDeltaTicks(), camera, (GameRenderer) (Object) this, projection, view, client.levelRenderer, context).post();
            context.flush();
            RenderSystem.getModelViewStack().popMatrix();
        }
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;blitEntityOutline()V"))
    private void prepareEntityOutlines(CallbackInfo callback) {
        ((Platform.SceneBuffer) Minecraft.getInstance().levelRenderer).updateOutlineFramebufferCancellation();
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;render()V"))
    private void beginMainGuiPass(CallbackInfo callback) {
        ((Platform.GuiLoop) guiRenderer).setMainGuiPass(true);
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;render()V", shift = At.Shift.AFTER))
    private void endMainGuiPass(CallbackInfo callback) {
        ((Platform.GuiLoop) guiRenderer).setMainGuiPass(false);
    }

    @Inject(method = "resize", at = @At("HEAD"), cancellable = true)
    private void deferResizeWhileOverlayPresent(int width, int height, CallbackInfo callback) {
        if (Minecraft.getInstance() != null && MinecraftRenderState.getOverlay() != null) {
            callback.cancel();
        }
    }

    @Override
    public void renderGuiWithoutFog() {
        guiRenderer.render();
    }

    @Unique
    private void echo$applyViewEffects(PoseStack matrices, net.minecraft.client.renderer.state.level.CameraRenderState cameraRenderState) {
        bobHurt(cameraRenderState, matrices);
        if (Minecraft.getInstance().options.bobView().get()) {
            bobView(cameraRenderState, matrices);
        }
    }
}
