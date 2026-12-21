package dev.dov.hack.echo.client;
import dev.dov.hack.echo.client.platform.Platform;

import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;

public interface MinecraftAccess {
    static Minecraft CLIENT() {
        return Minecraft.getInstance();
    }

    
    static void setTickSpeed(float multiplier) {
        Minecraft client = Minecraft.getInstance();
        if (client == null) {
            return;
        }
        DeltaTracker counter = client.getDeltaTracker();
        if (counter instanceof Platform.TickControl control) {
            control.setTickSpeedMultiplier(multiplier);
        }
    }
}
