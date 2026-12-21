package dev.dov.hack.echo.client.utils.trajectory;

import net.minecraft.world.phys.Vec3;

public record ProjectileState(Vec3 position, Vec3 velocity, boolean exactVelocity) {
}
