package dev.dov.hack.echo.client.mixin;

import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.event.EventBus;
import dev.dov.hack.echo.client.event.render.FluidRenderEvent;
import dev.jadyen.hack.echo.natives.SodiumBridge;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FluidRenderer.class)
public class BlockRenderManagerMixin {
    @Inject(method = "tesselate", at = @At("HEAD"), cancellable = true)
    public void onRenderFluidHead(BlockAndTintGetter world, BlockPos position, FluidRenderer.Output output, BlockState blockState, FluidState fluidState, CallbackInfo callback) {
        if (!EchoClient.eventsDisabled && !SodiumBridge.isLoaded()
                && EventBus.hasSubscribers(FluidRenderEvent.class)) {
            if (new FluidRenderEvent().post()) {
                callback.cancel();
            }
        }
    }
}
