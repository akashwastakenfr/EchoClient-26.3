package dev.dov.hack.echo.client.mixin.accessor;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.item.component.PiercingWeapon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MultiPlayerGameMode.class)
public interface ClientPlayerInteractionManagerAccessor {
    @Invoker("syncSelectedSlot")
    void invokeSyncSelectedSlot();

    @Invoker("attackWithPiercingWeapon")
    void invokeAttackWithPiercingWeapon(PiercingWeapon weapon);
}
