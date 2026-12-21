package dev.dov.hack.echo.client.keyboard;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import org.lwjgl.glfw.GLFW;

public final class CursorControls {
    private CursorControls() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static void showCursor(Window window, double x, double y) {
        InputConstants.releaseMouse(window, x, y);
    }
}
