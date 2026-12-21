package dev.dov.hack.echo.client.render.batch;

import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.gfx.texture.Texture;
import dev.dov.hack.echo.client.render.bridge.GlTextureBridge;
import dev.dov.hack.echo.client.render.NativeMemoryWrites;

import dev.dov.hack.echo.client.render.batch.RenderBatch;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.api.GpuFormat;
import dev.dov.hack.echo.client.gfx.buffer.Buffer;
import dev.dov.hack.echo.client.gfx.buffer.BufferAccess;
import dev.dov.hack.echo.client.gfx.buffer.BufferInfo;
import dev.dov.hack.echo.client.gfx.command.CommandEncoder;
import dev.dov.hack.echo.client.gfx.command.RenderPass;
import dev.dov.hack.echo.client.gfx.device.RenderDevice;
import dev.dov.hack.echo.client.gfx.pipeline.GraphicsPipeline;
import dev.dov.hack.echo.client.gfx.pipeline.GraphicsPipelineInfo;
import dev.dov.hack.echo.client.gfx.sampler.SamplerInfo.Filter;
import dev.dov.hack.echo.client.gfx.sampler.Sampler;
import dev.dov.hack.echo.client.gfx.sampler.SamplerInfo;
import dev.dov.hack.echo.client.gfx.texture.TextureView;
import dev.dov.hack.echo.client.gfx.vertex.VertexFormat;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.BakedSheetGlyph;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.network.chat.FontDescription;
import java.lang.reflect.Field;

public class MinecraftTextBatch implements RenderBatch {
    private static final int STRIDE = 44;
    private static final int VERTEX_USAGE = 1;
    private static final int VERTEX_STAGE = 1;
    private static final String SHADER = "shaders/wgsl/mc_text.wgsl";

    private final RenderDevice device;
    private final Buffer cameraUniforms;
    private final GraphicsPipeline pipeline;
    private final Sampler sampler;
    private Buffer instances;
    private int capacity = 1024;
    private int firstInstance;
    private int pendingCount;
    private int firstTextureRun;
    private final List<TextureView> textureRuns = new ArrayList<>();
    private final IntList runStarts = new IntArrayList();
    private TextureView currentTexture;
    private final Map<GpuTextureView, TextureView> importedTextures = new HashMap<>();

    public MinecraftTextBatch(RenderDevice device, Buffer cameraUniforms) {
        this.device = device;
        this.cameraUniforms = cameraUniforms;
        GraphicsPipelineInfo info = new GraphicsPipelineInfo(device, SHADER)
                .vertexAttribute(0, VertexFormat.Float4).vertexAttribute(1, VertexFormat.Float4)
                .vertexAttribute(2, VertexFormat.Int2).vertexAttribute(3, VertexFormat.Float);
        pipeline = device.createGraphicsPipeline(info);
        instances = device.createBuffer(BufferInfo.builder().usage(VERTEX_USAGE).size((long) STRIDE * capacity)
                .dynamic(true).mapped(true).build());
        sampler = device.createSampler(SamplerInfo.builder().filter(Filter.NEAREST).build());
    }

    private static Field GLYPH_LEFT, GLYPH_RIGHT, GLYPH_UP, GLYPH_DOWN;
    private static Field GLYPH_U0, GLYPH_U1, GLYPH_V0, GLYPH_V1;
    private static Field GLYPH_TEXTURE_VIEW;

    static {
        try {
            Class<?> cls = BakedSheetGlyph.class;
            GLYPH_LEFT = getField(cls, "left"); GLYPH_RIGHT = getField(cls, "right");
            GLYPH_UP = getField(cls, "up"); GLYPH_DOWN = getField(cls, "down");
            GLYPH_U0 = getField(cls, "u0"); GLYPH_U1 = getField(cls, "u1");
            GLYPH_V0 = getField(cls, "v0"); GLYPH_V1 = getField(cls, "v1");
            GLYPH_TEXTURE_VIEW = getField(cls, "textureView");
        } catch (Exception ignored) {}
    }

    private static Field getField(Class<?> cls, String name) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    private static float glyphField(Field f, BakedSheetGlyph g) {
        try { return f.getFloat(g); } catch (Exception e) { return 0f; }
    }

    private static java.lang.reflect.Method GLYPH_SOURCE_METHOD;

    private static GlyphSource getFonts() {
        try {
            if (GLYPH_SOURCE_METHOD == null) {
                GLYPH_SOURCE_METHOD = net.minecraft.client.gui.Font.class
                        .getDeclaredMethod("getGlyphSource", FontDescription.class);
                GLYPH_SOURCE_METHOD.setAccessible(true);
            }
            return (GlyphSource) GLYPH_SOURCE_METHOD.invoke(Minecraft.getInstance().font, FontDescription.DEFAULT);
        } catch (Exception e) {
            throw new RuntimeException("Cannot access font glyph source", e);
        }
    }

    public BakedGlyph[] bake(CharSequence text) {
        GlyphSource provider = getFonts();
        BakedGlyph[] glyphs = new BakedGlyph[text.length()];
        for (int index = 0; index < text.length(); index++) {
            char character = text.charAt(index);
            if (character != '\n') glyphs[index] = provider.getGlyph(character);
        }
        return glyphs;
    }

