package dev.dov.hack.echo.client.gfx;

import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.modules.impl.render.HandChams;
import dev.dov.hack.echo.client.render.texture.TexturePasses;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.pipeline.RenderTarget;

public class HandChamsRenderer {
    private static final int CAPTURE_OUTLINE_COLOR = -1;
    private static final String FRAMEBUFFER_NAME = "echo_hand_chams";

    private static boolean capturing;
    private static boolean flushingOutlines;
    private static boolean hasCapturedOutlines;
    private static RenderTarget framebuffer;

    
    public HandChamsRenderer() {
    }

    public static void beginCapture() {
        capturing = findEnabledFeature() != null;
    }

    public static void endCapture() {
        capturing = false;
    }

    
    public static boolean isFlushingOutlines() {
        return flushingOutlines;
    }

    public static RenderTarget getFramebuffer() {
        return framebuffer;
    }

    public static int overrideOutlineColor(int outlineColor) {
        if (capturing && outlineColor == 0) {
            hasCapturedOutlines = true;
            return CAPTURE_OUTLINE_COLOR;
        }
        return outlineColor;
    }

    public static void flushCapturedOutlines() {
        if (!hasCapturedOutlines) {
            return;
        }
        hasCapturedOutlines = false;
        Minecraft client = Minecraft.getInstance();
        RenderTarget mainFramebuffer = client.gameRenderer.mainRenderTarget();
        ensureFramebuffer(mainFramebuffer.width, mainFramebuffer.height);

        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        FramebufferOperations.clear(encoder, framebuffer);
        flushingOutlines = true;
        try {
            // 26.3: outlines are now submitted through the feature render pipeline; there is no outline BufferSource.
        } finally {
            flushingOutlines = false;
        }

        HandChams material = findEnabledFeature();
        if (material != null) {
            TexturePasses.applyMaterial(material, framebuffer);
        }
        FramebufferOperations.blitColor(framebuffer, Minecraft.getInstance().gameRenderer.mainRenderTarget());
    }

    public static void reset() {
        capturing = false;
        hasCapturedOutlines = false;
        if (framebuffer != null) {
            framebuffer.destroyBuffers();
            framebuffer = null;
        }
        TexturePasses.releaseResources();
    }

    private static void ensureFramebuffer(int width, int height) {
        if (framebuffer == null) {
            framebuffer = FramebufferOperations.create(FRAMEBUFFER_NAME, width, height, true);
        } else if (framebuffer.width != width || framebuffer.height != height) {
            framebuffer.resize(width, height);
        }
    }

    private static HandChams findEnabledFeature() {
        if (EchoClient.eventsDisabled || EchoClient.ModuleManager == null) {
            return null;
        }
        HandChams Module = (HandChams) EchoClient.ModuleManager.findFeature(HandChams.class);
        return Module != null && Module.isEnabled() ? Module : null;
    }
}
