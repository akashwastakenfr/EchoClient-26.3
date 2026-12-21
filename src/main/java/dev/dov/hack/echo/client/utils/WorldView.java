package dev.dov.hack.echo.client.utils;

import dev.dov.hack.echo.client.runtime.api.BlockStateView;
import dev.dov.hack.echo.client.runtime.api.EntityView;
import dev.dov.hack.echo.client.runtime.api.PlayerView;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;

public class WorldView {
    private final ClientLevel world;

    
    public WorldView(ClientLevel world) {
        this.world = world;
    }

    
    public EntityView[] getPlayers() {
        List<? extends Player> players = world.players();
        EntityView[] result = new EntityView[players.size()];
        for (int index = 0; index < players.size(); index++) {
            result[index] = new PlayerView(players.get(index));
        }
        return result;
    }

    
    public EntityView[] getEntities() {
        ArrayList<EntityView> result = new ArrayList<>();
        for (Entity entity : world.entitiesForRendering()) {
            result.add(new EntityView(entity));
        }
        return result.toArray(new EntityView[0]);
    }

    
    public BlockStateView getBlock(int x, int y, int z) {
        return new BlockStateView(world.getBlockState(new BlockPos(x, y, z)));
    }
}
