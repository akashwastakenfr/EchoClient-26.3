package dev.dov.hack.echo.client.mixin;

import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.MinecraftAccess;
import dev.dov.hack.echo.client.modules.impl.render.Ambience;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.client.multiplayer.ClientLevel;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public class SkyRenderingColorMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void onUpdateRenderStateTail(ClientLevel world, float tickProgress, Camera camera, SkyRenderState state, CallbackInfo callback) {
        if (!EchoClient.eventsDisabled && MinecraftAccess.CLIENT().player != null && MinecraftAccess.CLIENT().level != null
                && EchoClient.ModuleManager != null) {
            Ambience ambience = (Ambience) EchoClient.ModuleManager.findFeature(Ambience.class);
            if (ambience != null && ambience.isEnabled() && Ambience.isFogColorEnabled()) {
                state.skyColor = new Vector3f(
                        Ambience.getFogRed() / 255.0F,
                        Ambience.getFogGreen() / 255.0F,
                        Ambience.getFogBlue() / 255.0F);
                if (Ambience.isGradientEnabled()) {
                    state.sunriseAndSunsetColor = new Vector4f(
                            Ambience.getGradientRed() / 255.0F,
                            Ambience.getGradientGreen() / 255.0F,
                            Ambience.getGradientBlue() / 255.0F,
                            1.0F);
                } else {
                    state.sunriseAndSunsetColor = new Vector4f(0.0F, 0.0F, 0.0F, 0.0F);
                }
                state.shouldRenderDarkDisc = false;
            }
        }
    }
}
