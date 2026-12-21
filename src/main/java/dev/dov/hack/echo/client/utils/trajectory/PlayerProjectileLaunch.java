package dev.dov.hack.echo.client.utils.trajectory;

import dev.dov.hack.echo.client.EchoClient;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class PlayerProjectileLaunch {
    private PlayerProjectileLaunch() {}

    public static Vec3 direction(Player player, float pitchOffset) {
        float yaw = player.getYRot();
        float pitch = player.getXRot();
        if (player == Minecraft.getInstance().player
                && EchoClient.handlerManager.getRotationManager().isSilentRotationActive()) {
            yaw = EchoClient.handlerManager.getRotationManager().effectiveRotation().yaw();
            pitch = EchoClient.handlerManager.getRotationManager().effectiveRotation().pitch();
        }
        return Vec3.directionFromRotation(pitch + pitchOffset, yaw).normalize();
    }

    public static Vec3 inheritedMotion(Player player) {
        Vec3 displacement = player.position().subtract(player.xo, player.yo, player.zo);
        if (displacement.lengthSqr() - 4.0E-8 <= 0.0) {
            return Vec3.ZERO;
        }
        return player.onGround() ? new Vec3(displacement.x, 0.0, displacement.z) : displacement;
    }
}
