package dev.dov.hack.echo.client.event.interaction;

import dev.dov.hack.echo.client.event.Event;
import dev.dov.hack.echo.client.event.EventPhase;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;

public class HandInteractEvent extends Event {
    private final Player player;
    private final InteractionHand hand;

    public HandInteractEvent(EventPhase phase, Player player, InteractionHand hand) {
        super(phase);
        this.player = player;
        this.hand = hand;
    }

    public Player getPlayer() {
        return player;
    }

    public InteractionHand getHand() {
        return hand;
    }

    public static class Pre extends HandInteractEvent {
        public Pre(Player player, InteractionHand hand) {
            super(EventPhase.PRE, player, hand);
        }
    }
}
