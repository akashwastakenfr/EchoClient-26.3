package dev.dov.hack.echo.client.utils.blocks;

import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.Identifier;

public final class BlockTagQueries {
    private BlockTagQueries() {}
    public static TagKey<Block> minecraftTag(String path) {
        return TagKey.create(Registries.BLOCK, Identifier.withDefaultNamespace(path));
    }
    public static boolean contains(TagKey<Block> tag, Block block) {
        return block.defaultBlockState().is(tag);
    }
}
