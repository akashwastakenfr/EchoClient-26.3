package dev.dov.hack.echo.client.render;

import dev.dov.hack.echo.client.gfx.device.RenderDevice;
import dev.dov.hack.echo.client.gfx.texture.Texture;
import dev.dov.hack.echo.client.render.bridge.GlTextureBridge;

import dev.dov.hack.echo.client.render.bridge.GlFramebufferBridge;
import dev.dov.hack.echo.client.render.bridge.GlFramebufferOperations;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.mixin.accessor.GameRendererAccessor;
import dev.dov.hack.echo.client.gfx.texture.TextureView;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.renderer.PostChain;
import com.mojang.blaze3d.pipeline.TextureTarget;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.resources.Identifier;

public final class FramebufferBlur implements AutoCloseable {
    private static final Identifier EFFECT = Identifier.withDefaultNamespace("blur");
    private static final String FRAMEBUFFER_NAME = "echo_screen_frame";

    private RenderTarget framebuffer;
    private TextureView colorTexture;
    private TextureView depthTexture;
    private boolean active;
    private GpuTextureView importedColorAttachment;

    public void captureMainFramebuffer() {
        RenderTarget main = Minecraft.getInstance().gameRenderer.mainRenderTarget();
        if (framebuffer == null) {
            framebuffer = new TextureTarget(FRAMEBUFFER_NAME, main.width, main.height,
                    main.getColorTexture().getFormat(), main.getDepthTexture().getFormat());
        } else if (framebuffer.width != main.width || framebuffer.height != main.height) {
            framebuffer.resize(main.width, main.height);
        }
        RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(
                main.getColorTexture(), framebuffer.getColorTexture(), 0, 0, 0, 0, 0, main.width, main.height);

        if (framebuffer.getColorTextureView() != importedColorAttachment) {
            importedColorAttachment = framebuffer.getColorTextureView();
            colorTexture = GlTextureBridge.importColor(EchoClient.renderDevice, importedColorAttachment);
            depthTexture = GlTextureBridge.importView(EchoClient.renderDevice, framebuffer.getDepthTextureView(), EchoClient.renderDevice.depthFormat());
        }
        active = true;
    }

    public void applyBlur() {
        PostChain effect = Minecraft.getInstance().getShaderManager()
                .getPostChain(EFFECT, LevelTargetBundle.MAIN_TARGETS);
        if (effect == null) {
            return;
        }
        effect.process(framebuffer, ((GameRendererAccessor) Minecraft.getInstance().gameRenderer).getPool());
    }

    public void resetFrame() {
        active = false;
    }

    @Override
    public void close() {
        if (framebuffer != null) {
            framebuffer.destroyBuffers();
        }
    }

    public RenderTarget framebuffer() { return framebuffer; }
    public TextureView colorTexture() { return colorTexture; }
    public TextureView depthTexture() { return depthTexture; }
    public boolean isActive() { return active; }
}
