package dev.dov.hack.echo.client.render.bridge;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.util.Optional;
import java.util.OptionalDouble;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4fStack;
import org.joml.Vector4f;

public final class MinecraftItemAtlasSurface {
    public static final int SIZE = 2048;

    private final PoseStack matrices;
    private final ProjectionMatrixBuffer projection;
    private final Projection projectionState = new Projection();
    private final SubmitNodeStorage submitStorage = new SubmitNodeStorage();
    private final Vector4f clearColor = new Vector4f(0.0F, 0.0F, 0.0F, 0.0F);
    private GpuTexture color;
    private GpuTextureView colorView;
    private GpuTexture depth;
    private GpuTextureView depthView;

    public MinecraftItemAtlasSurface() {
        this(new PoseStack(), new ProjectionMatrixBuffer("echo items"));
    }

    MinecraftItemAtlasSurface(PoseStack matrices, ProjectionMatrixBuffer projection) {
        this.matrices = matrices;
        this.projection = projection;
    }

    
    public void allocate() {
        allocate(RenderSystem.getDevice());
    }

    void allocate(GpuDevice device) {
        color = device.createTexture("echo items atlas", 12, GpuFormat.RGBA8_UNORM, SIZE, SIZE, 1, 1);
        colorView = device.createTextureView(color);
        depth = device.createTexture("echo items atlas depth", 8, GpuFormat.D32_FLOAT, SIZE, SIZE, 1, 1);
        depthView = device.createTextureView(depth);
        device.createCommandEncoder().clearColorAndDepthTextures(color, clearColor, depth, 1.0);
    }

    public GpuTextureView colorView() {
        return colorView;
    }

    public boolean hasColorTexture() {
        return color != null;
    }

    
    public void renderTile(TrackingItemStackRenderState state, int x, int y, int tileSize, boolean clearExisting) {
        int bottom = y + tileSize;
        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        if (clearExisting) {
            encoder.clearColorAndDepthTextures(
                    color, clearColor, depth, 1.0, x, SIZE - bottom, tileSize, tileSize, 0);
        }
        Minecraft client = Minecraft.getInstance();
        Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.pushMatrix();
        RenderSystem.backupProjectionMatrix();
        matrices.pushPose();
        try {
            matrices.translate(x + tileSize / 2.0F, y + tileSize / 2.0F, 0.0F);
            matrices.scale(tileSize, -tileSize, tileSize);
            projectionState.setupOrtho(-1000.0F, 1000.0F, SIZE, SIZE, true);
            RenderSystem.setProjectionMatrix(projection.getBuffer(projectionState), ProjectionType.ORTHOGRAPHIC);
            client.gameRenderer.lighting().setupFor(
                    state.usesBlockLight() ? Lighting.Entry.ITEMS_3D : Lighting.Entry.ITEMS_FLAT);
            state.submit(matrices, submitStorage, 15728880, OverlayTexture.NO_OVERLAY, 0);
            FeatureRenderDispatcher.PreparedFrame frame =
                    client.gameRenderer.featureRenderDispatcher().prepareFrame(submitStorage);
            try (RenderPass pass = encoder.createRenderPass(() -> "echo items", colorView,
                    Optional.empty(), depthView, OptionalDouble.empty())) {
                pass.enableScissor(x, SIZE - bottom, tileSize, tileSize);
                RenderSystem.bindDefaultUniforms(pass);
                FeatureRenderDispatcher.renderAllFeatures(pass, frame);
            } finally {
                frame.close();
            }
        } finally {
            matrices.popPose();
            RenderSystem.restoreProjectionMatrix();
            modelViewStack.popMatrix();
        }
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
