package dev.dov.hack.echo.client.gui;

import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.MinecraftAccess;
import dev.dov.hack.echo.client.settings.Setting;
import net.minecraft.client.Minecraft;

public class ScreenManager implements MinecraftAccess {
    
    public static Setting focusedSetting = null;

    private DashboardScreen dashboardScreen;

    
    public void initialize() {
        dashboardScreen = new DashboardScreen();
    }

    
    public void open() {
        EchoClient.LOGGER.info("[ECHOTRACE] screenManager.open()");
        if (EchoClient.eventsDisabled) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (client == null) {
            return;
        }
        if (dashboardScreen == null) {
            dashboardScreen = new DashboardScreen();
        }
        if (!EchoClient.ensureRenderResources()) {
            return;
        }
        client.gui.setScreen(dashboardScreen);
    }

    
    public boolean isOpen() {
        Minecraft client = Minecraft.getInstance();
        return client != null && dashboardScreen != null && client.gui.screen() == dashboardScreen;
    }

    
    public void close() {
        focusedSetting = null;
        Minecraft client = Minecraft.getInstance();
        if (client != null) {
            client.gui.setScreen(null);
        }
    }

    
    public void destroy() {
        close();
        dashboardScreen = null;
    }
}
