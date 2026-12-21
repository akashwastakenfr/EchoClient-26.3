package dev.dov.hack.echo.client.utils.trajectory;

import dev.dov.hack.echo.client.EchoClient;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class ThrownProjectileTrajectories {
    private static final float PITCH_OFFSET = -20.0F;
    private static final double LAUNCH_SPEED = 0.5;
    private static final double EYE_ORIGIN_OFFSET = 0.1;
    private static final double MOVEMENT_EPSILON_SQUARED = 4.0E-8;
    private static final int MAX_STEPS = 80;

    private ThrownProjectileTrajectories() {}

    
    public static List<Vec3> fromPlayer(Player player, float tickDelta) {
        if (player == null || Minecraft.getInstance().level == null) {
            return Collections.emptyList();
        }
        Vec3 position = new Vec3(player.getX(), player.getEyeY() - EYE_ORIGIN_OFFSET, player.getZ());
        Vec3 velocity = launchDirection(player, PITCH_OFFSET).multiply(LAUNCH_SPEED)
                .add(inheritedMovement(player));
        ThrownProjectileSimulation simulation = new ThrownProjectileSimulation(position, velocity, player);
        return TrajectorySteps.collect(MAX_STEPS, simulation::getPosition, simulation::isStopped, simulation::step);
    }

    public static List<Vec3> fromState(Vec3 position, Vec3 velocity) {
        if (position == null || velocity == null || Minecraft.getInstance().level == null) {
            return Collections.emptyList();
        }
        ThrownProjectileSimulation simulation = new ThrownProjectileSimulation(position, velocity, null);
        return TrajectorySteps.collect(MAX_STEPS, simulation::getPosition, simulation::isStopped, simulation::step);
    }

    public static List<Vec3> fromEntity(Entity entity) {
        if (entity == null || Minecraft.getInstance().level == null) {
            return Collections.emptyList();
        }
        ThrownProjectileSimulation simulation = new ThrownProjectileSimulation(entity.position(), entity.getDeltaMovement(), entity);
        return TrajectorySteps.collect(MAX_STEPS, simulation::getPosition, simulation::isStopped, simulation::step);
    }

    
    private static Vec3 launchDirection(Player player, float pitchOffset) {
        float yaw = player.getYRot();
        float pitch = player.getXRot();
        if (player == Minecraft.getInstance().player
                && EchoClient.handlerManager.getRotationManager().isSilentRotationActive()) {
            yaw = EchoClient.handlerManager.getRotationManager().effectiveRotation().yaw();
            pitch = EchoClient.handlerManager.getRotationManager().effectiveRotation().pitch();
        }
        return Vec3.directionFromRotation(pitch + pitchOffset, yaw).normalize();
    }

    private static Vec3 inheritedMovement(Player player) {
        Vec3 movement = player.position().subtract(player.xo, player.yo, player.zo);
        if (movement.lengthSqr() <= MOVEMENT_EPSILON_SQUARED) {
            return Vec3.ZERO;
        }
        return player.onGround() ? new Vec3(movement.x, 0.0, movement.z) : movement;
    }
}
