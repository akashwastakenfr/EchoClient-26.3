package dev.dov.hack.echo.client.mixin;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.event.EventBus;
import dev.dov.hack.echo.client.event.window.WindowFocusEvent;
import dev.dov.hack.echo.client.event.window.WindowPositionEvent;
import dev.dov.hack.echo.client.event.window.WindowSizeEvent;
import com.mojang.blaze3d.platform.Window;
import org.lwjgl.system.Platform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Window.class)
public abstract class WindowMixin implements dev.dov.hack.echo.client.platform.Platform.DisplayControl {
    @Shadow private boolean fullscreen;
    @Shadow private boolean fullscreenRequested;
    @Shadow private int x;
    @Shadow private int y;
    @Shadow private int width;
    @Shadow private int height;

    @Override
    public void invalidateFullscreenState() {
        if (fullscreen && fullscreenRequested) {
            fullscreen = false;
        }
    }

    @ModifyReturnValue(method = "useBorderlessFullscreenWindow", at = @At("RETURN"))
    private boolean forceBorderlessForExternalRenderer(boolean borderless) {
        if (EchoClient.externalRendererActive && Platform.get() == Platform.WINDOWS) {
            return true;
        }
        return borderless;
    }

    @Inject(method = "onMove", at = @At("TAIL"))
    void postWindowPosition(int newX, int newY, CallbackInfo callback) {
        if (EchoClient.eventsDisabled) {
            return;
        }
        EventBus.post(new WindowPositionEvent(newX, newY));
    }

    @Inject(method = "onResize", at = @At("TAIL"))
    void postWindowSize(int newWidth, int newHeight, CallbackInfo callback) {
        if (EchoClient.eventsDisabled) {
            return;
        }
        EventBus.post(new WindowSizeEvent(newWidth, newHeight));
    }

    @Inject(method = "onFocus", at = @At("TAIL"))
    void postWindowFocus(boolean focused, CallbackInfo callback) {
        if (EchoClient.eventsDisabled) {
            return;
        }
        EventBus.post(new WindowFocusEvent(focused));
    }
}
