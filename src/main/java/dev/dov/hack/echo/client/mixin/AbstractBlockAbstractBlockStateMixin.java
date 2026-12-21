package dev.dov.hack.echo.client.mixin;

import dev.dov.hack.echo.client.event.EventBus;
import dev.dov.hack.echo.client.event.render.BlockCullingEvent;
import dev.dov.hack.echo.client.event.render.BlockLightingEvent;
import dev.dov.hack.echo.client.event.render.BlockRenderSeedEvent;
import dev.dov.hack.echo.client.event.render.BlockRenderTypeEvent;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.AbstractBlockState.class)
public abstract class AbstractBlockAbstractBlockStateMixin {
    @Shadow public abstract Block getBlock();
    @Shadow protected abstract BlockState asBlockState();

    @Inject(method = "getRenderType", at = @At("HEAD"), cancellable = true)
    private void onGetRenderTypeHead(CallbackInfoReturnable<RenderShape> callback) {
        if (EventBus.hasSubscribers(BlockRenderTypeEvent.class)
                && new BlockRenderTypeEvent(getBlock()).post()) {
            callback.setReturnValue(RenderShape.INVISIBLE);
        }
    }

    @Inject(method = "getRenderingSeed", at = @At("HEAD"))
    private void onGetRenderingSeedHead(BlockPos position, CallbackInfoReturnable<Long> callback) {
        if (EventBus.hasSubscribers(BlockRenderSeedEvent.class)) {
            new BlockRenderSeedEvent(asBlockState(), position).post();
        }
    }

    @Inject(method = {"getCullingFace", "getCullingShape"}, at = @At("HEAD"), cancellable = true)
    private void onGetCullingFaceHead(CallbackInfoReturnable<VoxelShape> callback) {
        if (EventBus.hasSubscribers(BlockCullingEvent.class) && new BlockCullingEvent().post()) {
            callback.setReturnValue(Shapes.empty());
        }
    }

    @Inject(method = "hasEmissiveLighting", at = @At("HEAD"), cancellable = true)
    private void onHasEmissiveLightingHead(CallbackInfoReturnable<Boolean> callback) {
        if (EventBus.hasSubscribers(BlockLightingEvent.class)) {
            BlockLightingEvent event = new BlockLightingEvent();
            event.post();
            if (event.fullBrightness) {
                callback.setReturnValue(true);
            }
        }
    }

    @Inject(method = "getAmbientOcclusionLightLevel", at = @At("HEAD"), cancellable = true)
    private void onGetAmbientOcclusionLightLevelHead(CallbackInfoReturnable<Float> callback) {
        if (EventBus.hasSubscribers(BlockLightingEvent.class)) {
            BlockLightingEvent event = new BlockLightingEvent();
            event.post();
            if (event.fullBrightness) {
                callback.setReturnValue(1.0F);
            }
        }
    }
}
