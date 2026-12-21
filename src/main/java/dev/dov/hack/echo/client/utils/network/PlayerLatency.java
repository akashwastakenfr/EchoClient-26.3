package dev.dov.hack.echo.client.utils.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import dev.dov.hack.echo.client.MinecraftAccess;

public final class PlayerLatency {
    public PlayerLatency() { }

    
    public static int milliseconds() {
        Minecraft client = MinecraftAccess.CLIENT();
        if (client.player == null || client.getConnection() == null) {
            return 0;
        }
        PlayerInfo entry = client.getConnection().getPlayerInfo(client.player.getUUID());
        return entry == null ? 0 : entry.getLatency();
    }

    
    public static int ticks() {
        return Math.round(milliseconds() / 50.0F);
    }
}
