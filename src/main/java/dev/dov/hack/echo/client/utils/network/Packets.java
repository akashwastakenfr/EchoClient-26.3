package dev.dov.hack.echo.client.utils.network;

import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.Packet;
import dev.dov.hack.echo.client.MinecraftAccess;

public final class Packets implements MinecraftAccess {
    private static final double RELATIVE_COORDINATE_SCALE = 4096.0;

    
    public Packets() { }

    
    public static void send(Packet<?> packet) {
        Minecraft client = MinecraftAccess.CLIENT();
        if (client.getConnection() == null) {
            return;
        }
        client.getConnection().send(packet);
    }

    
    public static double applyRelativeDelta(double coordinate, long delta) {
        return delta == 0L ? coordinate
                : (Math.round(coordinate * RELATIVE_COORDINATE_SCALE) + delta) / RELATIVE_COORDINATE_SCALE;
    }
}
