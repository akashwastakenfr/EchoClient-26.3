package dev.dov.hack.echo.client.utils.simulation;

import com.mojang.authlib.GameProfile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.gameevent.GameEvent;

public abstract class SimulationPlayerBase extends ClientPlayerCopy {
    protected SimulationPlayerBase(ClientLevel world, GameProfile profile) {
        super(world, profile);
    }

    @Override
    public boolean canMoveVoluntarily() {
        return true;
    }

    @Override
    public boolean canActVoluntarily() {
        return true;
    }

    @Override
    protected boolean isControlledByMainPlayer() {
        return true;
    }

    @Override
    public boolean isSpectator() {
        return false;
    }

    @Override
    protected Entity.MoveEffect getMoveEffect() {
        return Entity.MoveEffect.NONE;
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, BlockState landedState, BlockPos landedPosition) {
    }

    @Override
    public void playSound(SoundEvent sound, float volume, float pitch) {
    }

    @Override
    public void emitGameEvent(Holder<GameEvent> event, Entity source) {
    }

    @Override
    public boolean clientDamage(DamageSource source) {
        return false;
    }

    @Override
    public void pushAwayFrom(Entity other) {
    }

    @Override
    protected void onSwimmingStart() {
    }
}
