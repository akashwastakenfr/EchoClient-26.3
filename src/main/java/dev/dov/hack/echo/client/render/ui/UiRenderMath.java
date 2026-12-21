package dev.dov.hack.echo.client.render.ui;

import net.minecraft.util.ARGB;
import org.joml.Vector4i;

public final class UiRenderMath {
    private UiRenderMath() {
    }

    
    public static int textShadowColor(int argb) {
        return ARGB.color(
                ARGB.alpha(argb), Math.round(ARGB.red(argb) * 0.25F), Math.round(ARGB.green(argb) * 0.25F), Math.round(ARGB.blue(argb) * 0.25F));
    }

    
    public static Vector4i scissorPixels(float x, float y, float width, float height) {
        float scale = 2.0F;
        int left = (int) Math.floor(x * scale);
        int top = (int) Math.floor(y * scale);
        int right = (int) Math.ceil((x + width) * scale);
        int bottom = (int) Math.ceil((y + height) * scale);
        return new Vector4i(left, top, right - left, bottom - top);
    }

    
    public static Vector4i intersectScissors(Vector4i first, Vector4i second) {
        int firstRight = first.x + first.z;
        int firstBottom = first.y + first.w;
        int secondRight = second.x + second.z;
        int secondBottom = second.y + second.w;
        int left = Math.max(first.x, second.x);
        int top = Math.max(first.y, second.y);
        int right = Math.min(firstRight, secondRight);
        int bottom = Math.min(firstBottom, secondBottom);
        return new Vector4i(left, top, Math.max(0, right - left), Math.max(0, bottom - top));
    }
}
