package dev.dov.hack.echo.client.settings.specialized;

import java.util.function.Function;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.ItemStack;

public final class BlockSelectionNames {
    private BlockSelectionNames() {
    }

    public static Function<Block, String> nameProvider() {
        return BlockSelectionNames::displayName;
    }

    public static String displayName(Block block) {
        return new ItemStack(block.asItem()).getHoverName().getString();
    }
}
