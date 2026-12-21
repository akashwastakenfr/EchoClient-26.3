package dev.dov.hack.echo.client.mixin;
import dev.dov.hack.echo.client.platform.Platform;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.event.render.HudRenderEvent;
import dev.dov.hack.echo.client.handlers.rotation.RotationPriority;
import dev.dov.hack.echo.client.render.bridge.DrawContextAdapter;
import dev.dov.hack.echo.client.render.bridge.MinecraftRenderState;
import dev.dov.hack.echo.client.render.FramebufferBlur;
import dev.dov.hack.echo.client.render.ui.UiRenderer;
import dev.dov.hack.echo.client.gui.ClientScreen;
import dev.dov.hack.echo.client.render.player.PlayerPreviewRenderer;
import dev.dov.hack.echo.client.gfx.command.CommandEncoder;
import java.util.OptionalInt;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.GameRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiRenderer.class)
public abstract class GuiRendererMixin implements Platform.GuiLoop {
    @Shadow @Final private GuiRenderState renderState;
    @Unique
    private static volatile boolean echo$resolvedClasses;
    @Unique private boolean echo$mainGuiPass;
    @Unique private boolean echo$pendingHud;
    @Unique private boolean echo$drawHudBeforeBlur;
    @Unique private boolean echo$mirrorDraws;

    
    @Unique
    private static boolean echo$shouldDeferHud() {
        if (!echo$resolvedClasses) {
            try {
                Class.forName(RotationPriority.class.getName(), true, RotationPriority.class.getClassLoader());
                Class.forName(Screen.class.getName(), true, Screen.class.getClassLoader());
            } catch (ClassNotFoundException missingResolvedClass) {
                throw new IllegalStateException("Resolved class initialization failed", missingResolvedClass);
            }
            echo$resolvedClasses = true;
        }
        Screen screen = MinecraftRenderState.getScreen();
        if (screen instanceof ClientScreen) {
            return true;
        }
        return screen == null && !MinecraftRenderState.hasOverlay();
    }

    @Inject(method = "render()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;prepare()V"))
    private void prepareHudPass(CallbackInfo callback) {
        echo$pendingHud = false;
        echo$drawHudBeforeBlur = false;
        echo$mirrorDraws = false;
        if (echo$mainGuiPass && !EchoClient.eventsDisabled && EchoClient.uiRenderer != null && EchoClient.commandEncoder != null) {
            if (!EchoClient.externalRendererActive && MinecraftRenderState.getScreen() instanceof ClientScreen) {
                EchoClient.uiRenderer.updateBackdrop();
            }
            EchoClient.uiRenderer.renderPendingItems();
            PlayerPreviewRenderer.beginFrame();
            if (!echo$shouldDeferHud() && MinecraftRenderState.hasOverlay()) {
                if (!EchoClient.externalRendererActive) {
                    echo$renderHud(false);
                }
            } else {
                echo$pendingHud = true;
                if (!echo$shouldDeferHud()) {
                    echo$drawHudBeforeBlur = ((Platform.GuiState) renderState).prepareScreenBlurLayer();
                }
            }
        }
    }

    @WrapOperation(method = "draw", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;processBlurEffect()V"))
    private void renderHudAtBlur(GameRenderer renderer, Operation<Void> original) {
        if (echo$drawHudBeforeBlur) {
            echo$drawHudBeforeBlur = false;
            echo$pendingHud = false;
            if (EchoClient.externalRendererActive) {
                echo$mirrorDraws = true;
                echo$renderHudToOverlay();
            } else {
                echo$renderHud(false);
            }
        }
        if (!((Platform.GuiState) renderState).isScreenBlurLayerInstalled()) {
            original.call(renderer);
            if (echo$mirrorDraws) {
                EchoClient.externalRenderer.framebufferBlur().applyBlur();
            }
        }
    }

    @WrapOperation(method = "draw", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;executeDrawRange(Ljava/util/function/Supplier;Lcom/mojang/blaze3d/pipeline/RenderTarget;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;II)V", ordinal = 1))
    private void mirrorGuiDraw(GuiRenderer renderer, Supplier<String> label, RenderTarget target, GpuBufferSlice dynamicTransforms, int start, int end, Operation<Void> original) {
        original.call(renderer, label, target, dynamicTransforms, start, end);
        if (echo$mirrorDraws) {
            RenderTarget overlay = EchoClient.externalRenderer.framebufferBlur().framebuffer();
            original.call(renderer, label, overlay, dynamicTransforms, start, end);
        }
    }

    @Inject(method = "render()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;draw()V", shift = At.Shift.AFTER))
    private void finishPendingHud(CallbackInfo callback) {
        if (echo$pendingHud) {
            echo$pendingHud = false;
            echo$drawHudBeforeBlur = false;
            echo$renderHud(false);
        }
    }

    @Unique
    private void echo$renderHud(boolean updateBackdrop) {
        UiRenderer renderer = EchoClient.uiRenderer;
        if (updateBackdrop) {
            renderer.updateBackdrop();
        }
        renderer.beginFrame();
        echo$postHudEvent();
        renderer.endFrame();
    }

    @Unique
    private void echo$renderHudToOverlay() {
        FramebufferBlur overlay = EchoClient.externalRenderer.framebufferBlur();
        overlay.captureMainFramebuffer();
        CommandEncoder encoder = EchoClient.commandEncoder;
        EchoClient.worldRenderer.beginTarget(encoder, overlay.colorTexture(), OptionalInt.empty());
        EchoClient.uiRenderer.beginFrame(encoder, overlay.colorTexture(), overlay.depthTexture(), OptionalInt.empty());
        echo$postHudEvent();
        EchoClient.uiRenderer.endFrame();
    }

    @Unique
    private void echo$postHudEvent() {
        Minecraft client = Minecraft.getInstance();
        int mouseX = (int) client.mouseHandler.getScaledXPos(client.getWindow());
        int mouseY = (int) client.mouseHandler.getScaledYPos(client.getWindow());
        GuiGraphicsExtractor drawContext = new GuiGraphicsExtractor(client, renderState, mouseX, mouseY);
        UiRenderer renderer = EchoClient.uiRenderer;
        new HudRenderEvent(new PoseStack(), client.getDeltaTracker().getGameTimeDeltaPartialTick(true), DrawContextAdapter.wrap(drawContext), renderer, renderer.backdropTexture).post();
    }

    @Override
    public void setMainGuiPass(boolean mainGuiPass) {
        echo$mainGuiPass = mainGuiPass;
    }
}
