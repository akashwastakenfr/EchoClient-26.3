package dev.dov.hack.echo.client.mixin;

import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.event.render.InGameHudEvent;
import dev.dov.hack.echo.client.event.render.NauseaOverlayEvent;
import dev.dov.hack.echo.client.event.render.PortalOverlayEvent;
import dev.dov.hack.echo.client.event.render.SpyglassOverlayEvent;
import dev.dov.hack.echo.client.event.render.VignetteOverlayEvent;
import dev.dov.hack.echo.client.modules.impl.render.Hotbar;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.DeltaTracker;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class InGameHudMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void onRenderHead(GuiGraphicsExtractor context, DeltaTracker tickCounter, CallbackInfo callback) {
        if (!EchoClient.eventsDisabled) {
            InGameHudEvent event = new InGameHudEvent();
            event.post();
            if (event.cancelled) {
                callback.cancel();
            }
        }
    }

    @Inject(method = "extractHotbarAndDecorations", at = @At("HEAD"), cancellable = true)
    public void onRenderHotbarHead(GuiGraphicsExtractor context, DeltaTracker tickCounter, CallbackInfo callback) {
        if (!EchoClient.eventsDisabled && Hotbar.replacesVanillaHotbar()) {
            callback.cancel();
        }
    }

    @Inject(method = "extractVignette", at = @At("HEAD"), cancellable = true)
    public void onRenderVignetteOverlayHead(GuiGraphicsExtractor context, Entity entity, CallbackInfo callback) {
        if (!EchoClient.eventsDisabled) {
            VignetteOverlayEvent event = new VignetteOverlayEvent();
            event.post();
            if (event.cancelled) {
                callback.cancel();
            }
        }
    }

    @Inject(method = "extractConfusionOverlay", at = @At("HEAD"), cancellable = true)
    public void onRenderNauseaOverlayHead(GuiGraphicsExtractor context, float strength, CallbackInfo callback) {
        if (!EchoClient.eventsDisabled) {
            NauseaOverlayEvent event = new NauseaOverlayEvent();
            event.post();
            if (event.cancelled) {
                callback.cancel();
            }
        }
    }

    @Inject(method = "extractSpyglassOverlay", at = @At("HEAD"), cancellable = true)
    public void onRenderSpyglassOverlayHead(GuiGraphicsExtractor context, float scale, CallbackInfo callback) {
        if (!EchoClient.eventsDisabled) {
            SpyglassOverlayEvent event = new SpyglassOverlayEvent();
            event.post();
            if (event.cancelled) {
                callback.cancel();
            }
        }
    }

    @Inject(method = "extractPortalOverlay", at = @At("HEAD"), cancellable = true)
    public void onRenderPortalOverlayHead(GuiGraphicsExtractor context, float strength, CallbackInfo callback) {
        if (!EchoClient.eventsDisabled) {
            PortalOverlayEvent event = new PortalOverlayEvent();
            event.post();
            if (event.cancelled) {
                callback.cancel();
            }
        }
    }
}
