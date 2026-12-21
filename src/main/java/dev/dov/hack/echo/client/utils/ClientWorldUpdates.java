package dev.dov.hack.echo.client.utils;

import net.minecraft.client.multiplayer.ClientLevel;

public final class ClientWorldUpdates {
    private ClientWorldUpdates() {
    }

    public static void setFixedTime(ClientLevel world, long time) {
        world.setTimeFromServer(time, time, false);
    }
}
