package dev.dov.hack.echo.client.render.bridge;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.api.textures.TextureFormat;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.CachedOrthoProjectionMatrixBuffer;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import com.mojang.blaze3d.vertex.PoseStack;

public final class MinecraftItemAtlasSurface {
    public static final int SIZE = 2048;

    private final PoseStack matrices;
    private final CachedOrthoProjectionMatrixBuffer projection;
    private GpuTexture color;
    private GpuTextureView colorView;
    private GpuTexture depth;
    private GpuTextureView depthView;

    public MinecraftItemAtlasSurface() {
        this(new PoseStack(), new CachedOrthoProjectionMatrixBuffer("echo items", -1000.0F, 1000.0F, true));
    }

    MinecraftItemAtlasSurface(PoseStack matrices, CachedOrthoProjectionMatrixBuffer projection) {
        this.matrices = matrices;
        this.projection = projection;
    }

    
    public void allocate() {
        allocate(RenderSystem.getDevice());
    }

    void allocate(GpuDevice device) {
        color = device.createTexture("echo items atlas", 12, TextureFormat.RGBA8, SIZE, SIZE, 1, 1);
        colorView = device.createTextureView(color);
        depth = device.createTexture("echo items atlas depth", 8, TextureFormat.DEPTH32, SIZE, SIZE, 1, 1);
        depthView = device.createTextureView(depth);
        device.createCommandEncoder().clearColorAndDepthTextures(color, 0, depth, 1.0);
    }

    public GpuTextureView colorView() {
        return colorView;
    }

    public boolean hasColorTexture() {
        return color != null;
    }

    
    public void renderTile(TrackingItemStackRenderState state, int x, int y, int tileSize, boolean clearExisting) {
        int bottom = y + tileSize;
        if (clearExisting) {
            RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(
                    color, 0, depth, 1.0, x, SIZE - bottom, tileSize, tileSize);
        }
        matrices.pushPose();
        matrices.translate(x + tileSize / 2.0F, y + tileSize / 2.0F, 0.0F);
        matrices.scale(tileSize, -tileSize, tileSize);
        RenderSystem.outputColorTextureOverride = colorView;
        RenderSystem.outputDepthTextureOverride = depthView;
        RenderSystem.setProjectionMatrix(projection.set(SIZE, SIZE), ProjectionType.ORTHOGRAPHIC);
        RenderSystem.enableScissorForRenderTypeDraws(x, SIZE - bottom, tileSize, tileSize);
        Minecraft client = Minecraft.getInstance();
        client.gameRenderer.getLighting().setupFor(
                state.usesBlockLight() ? Lighting.Type.ITEMS_3D : Lighting.Type.ITEMS_FLAT);
        state.render(matrices, client.gameRenderer.getSubmitNodeStorage(), 15728880, OverlayTexture.NO_OVERLAY, 0);
        client.gameRenderer.getFeatureRenderDispatcher().renderAllFeatures();
        client.gameRenderer.renderBuffers().bufferSource().draw();
        RenderSystem.disableScissorForRenderTypeDraws();
        RenderSystem.outputColorTextureOverride = null;
        RenderSystem.outputDepthTextureOverride = null;
        matrices.popPose();
    }

    
    public void releaseTextures() {
        if (color == null) {
            return;
        }
        colorView.close();
        color.close();
        depthView.close();
        depth.close();
        color = null;
        colorView = null;
        depth = null;
        depthView = null;
    }
}
