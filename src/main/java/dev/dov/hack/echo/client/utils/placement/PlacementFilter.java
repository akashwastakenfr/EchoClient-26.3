package dev.dov.hack.echo.client.utils.placement;

import java.util.function.Predicate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;

public record PlacementFilter(BlockPos position, Predicate<ItemStack> acceptsStack) {
}
