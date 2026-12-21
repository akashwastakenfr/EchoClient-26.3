package dev.dov.hack.echo.client.keyboard;

import dev.dov.hack.echo.client.event.input.AttackKeyEvent;
import dev.dov.hack.echo.client.event.input.KeybindingEvent;
import dev.dov.hack.echo.client.event.input.UseKeyEvent;
import dev.dov.hack.echo.client.mixin.accessor.KeyBindingAccessor;
import dev.dov.hack.echo.client.mixin.accessor.MouseAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

public final class InputState {
    private InputState() {
    }

    
    public static void applyExtraClicks(KeybindingEvent event) {
        if (event.cancelled || event.getClickCountDelta() <= 0
                || Minecraft.getInstance().gui.screen() != null) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (event instanceof AttackKeyEvent) {
            replayMouseClicks(client, client.options.keyAttack, event.getClickCountDelta());
        } else if (event instanceof UseKeyEvent) {
            replayMouseClicks(client, client.options.keyUse, event.getClickCountDelta());
        }
    }

    private static void replayMouseClicks(Minecraft client, KeyMapping binding, int count) {
        if (KeybindingCache.isPressed(binding)) {
            return;
        }
        KeyStateOverrides.setPressed(binding, true);
        InputConstants.Key key = ((KeyBindingAccessor) binding).getBoundKey();
        if (key.getType() != InputConstants.Type.MOUSE) {
            return;
        }
        boolean wasPressed = binding.isDown();
        long handle = client.getWindow().handle();
        MouseButtonInfo input = new MouseButtonInfo(key.getValue(), 0);
        for (int i = 0; i < count; i++) {
            ((MouseAccessor) client.mouseHandler).invokeOnMouseButton(handle, input, GLFW.GLFW_PRESS);
            ((MouseAccessor) client.mouseHandler).invokeOnMouseButton(handle, input, GLFW.GLFW_RELEASE);
        }
        binding.setDown(wasPressed);
    }
}
