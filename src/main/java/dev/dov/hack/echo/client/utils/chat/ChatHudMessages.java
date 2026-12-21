package dev.dov.hack.echo.client.utils.chat;

import dev.dov.hack.echo.client.MinecraftAccess;
import net.minecraft.network.chat.Component;

public final class ChatHudMessages implements MinecraftAccess {
    private ChatHudMessages() {
    }

    public static void addMessage(Component message) {
        if (CLIENT.gui == null) {
            return;
        }
        CLIENT.gui.hud.getChat().addClientSystemMessage(message);
    }
}
