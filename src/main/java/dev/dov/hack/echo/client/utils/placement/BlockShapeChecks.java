package dev.dov.hack.echo.client.utils.placement;

import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;

public final class BlockShapeChecks {
    private BlockShapeChecks() {
    }

    public static boolean isDefaultStateFullCube(Block block) {
        return block.defaultBlockState().isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }
}
