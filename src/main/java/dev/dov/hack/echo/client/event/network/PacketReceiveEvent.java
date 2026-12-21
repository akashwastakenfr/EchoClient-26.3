package dev.dov.hack.echo.client.event.network;

import dev.dov.hack.echo.client.event.Event;
import net.minecraft.network.protocol.Packet;

public class PacketReceiveEvent extends Event {
    private Packet<?> packet;

    
    public PacketReceiveEvent(Packet<?> packet) {
        this.packet = packet;
    }

    
    public Packet<?> getPacket() {
        return packet;
    }
}
