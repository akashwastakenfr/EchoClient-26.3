package dev.dov.hack.echo.client.utils.inventory;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.world.inventory.Slot;

public final class InventorySlotGeometry {
    private InventorySlotGeometry() {
    }

    public static double[] centerInWindow(Slot slot, int screenLeft, int screenTop, Window window) {
        double centerX = screenLeft + slot.x + 8.0;
        double centerY = screenTop + slot.y + 8.0;
        double windowX = centerX * window.getWidth() / window.getGuiScaledWidth();
        double windowY = centerY * window.getHeight() / window.getGuiScaledHeight();
        return new double[] {windowX, windowY};
    }
}
