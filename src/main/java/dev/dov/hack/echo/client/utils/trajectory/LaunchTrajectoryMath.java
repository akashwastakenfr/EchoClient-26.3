package dev.dov.hack.echo.client.utils.trajectory;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class LaunchTrajectoryMath {
    private LaunchTrajectoryMath() {
    }

    
    public static Vec3 direction(float yaw, float pitch) {
        float x = -Mth.sin(yaw * (float) (Math.PI / 180.0))
                * Mth.cos(pitch * (float) (Math.PI / 180.0));
        float y = -Mth.sin(pitch * (float) (Math.PI / 180.0));
        float z = Mth.cos(yaw * (float) (Math.PI / 180.0))
                * Mth.cos(pitch * (float) (Math.PI / 180.0));
        return new Vec3(x, y, z).normalize();
    }

    
    public static double reachResidual(double[] segmentStart, double[] segmentEnd, double fraction, Vec3 launchPosition, Vec3 inheritedVelocity, int ticks) {
        double x = segmentStart[0] + (segmentEnd[0] - segmentStart[0]) * fraction
                - launchPosition.x - inheritedVelocity.x * ticks;
        double y = segmentStart[1] + (segmentEnd[1] - segmentStart[1]) * fraction
                - launchPosition.y - inheritedVelocity.y * ticks;
        double z = segmentStart[2] + (segmentEnd[2] - segmentStart[2]) * fraction
                - launchPosition.z - inheritedVelocity.z * ticks;
        return Math.sqrt(x * x + y * y + z * z) - 1.5 * ticks;
    }
}
