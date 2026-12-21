package dev.dov.hack.echo.client.utils.simulation;

import net.minecraft.world.phys.Vec3;

public record FallSample(int tick, Vec3 eyePosition, boolean onGround, boolean gliding, double fallDistance) {
    public boolean isFalling() {
        return !onGround && !gliding;
    }
}
