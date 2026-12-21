package dev.dov.hack.echo.client.utils.network;

import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.phys.Vec3;

public final class VelocityPackets {
    private VelocityPackets() { }

    
    public static int entityId(ClientboundSetEntityMotionPacket packet) {
        return packet.id();
    }

    
    public static Vec3 velocity(ClientboundSetEntityMotionPacket packet) {
        return packet.movement();
    }
}
