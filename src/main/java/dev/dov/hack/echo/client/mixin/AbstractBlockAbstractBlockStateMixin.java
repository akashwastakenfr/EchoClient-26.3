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

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class AbstractBlockAbstractBlockStateMixin {
    @Shadow public abstract Block getBlock();
    @Shadow protected abstract BlockState asState();

    @Inject(method = "getRenderShape", at = @At("HEAD"), cancellable = true)
    private void onGetRenderTypeHead(CallbackInfoReturnable<RenderShape> callback) {
        if (EventBus.hasSubscribers(BlockRenderTypeEvent.class)
                && new BlockRenderTypeEvent(getBlock()).post()) {
            callback.setReturnValue(RenderShape.INVISIBLE);
        }
    }

    @Inject(method = "getSeed", at = @At("HEAD"))
    private void onGetRenderingSeedHead(BlockPos position, CallbackInfoReturnable<Long> callback) {
        if (EventBus.hasSubscribers(BlockRenderSeedEvent.class)) {
            new BlockRenderSeedEvent(asState(), position).post();
        }
    }

    @Inject(method = {"getOcclusionShape"}, at = @At("HEAD"), cancellable = true)
    private void onGetCullingShapeHead(CallbackInfoReturnable<VoxelShape> callback) {
        if (EventBus.hasSubscribers(BlockCullingEvent.class) && new BlockCullingEvent().post()) {
            callback.setReturnValue(Shapes.empty());
        }
    }

    @Inject(method = "emissiveRendering", at = @At("HEAD"), cancellable = true)
    private void onHasEmissiveLightingHead(CallbackInfoReturnable<Boolean> callback) {
        if (EventBus.hasSubscribers(BlockLightingEvent.class)) {
            BlockLightingEvent event = new BlockLightingEvent();
            event.post();
            if (event.fullBrightness) {
                callback.setReturnValue(true);
            }
        }
    }
}
