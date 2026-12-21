package dev.dov.hack.echo.client.render.bridge;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class DrawContextAdapter {
    private final GuiGraphics context;

    private DrawContextAdapter(GuiGraphics context) {
        this.context = context;
    }

    public static DrawContextAdapter wrap(GuiGraphics context) {
        return context == null ? null : new DrawContextAdapter(context);
    }

    public int width() { return context.getScaledWindowWidth(); }
    public int height() { return context.getScaledWindowHeight(); }
    public void pushMatrix() { context.getMatrices().pushMatrix(); }
    public void popMatrix() { context.getMatrices().popMatrix(); }

    public void translate(float x, float y) {
        context.getMatrices().translate(x, y);
    }

    public void drawItem(ItemStack stack, int x, int y) {
        context.drawItem(stack, x, y);
    }

    public void drawStackOverlay(Font textRenderer, ItemStack stack, int x, int y) {
        context.drawStackOverlay(textRenderer, stack, x, y);
    }

    public void drawText(Font textRenderer, Component text, int x, int y, int color, boolean shadow) {
        context.drawText(textRenderer, text, x, y, color, shadow);
    }

    public void addEntity(EntityRenderState state, float scale, Vector3f translation, Quaternionf rotation, Quaternionf overrideCameraAngle, int x1, int y1, int x2, int y2) {
        context.addEntity(state, scale, translation, rotation, overrideCameraAngle, x1, y1, x2, y2);
    }
}
