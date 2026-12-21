package dev.dov.hack.echo.client.utils.simulation;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.multiplayer.ClientLevel;

public abstract class ClientPlayerCopy extends RemotePlayer {
    protected ClientPlayerCopy(ClientLevel world, GameProfile profile) {
        super(world, profile);
    }

    protected final void refreshWaterState() {
        this.updateFluidInteraction();
    }
}
