package dev.dov.hack.echo.client.utils.movement;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class PlayerEyePositions {
    private PlayerEyePositions() {}
    public static Vec3 loweredEyePosition(Player player) {
        return new Vec3(player.getX(), player.getEyeY() - 0.1, player.getZ());
    }
}
