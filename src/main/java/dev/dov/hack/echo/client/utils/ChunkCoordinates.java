package dev.dov.hack.echo.client.utils;

import net.minecraft.world.level.ChunkPos;

public final class ChunkCoordinates {
    private ChunkCoordinates() {
    }

    public static int getX(ChunkPos chunk) {
        return chunk.getX();
    }

    public static int getZ(ChunkPos chunk) {
        return chunk.getZ();
    }
}
