package dev.dov.hack.echo.client.render.bridge;

import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import dev.dov.hack.echo.client.gfx.surface.RenderTargetLease;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import org.joml.Vector4f;
import org.joml.Vector4fc;

public final class MinecraftRenderPass implements RenderTargetLease {
    private final RenderPass pass;
    private final int width;
    private final int height;

    public MinecraftRenderPass(GpuTextureView color, OptionalInt clearColor, GpuTextureView depth, OptionalDouble clearDepth) {
        width = color.getWidth(0);
        height = color.getHeight(0);
        pass = RenderSystem.getDevice().createCommandEncoder()
                .createRenderPass(() -> "Echo", color, toClearColor(clearColor), depth, clearDepth);
    }

    private static Optional<Vector4fc> toClearColor(OptionalInt clearColor) {
        if (clearColor.isEmpty()) {
            return Optional.empty();
        }
        int argb = clearColor.getAsInt();
        float a = ((argb >>> 24) & 0xFF) / 255.0F;
        float r = ((argb >>> 16) & 0xFF) / 255.0F;
        float g = ((argb >>> 8) & 0xFF) / 255.0F;
        float b = (argb & 0xFF) / 255.0F;
        return Optional.of(new Vector4f(r, g, b, a));
    }

    @Override public int width() { return width; }
    @Override public int height() { return height; }

    
    @Override public boolean isYFlipped() { return true; }

    @Override public void close() { pass.close(); }
}
