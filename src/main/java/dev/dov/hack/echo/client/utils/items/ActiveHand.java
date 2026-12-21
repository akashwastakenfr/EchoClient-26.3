package dev.dov.hack.echo.client.utils.items;

import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionHand;

public final class ActiveHand {
    private ActiveHand() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    
    public static void swingHand(LivingEntity entity, InteractionHand hand) {
        entity.swing(hand, SwingAnimation.DEFAULT, false);
    }
}
