package dev.dov.hack.echo.client.gfx;

import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;

public final class FramebufferOperations {
    private FramebufferOperations() {
    }

    
    public static RenderTarget create(String name, int width, int height, boolean useDepth) {
        return new TextureTarget(name, width, height, useDepth);
    }

    
    public static void clear(CommandEncoder encoder, RenderTarget framebuffer) {
        encoder.clearColorAndDepthTextures(
                framebuffer.getColorTexture(), 0, framebuffer.getDepthTexture(), 1.0);
    }

    
    public static void blitColor(RenderTarget source, RenderTarget destination) {
        source.drawBlit(destination.getColorTextureView());
    }
}
