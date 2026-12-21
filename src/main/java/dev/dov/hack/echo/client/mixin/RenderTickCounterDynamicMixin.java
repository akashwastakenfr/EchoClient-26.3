package dev.dov.hack.echo.client.mixin;
import dev.dov.hack.echo.client.platform.Platform;

import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DeltaTracker.Timer.class)
public class RenderTickCounterDynamicMixin implements Platform.TickControl {
    @Shadow private float deltaTicks;
    @Unique private float echo$tickSpeedMultiplier = 1.0F;

    @Inject(method = "advanceGameTime(J)I", at = @At("RETURN"))
    private void scaleFrameDuration(long timeMillis, CallbackInfoReturnable<Integer> callback) {
        float multiplier = getTickSpeedMultiplier();
        if (multiplier != 1.0F) {
            deltaTicks *= multiplier;
        }
    }

    @Override
    public float getTickSpeedMultiplier() {
        return echo$tickSpeedMultiplier;
    }

    @Override
    public void setTickSpeedMultiplier(float multiplier) {
        echo$tickSpeedMultiplier = multiplier;
    }
}
