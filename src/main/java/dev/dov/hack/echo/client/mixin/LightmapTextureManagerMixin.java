package dev.dov.hack.echo.client.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.GpuTexture;
import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.modules.impl.render.FullBright;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Lightmap.class)
public class LightmapTextureManagerMixin {
    @Shadow @Final private GpuTexture texture;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void replaceLightmapWithWhite(LightmapRenderState state, CallbackInfo callback) {
        if (EchoClient.eventsDisabled) {
            return;
        }
        if (FullBright.isFullBrightActive()) {
            RenderSystem.getDevice().createCommandEncoder().clearColorTexture(texture, new Vector4f(1.0F, 1.0F, 1.0F, 1.0F));
            callback.cancel();
        }
    }
}
