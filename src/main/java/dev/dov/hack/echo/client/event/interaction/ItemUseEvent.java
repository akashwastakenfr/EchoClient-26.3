package dev.dov.hack.echo.client.event.interaction;

import dev.dov.hack.echo.client.event.Event;
import dev.dov.hack.echo.client.event.EventPhase;
import dev.dov.hack.echo.client.event.input.KeybindingEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public abstract class ItemUseEvent extends Event {
    private final Player player;
    private final InteractionHand hand;
    private final ItemStack stack;
    private final HitResult hit;

    public ItemUseEvent(EventPhase phase, Player player, InteractionHand hand, ItemStack stack, HitResult hit) {
        super(phase);
        this.player = player;
        this.hand = hand;
        this.stack = stack;
        this.hit = hit;
    }

    public Player getPlayer() {
        return player;
    }

    public InteractionHand getHand() {
        return hand;
    }

    public ItemStack getStack() {
        return stack;
    }

    public HitResult getHit() {
        return hit;
    }

    public boolean isBlockHit() {
        return hit instanceof BlockHitResult;
    }

    public boolean isEntityHit() {
        return hit instanceof EntityHitResult;
    }

    
    public BlockHitResult getBlockHit() {
        return KeybindingEvent.getInputSentinel() != null || isBlockHit()
                ? (BlockHitResult) hit : null;
    }

    
    public EntityHitResult getEntityHit() {
        return KeybindingEvent.getInputSentinel() != null || isEntityHit()
                ? (EntityHitResult) hit : null;
    }

    
    public static class Pre extends ItemUseEvent {
        public Pre(Player player, InteractionHand hand, ItemStack stack, HitResult hit) {
            super(EventPhase.PRE, player, hand, stack, hit);
        }
    }

    
    public static class Post extends ItemUseEvent {
        public Post(Player player, InteractionHand hand, ItemStack stack, HitResult hit) {
            super(EventPhase.POST, player, hand, stack, hit);
        }
    }
}
