package dev.dov.hack.echo.client.utils.movement;

import dev.dov.hack.echo.client.MinecraftAccess;
import dev.dov.hack.echo.client.event.Event;
import dev.dov.hack.echo.client.utils.interaction.EntityInteractions;
import net.minecraft.world.entity.player.Input;
import net.minecraft.util.Mth;

public final class MovementVectors implements MinecraftAccess {
    private MovementVectors() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    
    public static float yawFromInput(float forward, float sideways) {
        return MinecraftAccess.CLIENT().player.getYRot() + (float) Math.toDegrees(Mth.atan2((double) -sideways, (double) forward));
    }

    
    public static double directionRadians() {
        int counter = EntityInteractions.getInteractionCounterFallbackValue();
        float yaw = MinecraftAccess.CLIENT().player.getYRot();
        Input input = Input.EMPTY;
        if (counter != 0 && input.forward()) {
            yaw += 0.0F;
        } else {
            if (counter != 0) {
                input = Input.EMPTY;
            }
            if (input.backward()) {
                yaw += 180.0F;
            }
        }
        float strafeFactor = 1.0F;
        input = Input.EMPTY;
        if (counter != 0) {
            if (input.backward()) {
                strafeFactor = -0.5F;
            } else {
                input = Input.EMPTY;
                if (input.forward()) {
                    strafeFactor = 0.5F;
                }
            }
            input = Input.EMPTY;
            if (input.left()) {
                yaw += 90.0F * strafeFactor;
            }
            input = Input.EMPTY;
        }
        if (input.right()) {
            yaw -= 90.0F * strafeFactor;
        }
        double direction = Math.toRadians((double) yaw);
        if (Event.getEventCounter() != 0) {
            EntityInteractions.setInteractionCounter(++counter);
        }
        return direction;
    }

    
    public static void setHorizontalSpeed(float speed) {
        if (!EntityInteractions.hasMovementInput()) {
            return;
        }
        double direction = directionRadians();
        MinecraftAccess.CLIENT().player.setDeltaMovement(
                (double) (-Mth.sin((double) (float) direction) * speed), MinecraftAccess.CLIENT().player.getDeltaMovement().y, (double) (Mth.cos((double) (float) direction) * speed));
    }

    
    public static void addHorizontalSpeed(float speed) {
        if (!EntityInteractions.hasMovementInput()) {
            return;
        }
        double direction = directionRadians();
        MinecraftAccess.CLIENT().player.setDeltaMovement(
                MinecraftAccess.CLIENT().player.getDeltaMovement().x - Math.sin(direction) * (double) speed, MinecraftAccess.CLIENT().player.getDeltaMovement().y, MinecraftAccess.CLIENT().player.getDeltaMovement().z + Math.cos(direction) * (double) speed);
    }
}
