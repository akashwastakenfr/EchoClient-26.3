package dev.dov.hack.echo.client.render.world;

import dev.jadyen.hack.echo.natives.NativeCapabilities;
import dev.dov.hack.echo.client.render.ui.UiRenderer;

import dev.dov.hack.echo.client.render.batch.BoxBatch;
import dev.dov.hack.echo.client.render.batch.LineBatch;
import dev.dov.hack.echo.client.render.batch.TracerBatch;
import dev.dov.hack.echo.client.render.batch.ParticleBatch;
import dev.dov.hack.echo.client.render.batch.VoxelBatch;
import dev.dov.hack.echo.client.render.batch.RenderBatch;
import dev.dov.hack.echo.client.render.batch.MultiTextureEffectBatch;
import dev.dov.hack.echo.client.render.batch.MinecraftTextBatch;
import dev.dov.hack.echo.client.render.world.DepthTestedWorldGeometry;
import dev.dov.hack.echo.client.render.world.OverlayWorldGeometry;
import dev.dov.hack.echo.client.render.texture.TexturePasses;
import dev.dov.hack.echo.client.render.texture.ItemTextureCache;
import dev.dov.hack.echo.client.render.bridge.GlTextureBridge;
import dev.dov.hack.echo.client.render.bridge.MinecraftRenderPass;
import dev.dov.hack.echo.client.render.bridge.MinecraftRenderState;
import dev.dov.hack.echo.client.render.ui.GuiDimensions;
import dev.dov.hack.echo.client.render.ui.GuiProjection;
import dev.dov.hack.echo.client.render.NativeMemoryWrites;
import dev.dov.hack.echo.client.render.FramebufferBlur;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.gfx.EffectBatch;
import dev.dov.hack.echo.client.gfx.IndexedTextureEffectBatch;
import dev.dov.hack.echo.client.gui.ClientScreen;
import dev.dov.hack.echo.client.gfx.buffer.Buffer;
import dev.dov.hack.echo.client.gfx.buffer.BufferInfo;
import dev.dov.hack.echo.client.gfx.command.CommandEncoder;
import dev.dov.hack.echo.client.gfx.command.RenderPass;
import dev.dov.hack.echo.client.gfx.device.RenderDevice;
import dev.dov.hack.echo.client.gfx.texture.Texture;
import dev.dov.hack.echo.client.gfx.texture.TextureInfo.TextureAccess;
import dev.dov.hack.echo.client.gfx.texture.TextureInfo.TextureFormat;
import dev.dov.hack.echo.client.gfx.texture.TextureInfo;
import dev.dov.hack.echo.client.gfx.texture.TextureInfo.TextureLayout;
import dev.dov.hack.echo.client.gfx.texture.TextureView;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class WorldRenderContext {
    private static final int UNIFORM_USAGE = 2;
    private static final long CAMERA_UNIFORM_BYTES = 160;
    private static final long COMPOSITION_UNIFORM_BYTES = 64;
    private static final int COLOR_TEXTURE_USAGE = 9;

    
    public Vec3 cameraPosition = Vec3.ZERO;
    
    public Matrix4f viewProjectionMatrix;

    private final DepthTestedWorldGeometry depthTestedGeometry;
    private final OverlayWorldGeometry overlayGeometry;
    private final RenderDevice device;
    private final Buffer cameraUniforms;
    private final Buffer compositionUniforms;
    private final EffectBatch worldComposite;
    private final EffectBatch backgroundComposite;
    private Texture worldColorTexture;
    private GpuTextureView minecraftColorSource;
    private TextureView minecraftColorView;

    public WorldRenderContext(RenderDevice device) {
        this.device = device;
        cameraUniforms = device.createBuffer(BufferInfo.builder().usage(UNIFORM_USAGE)
                .size(CAMERA_UNIFORM_BYTES).mapped(true).dynamic(true).build());
        depthTestedGeometry = new DepthTestedWorldGeometry(device, cameraUniforms);
        overlayGeometry = new OverlayWorldGeometry(device, cameraUniforms);
        compositionUniforms = device.createBuffer(BufferInfo.builder().usage(UNIFORM_USAGE)
                .size(COMPOSITION_UNIFORM_BYTES).dynamic(true).mapped(true).build());
        worldComposite = device.NativeCapabilities().sampledImageArrays()
                ? new MultiTextureEffectBatch(device, compositionUniforms, false, false, true)
                : new IndexedTextureEffectBatch(device, compositionUniforms, false, false, true);
        backgroundComposite = device.NativeCapabilities().sampledImageArrays()
                ? new MultiTextureEffectBatch(device, compositionUniforms, true, false, false)
                : new IndexedTextureEffectBatch(device, compositionUniforms, true, false, false);
        allocateWorldColor();
    }

    private void allocateWorldColor() {
        RenderTarget framebuffer = MinecraftRenderState.getFramebuffer(Minecraft.getInstance());
        worldColorTexture = device.createTexture(TextureInfo.builder()
                .width(framebuffer.width).height(framebuffer.height)
                .format(TextureFormat.BGRA8Unorm).usage(COLOR_TEXTURE_USAGE).build());
        worldColorTexture.views[0].yFlipped = GlTextureBridge.isYFlipped();
    }

    
    public void setMatrices(Matrix4f view, Matrix4f projection) {
        Camera camera = MinecraftRenderState.getCamera(Minecraft.getInstance());
        cameraPosition = camera.position();
        viewProjectionMatrix = new Matrix4f(projection).mul(view);
        long address = cameraUniforms.mappedAddress();
        NativeMemoryWrites.putMatrix4f(address, view);
        NativeMemoryWrites.putMatrix4f(address + 64L, projection);
        NativeMemoryWrites.putFloat3(address + 128L, (float) cameraPosition.x, (float) cameraPosition.y, (float) cameraPosition.z);
        RenderTarget framebuffer = MinecraftRenderState.getFramebuffer(Minecraft.getInstance());
        NativeMemoryWrites.putFloat2(address + 144L, framebuffer.width, framebuffer.height);
    }

    
    public void beginFrame() {
        RenderTarget framebuffer = MinecraftRenderState.getFramebuffer(Minecraft.getInstance());
        if (worldColorTexture.width != framebuffer.width
                || worldColorTexture.height != framebuffer.height) {
            device.release(worldColorTexture);
            allocateWorldColor();
        }
        long address = compositionUniforms.mappedAddress();
        Matrix4f projection = GlTextureBridge.isYFlipped()
                ? new Matrix4f().ortho(0.0F, GuiDimensions.width(), 0.0F, GuiDimensions.height(), -1000.0F, 1000.0F, device.isVulkan())
                : GuiProjection.create(device);
        NativeMemoryWrites.putMatrix4f(address, projection);
        depthTestedGeometry.beginFrame();
        overlayGeometry.beginFrame();
        worldComposite.reset();
        backgroundComposite.reset();
    }

    
    public void flush() {
        boolean depthContent = depthTestedGeometry.hasContent();
        boolean overlayContent = overlayGeometry.hasContent();
        boolean worldContent = depthContent || overlayContent;
        if (worldContent) {
            // The depth-tested pass clears the shared target, so it must run
            // whenever either group has content; its draws self-skip when empty.
            depthTestedGeometry.renderTo(worldColorTexture.views[0]);
            if (overlayContent) {
                overlayGeometry.renderTo(worldColorTexture.views[0]);
            }
        }
        CommandEncoder commands = EchoClient.commandEncoder;
        UiRenderer renderer = EchoClient.uiRenderer;
        if (renderer != null
                && !(MinecraftRenderState.getScreen() instanceof ClientScreen)
                && (renderer.backdropTexture == null || renderer.backdropConsumed)) {
            // Only recompute the glass-panel backdrop chain when something actually
            // sampled it last frame (in-world HUD panels) or it has never been built;
            // a ClientScreen refreshes it in prepareHudPass instead.
            renderer.updateBackdrop(commands);
        }
        if (renderer != null) {
            renderer.backdropConsumed = false;
        }
        if (!worldContent) {
            // Both world geometry groups were empty: worldColorTexture keeps last
            // frame's (stale) content, which nothing composites, and the next frame
            // with content clears it in its depth-tested pass. Skipping the
            // composite here avoids a full-screen copy for a transparent no-op.
            return;
        }
        commands.transitionTexture(worldColorTexture.views[0], 2, TextureAccess.SAMPLED, TextureLayout.SHADER_READ_ONLY);
        worldComposite.draw(worldColorTexture.views[0], 0.0F, 0.0F, GuiDimensions.width(), GuiDimensions.height(), 0.0F, 1.0F, 0.0F);
        if (EchoClient.externalRendererActive) {
            return;
        }
        beginTarget(commands, mainColorTexture(), OptionalInt.empty());
    }

    
    public void beginTarget(CommandEncoder commands, TextureView target, OptionalInt clearColor) {
        worldComposite.prepare(commands);
        commands.transitionTexture(target, 2, TextureAccess.COLOR_ATTACHMENT, TextureLayout.COLOR_ATTACHMENT);
        RenderPass pass = commands.beginRenderPass(target, clearColor, null, OptionalDouble.empty());
        device.setViewportToTexture(pass, target);
        worldComposite.draw(commands, pass);
        pass.end();
    }

    
    public void compositeToTarget(CommandEncoder commands, TextureView target, TextureView source) {
        commands.transitionTexture(source, 2, TextureAccess.SAMPLED, TextureLayout.SHADER_READ_ONLY);
        backgroundComposite.draw(source, 0.0F, 0.0F, GuiDimensions.width(), GuiDimensions.height(), 0.0F, 1.0F, 0, GlTextureBridge.isYFlipped(), 0.0F);
        backgroundComposite.prepare(commands);
        worldComposite.prepare(commands);
        commands.transitionTexture(target, 2, TextureAccess.COLOR_ATTACHMENT, TextureLayout.COLOR_ATTACHMENT);
        RenderPass pass = commands.beginRenderPass(target, OptionalInt.of(0xFF000000), null, OptionalDouble.empty());
        device.setViewportToTexture(pass, target);
        backgroundComposite.draw(commands, pass);
        worldComposite.draw(commands, pass);
        pass.end();
    }

    
    public TextureView mainColorTexture() {
        GpuTextureView source = MinecraftRenderState.getFramebuffer(Minecraft.getInstance()).getColorTextureView();
        if (source != minecraftColorSource) {
            minecraftColorSource = source;
            minecraftColorView = GlTextureBridge.importColor(device, source);
        }
        return minecraftColorView;
    }

    
    public void destroy() {
        worldComposite.destroy();
        backgroundComposite.destroy();
        depthTestedGeometry.destroy();
        overlayGeometry.destroy();
    }

    public DepthTestedWorldGeometry getDepthTestedGeometry() {
        return depthTestedGeometry;
    }

    public OverlayWorldGeometry getOverlayGeometry() {
        return overlayGeometry;
    }
}
