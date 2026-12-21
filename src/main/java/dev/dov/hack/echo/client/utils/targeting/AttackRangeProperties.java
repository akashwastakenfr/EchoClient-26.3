package dev.dov.hack.echo.client.utils.targeting;

import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class AttackRangeProperties {
    private AttackRangeProperties() {
    }

    public static AttackRange getAttackRange(LivingEntity entity, ItemStack stack) {
        return entity.entityAttackRange();
    }

    public static double getEffectiveMaxRange(Player player) {
        return player.entityInteractionRange().getEffectiveMaxRange(player);
    }

    public static boolean isWithinRange(Player player, Vec3 point) {
        if (player == null || point == null) {
            return false;
        }
        return player.entityInteractionRange().isWithinRange(player, point);
    }
}
