package dev.dov.hack.echo.client.mixin;

import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.event.world.BlockUpdateEvent;
import dev.dov.hack.echo.client.event.world.ChunkLoadEvent;
import dev.dov.hack.echo.client.event.world.ChunkUnloadEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.storage.WritableLevelData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.class)
public abstract class ClientWorldMixin extends Level {
    protected ClientWorldMixin(WritableLevelData properties, ResourceKey<Level> worldKey, RegistryAccess registries, Holder<DimensionType> dimensionType, boolean client, boolean debugWorld, long biomeAccessSeed, int maxChainedNeighborUpdates) {
        super(properties, worldKey, registries, dimensionType, client, debugWorld, biomeAccessSeed, maxChainedNeighborUpdates);
    }

    @Inject(method = "resetChunkColor", at = @At("RETURN"))
    void onResetChunkColorReturn(ChunkPos position, CallbackInfo callback) {
        if (!EchoClient.eventsDisabled) {
            LevelChunk chunk = getChunk(position.getX(), position.getZ());
            new ChunkLoadEvent(chunk).post();
        }
    }

    @Inject(method = "unloadBlockEntities", at = @At("HEAD"))
    void onUnloadBlockEntitiesHead(LevelChunk chunk, CallbackInfo callback) {
        if (!EchoClient.eventsDisabled) {
            new ChunkUnloadEvent(chunk.getPos()).post();
        }
    }

    @Inject(method = "setBlockState", at = @At("RETURN"))
    void onSetBlockStateReturn(BlockPos position, BlockState state, int flags, int maxUpdateDepth, CallbackInfoReturnable<Boolean> callback) {
        if (!EchoClient.eventsDisabled && callback.getReturnValue()) {
            new BlockUpdateEvent(position, state).post();
        }
    }

    @Inject(method = "handleBlockUpdate", at = @At("TAIL"))
    void onHandleBlockUpdateTail(BlockPos position, BlockState state, int flags, CallbackInfo callback) {
        if (!EchoClient.eventsDisabled) {
            new BlockUpdateEvent(position, state).post();
        }
    }
}
