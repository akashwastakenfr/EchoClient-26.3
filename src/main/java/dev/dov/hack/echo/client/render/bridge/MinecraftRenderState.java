package dev.dov.hack.echo.client.render.bridge;

import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.player.Player;

public final class MinecraftRenderState {
    private static boolean renderControlFlag;

    static {
        if (getRenderControlFlag()) {
            setRenderControlFlag(true);
        }
    }

    private MinecraftRenderState() {}

    public static GpuTextureView playerSkin(Player player) {
        boolean alternate = getRenderControlFlag();
        if (!alternate && !(player instanceof AbstractClientPlayer)) {
            return null;
        }
        AbstractClientPlayer clientPlayer = (AbstractClientPlayer) player;
        if (alternate) {
            return null;
        }
        var texture = Minecraft.getInstance().getTextureManager()
                .getTexture(clientPlayer.getSkin().body().texturePath());
        return texture == null ? null : texture.getTextureView();
    }

    public static Screen getScreen() {
        return Minecraft.getInstance().gui.screen();
    }

    public static void setScreen(Screen screen) {
        Minecraft.getInstance().gui.setScreen(screen);
    }

    public static Overlay getOverlay() {
        return null; // 26.3 removed Minecraft.getOverlay()
    }

    public static boolean isHudHidden() {
        return Minecraft.getInstance().gui.hud.isHidden();
    }

    public static boolean hasOverlay() {
        return getOverlay() != null;
    }

    public static RenderTarget getFramebuffer(Minecraft client) {
        return client.gameRenderer.mainRenderTarget();
    }

    public static Camera getCamera(Minecraft client) {
        return client.gameRenderer.mainCamera();
    }

    public static boolean isConnectedToLocalServer(Minecraft client) {
        return client.hasSingleplayerServer();
    }

    public static void reloadWorldRenderer(Minecraft client) {
        boolean alternate = getRenderControlFlag();
        if (!alternate && client.level == null) {
            return;
        }
        client.levelRenderer.resetLevelRenderData();
    }

    public static void setRenderControlFlag(boolean value) {
        renderControlFlag = value;
    }

    public static boolean getRenderControlFlag() {
        return renderControlFlag;
    }

    public static boolean isRenderControlFlagClear() {
        return !getRenderControlFlag();
    }
}
