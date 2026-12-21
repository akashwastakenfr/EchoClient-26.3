package dev.dov.hack.echo.client.mixin;

import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.event.input.PlayerInputEvent;
import dev.dov.hack.echo.client.modules.impl.render.Freecam;
import dev.dov.hack.echo.client.keyboard.KeybindingCache;
import dev.dov.hack.echo.client.mixin.accessor.KeyBindingAccessor;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.Options;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.world.entity.player.ClientInput;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends ClientInput {
    @Shadow @Final private Options settings;

    @Inject(method = "tick", at = @At("HEAD"))
    public void onTickHead(CallbackInfo callback) {
        if (EchoClient.eventsDisabled) {
            clearInputOverrides();
            return;
        }
        PlayerInputEvent.inputProcessed = false;
        PlayerInputEvent event = new PlayerInputEvent(
            settings.keyUp.isDown(), settings.keyDown.isDown(), settings.keyLeft.isDown(), settings.keyRight.isDown(), settings.keyJump.isDown(), settings.keyShift.isDown(), settings.keySprint.isDown()
        );
        event.post();
        PlayerInputEvent.lastInput = event;
        PlayerInputEvent.inputProcessed = true;
        updateKeyOverride(settings.keyUp, event.forward, event.originalInput.forward());
        updateKeyOverride(settings.keyDown, event.backward, event.originalInput.backward());
        updateKeyOverride(settings.keyLeft, event.left, event.originalInput.left());
        updateKeyOverride(settings.keyRight, event.right, event.originalInput.right());
        updateKeyOverride(settings.keyJump, event.jump, event.originalInput.jump());
        updateKeyOverride(settings.keyShift, event.sneak, event.originalInput.shift());
        updateKeyOverride(settings.keySprint, event.sprint, event.originalInput.sprint());
    }

    @Inject(method = "tick", at = @At("RETURN"))
    public void onTickReturn(CallbackInfo callback) {
        PlayerInputEvent event = PlayerInputEvent.lastInput;
        if (!EchoClient.eventsDisabled && event != null) {
            Freecam freecam = EchoClient.ModuleManager == null
                ? null : (Freecam) EchoClient.ModuleManager.findFeature(Freecam.class);
            if (freecam != null && freecam.isEnabled() && !event.allowMovementInFreecam) {
                keyPresses = new Input(false, false, false, false, false, false, false);
                moveVector = Vec2.ZERO;
            }
        }
    }

    @Unique
    private void updateKeyOverride(KeyMapping binding, boolean overridden, boolean original) {
        InputConstants.Key key = ((KeyBindingAccessor) binding).getBoundKey();
        if (key != null && key.getType() == InputConstants.Type.KEYBOARD) {
            KeybindingCache.updateOverride(key.getValue(), overridden, original);
        }
    }

    @Unique
    private void clearInputOverrides() {
        PlayerInputEvent.lastInput = null;
        PlayerInputEvent.inputProcessed = false;
        KeybindingCache.clearOverrides();
    }
}
