package dev.dov.hack.echo.client.mixin.accessor;

import net.minecraft.client.player.ClientInput;
import net.minecraft.world.entity.player.ClientInput;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientInput.class)
public interface InputAccessor {
    @Accessor("playerInput")
    Input getPlayerInput();

    @Accessor("playerInput")
    void setPlayerInput(Input input);

    @Accessor("movementVector")
    void setMovementVector(Vec2 movement);
}
