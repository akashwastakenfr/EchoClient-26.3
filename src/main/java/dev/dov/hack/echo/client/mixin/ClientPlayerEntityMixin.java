package dev.dov.hack.echo.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.authlib.GameProfile;
import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.event.interaction.CrosshairTargetEvent;
import dev.dov.hack.echo.client.event.lifecycle.PlayerTickEvent;
import dev.dov.hack.echo.client.event.movement.MovementPacketEvent;
import dev.dov.hack.echo.client.event.movement.MovementSpeedEvent;
import dev.dov.hack.echo.client.handlers.rotation.PitchLimits;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public abstract class ClientPlayerEntityMixin extends AbstractClientPlayer {
    @Unique private MovementPacketEvent echo$movementPacket;

    public ClientPlayerEntityMixin(ClientLevel world, GameProfile profile) {
        super(world, profile);
    }

    @Inject(method = "sendPosition", at = @At("HEAD"), cancellable = true)
    private void beforeMovementPackets(CallbackInfo callback) {
        if (EchoClient.eventsDisabled) {
            return;
        }
        float pitch = PitchLimits.clampDegrees(getXRot());
        MovementPacketEvent.Pre event = new MovementPacketEvent.Pre(
                getX(), getY(), getZ(), onGround(), getYRot(), pitch);
        event.post();
        if (event.cancelled) {
            echo$movementPacket = null;
            callback.cancel();
        } else {
            echo$movementPacket = event;
        }
    }

    @Inject(method = "sendPosition", at = @At("RETURN"))
    private void afterMovementPackets(CallbackInfo callback) {
        if (EchoClient.eventsDisabled) {
            return;
        }
        new MovementPacketEvent.Post(getX(), getY(), getZ(), onGround(), getYRot(), getXRot()).post();
        echo$movementPacket = null;
    }

    @ModifyExpressionValue(method = "sendPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getX()D"))
    private double usePacketX(double original) {
        if (EchoClient.eventsDisabled) {
            return original;
        }
        return echo$movementPacket != null ? echo$movementPacket.getX() : original;
    }

    @ModifyExpressionValue(method = "sendPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getY()D"))
    private double usePacketY(double original) {
        if (EchoClient.eventsDisabled) {
            return original;
        }
        return echo$movementPacket != null ? echo$movementPacket.getY() : original;
    }

    @ModifyExpressionValue(method = "sendPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getZ()D"))
    private double usePacketZ(double original) {
        if (EchoClient.eventsDisabled) {
            return original;
        }
        return echo$movementPacket != null ? echo$movementPacket.getZ() : original;
    }

    @ModifyExpressionValue(method = "sendPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getYRot()F"))
    private float usePacketYaw(float original) {
        if (EchoClient.eventsDisabled) {
            return original;
        }
        return echo$movementPacket != null ? (float) echo$movementPacket.getYaw() : original;
    }

    @ModifyExpressionValue(method = "sendPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getXRot()F"))
    private float usePacketPitch(float original) {
        if (EchoClient.eventsDisabled) {
            return original;
        }
        float pitch = echo$movementPacket != null ? (float) echo$movementPacket.getPitch() : original;
        return PitchLimits.clampDegrees(pitch);
    }

    @ModifyExpressionValue(method = "sendPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;onGround()Z"))
    private boolean usePacketOnGround(boolean original) {
        if (EchoClient.eventsDisabled) {
            return original;
        }
        return echo$movementPacket != null ? echo$movementPacket.isOnGround() : original;
    }

    @ModifyExpressionValue(method = "sendPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;position()Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 usePacketPosition(Vec3 original) {
        if (EchoClient.eventsDisabled) {
            return original;
        }
        return echo$movementPacket != null
                ? new Vec3(echo$movementPacket.getX(), echo$movementPacket.getY(), echo$movementPacket.getZ())
                : original;
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    public void beforePlayerTick(CallbackInfo callback) {
        if (EchoClient.eventsDisabled) {
            return;
        }
        PlayerTickEvent event = new PlayerTickEvent();
        event.post();
        if (event.cancelled) {
            callback.cancel();
        }
    }

    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSlowDueToUsingItem()Z"))
    private boolean modifySprintBlocking(boolean original) {
        if (EchoClient.eventsDisabled) {
            return original;
        }
        MovementSpeedEvent event = new MovementSpeedEvent(1.0F, original, false, false);
        event.post();
        return !event.cancelled && event.isBlockedFromSprinting();
    }

    @ModifyExpressionValue(method = "modifyInput", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;itemUseSpeedMultiplier()F"))
    private float modifyActiveItemSpeed(float original) {
        if (EchoClient.eventsDisabled) {
            return original;
        }
        MovementSpeedEvent event = new MovementSpeedEvent(original, false, false, false);
        event.post();
        return event.cancelled ? 1.0F : event.getActiveItemSpeedMultiplier();
    }

    @ModifyExpressionValue(method = "modifyInput", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isMovingSlowly()Z"))
    private boolean modifySneakingSlowdown(boolean original) {
        if (EchoClient.eventsDisabled) {
            return original;
        }
        MovementSpeedEvent event = new MovementSpeedEvent(1.0F, false, original, false);
        event.post();
        return !event.cancelled && event.shouldSlowDown();
    }

    @Redirect(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isPassenger()Z", ordinal = 1))
    private boolean modifyMovementVehicleCheck(LocalPlayer player) {
        if (EchoClient.eventsDisabled) {
            return player.isPassenger();
        }
        if (player.isPassenger()) {
            return true;
        }
        MovementSpeedEvent event = new MovementSpeedEvent(1.0F, false, false, false);
        event.post();
        return event.hasVehicle();
    }

    @Redirect(method = "modifyInput", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isPassenger()Z"))
    private boolean modifySpeedVehicleCheck(LocalPlayer player) {
        if (EchoClient.eventsDisabled) {
            return player.isPassenger();
        }
        if (player.isPassenger()) {
            return true;
        }
        MovementSpeedEvent event = new MovementSpeedEvent(1.0F, false, false, false);
        event.post();
        return event.hasVehicle();
    }

    @Inject(method = "raycastHitResult", at = @At("RETURN"), cancellable = true)
    private void updateCrosshairTarget(float tickProgress, Entity cameraEntity, CallbackInfoReturnable<HitResult> callback) {
        if (EchoClient.eventsDisabled) {
            return;
        }
        CrosshairTargetEvent event = new CrosshairTargetEvent(callback.getReturnValue());
        event.post();
        if (event.target != callback.getReturnValue()) {
            callback.setReturnValue(event.target);
        }
    }
}