    public float draw(BakedGlyph[] glyphs, float x, float y, float size, int color, float depth) {
        float scale = size / 8.0f;
        float lineStart = x;
        for (BakedGlyph glyph : glyphs) {
            if (glyph == null) {
                x = lineStart;
                y += fontHeight(size);
                continue;
            }
            if (glyph instanceof BakedSheetGlyph drawable) {
                addGlyph(drawable, x, y, scale, color, depth);
            }
            x += glyph.info().getAdvance() * scale;
        }
        return x;
    }

    public float measure(BakedGlyph[] glyphs, float size) {
        float scale = size / 8.0f;
        float lineWidth = 0.0f;
        float maximum = 0.0f;
        for (BakedGlyph glyph : glyphs) {
            if (glyph == null) {
                maximum = Math.max(maximum, lineWidth);
                lineWidth = 0.0f;
            } else {
                lineWidth += glyph.info().getAdvance() * scale;
            }
        }
        return Math.max(maximum, lineWidth);
    }

    public float fontHeight(float size) {
        Objects.requireNonNull(Minecraft.getInstance().font);
        return size * 9.0f / 8.0f;
    }

    private void addGlyph(BakedSheetGlyph glyph, float x, float y, float scale, int color, float depth) {
        if (firstInstance + pendingCount >= capacity) grow();
        com.mojang.renderpearl.api.textures.GpuTextureView gpuTex = null;
        try { gpuTex = (com.mojang.renderpearl.api.textures.GpuTextureView) GLYPH_TEXTURE_VIEW.get(glyph); } catch (Exception ignored) {}
        TextureView texture = gpuTex != null ? importedTextures.computeIfAbsent(gpuTex, source -> GlTextureBridge.importColor(device, source)) : null;
        if (texture != currentTexture) {
            currentTexture = texture;
            if (texture != null) textureRuns.add(texture);
            runStarts.add(firstInstance + pendingCount);
        }
        int monochrome = (gpuTex != null && gpuTex.texture().getFormat() == GpuFormat.R8_UNORM) ? 1 : 0;
        long address = instances.mappedAddress() + (long) (firstInstance + pendingCount) * STRIDE;
        float left = glyphField(GLYPH_LEFT, glyph), up = glyphField(GLYPH_UP, glyph);
        float right = glyphField(GLYPH_RIGHT, glyph), down = glyphField(GLYPH_DOWN, glyph);
        float u0 = glyphField(GLYPH_U0, glyph), v0 = glyphField(GLYPH_V0, glyph);
        float u1 = glyphField(GLYPH_U1, glyph), v1 = glyphField(GLYPH_V1, glyph);
        NativeMemoryWrites.putFloat4(address, x + left * scale, y + up * scale, (right - left) * scale, (down - up) * scale);
        NativeMemoryWrites.putFloat4(address + 16, u0, v0, u1, v1);
        NativeMemoryWrites.putInt2(address + 32, color, monochrome);
        NativeMemoryWrites.putFloat(address + 40, depth);
        pendingCount++;
    }

    private void grow() {
        capacity *= 2;
        instances = device.reallocateMappedBuffer(instances, (long) STRIDE * capacity, (long) (firstInstance + pendingCount) * STRIDE);
    }

    @Override
    public void prepare(CommandEncoder commands) {
        commands.transitionBuffer(instances.wholeSlice(), VERTEX_STAGE, BufferAccess.VERTEX_READ);
    }

    @Override
    public void reset() {
        firstInstance = 0;
        pendingCount = 0;
        firstTextureRun = 0;
        currentTexture = null;
        textureRuns.clear();
        runStarts.clear();
        importedTextures.clear();
    }

    @Override
    public boolean hasContent() {
        return pendingCount > 0;
    }

    @Override
    public void draw(CommandEncoder commands, RenderPass pass) {
        if (pendingCount == 0) return;
        int start = firstInstance;
        int end = firstInstance + pendingCount;
        pass.setPipeline(pipeline);
        pass.setBuffer(0, cameraUniforms.wholeSlice());
        pass.setSampler(2, sampler);
        int totalRuns = textureRuns.size();
        int run = firstTextureRun;
        for (; run < totalRuns; run++) {
            if (runStarts.getInt(run) >= end) break;
            int runStart = runStarts.getInt(run);
            int runEnd = run + 1 < totalRuns ? runStarts.getInt(run + 1) : end;
            int from = Math.max(runStart, start);
            int to = Math.min(runEnd, end);
            if (to > from) {
                pass.setVertexBuffer(instances.slice((long) from * STRIDE, (long) (to - from) * STRIDE));
                pass.setTexture(1, textureRuns.get(run));
                pass.draw(4, to - from, 0);
            }
            if (run + 1 >= totalRuns || runStarts.getInt(run + 1) > end) break;
        }
        firstTextureRun = run;
        firstInstance = end;
        pendingCount = 0;
    }

    @Override
    public void destroy() {
        pipeline.destroy();
        device.release(instances);
        device.release(sampler);
    }
}
