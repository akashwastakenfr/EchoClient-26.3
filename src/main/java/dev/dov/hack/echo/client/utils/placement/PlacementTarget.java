package dev.dov.hack.echo.client.utils.placement;

import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;

public record PlacementTarget(BlockPos position, BlockHitResult hitResult) {
}
