package dev.dov.hack.echo.client.gfx;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import org.joml.Vector4f;

public final class FramebufferOperations {
    private static final Vector4f CLEAR_COLOR = new Vector4f(0.0F, 0.0F, 0.0F, 0.0F);
    private FramebufferOperations() {
    }

    
    public static RenderTarget create(String name, int width, int height, boolean useDepth) {
        return new TextureTarget(name, width, height, GpuFormat.RGBA8_UNORM, useDepth ? GpuFormat.D32_FLOAT : null);
    }

    
    public static void clear(CommandEncoder encoder, RenderTarget framebuffer) {
        encoder.clearColorAndDepthTextures(
                framebuffer.getColorTexture(), CLEAR_COLOR, framebuffer.getDepthTexture(), 1.0);
    }

    
    public static void blitColor(RenderTarget source, RenderTarget destination) {
        source.blitAndBlendToTexture(destination.getColorTextureView(), destination.getDepthTextureView());
    }
}
