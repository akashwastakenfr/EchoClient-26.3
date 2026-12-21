package dev.dov.hack.echo.client.render.ui;

import net.minecraft.client.Minecraft;

public final class GuiDimensions {
    public static final double SCALE = 2.0;

    private GuiDimensions() {}

    public static int width() {
        return (int) Math.ceil(Minecraft.getInstance().getWindow().getWidth() / SCALE);
    }

    public static int height() {
        return (int) Math.ceil(Minecraft.getInstance().getWindow().getHeight() / SCALE);
    }
}
