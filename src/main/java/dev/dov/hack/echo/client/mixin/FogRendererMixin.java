package dev.dov.hack.echo.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.MinecraftAccess;
import dev.dov.hack.echo.client.modules.impl.render.Ambience;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    @ModifyReturnValue(method = "setupFog", at = @At("RETURN"))
    private FogData onApplyFogReturn(FogData fog) {
        if (!EchoClient.eventsDisabled && MinecraftAccess.CLIENT().player != null
                && MinecraftAccess.CLIENT().level != null && EchoClient.ModuleManager != null) {
            Ambience ambience = (Ambience) EchoClient.ModuleManager.findFeature(Ambience.class);
            if (ambience != null && ambience.isEnabled() && Ambience.isFogColorEnabled()) {
                float red = Ambience.getFogRed() / 255.0F;
                float green = Ambience.getFogGreen() / 255.0F;
                float blue = Ambience.getFogBlue() / 255.0F;
                float distance = Ambience.getFogDistanceChunks() * 16.0F;
                fog.color.set(red, green, blue, 1.0F);
                fog.renderDistanceStart = distance;
                fog.renderDistanceEnd = distance;
                fog.environmentalStart = distance;
                fog.environmentalEnd = distance;
            }
        }
        return fog;
    }
}
