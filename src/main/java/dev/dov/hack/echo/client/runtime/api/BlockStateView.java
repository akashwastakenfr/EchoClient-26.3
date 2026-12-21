package dev.dov.hack.echo.client.runtime.api;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.registries.BuiltInRegistries;

public class BlockStateView {
    private final BlockState state;

    public BlockStateView(BlockState state) {
        this.state = state;
    }

    public boolean isAir() {
        return state.isAir();
    }

    public String getId() {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
    }
}
