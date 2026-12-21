package dev.dov.hack.echo.client.utils.targeting;

import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class AttackRange {
    private AttackRange() {}

    public static AttackRange getAttackRange(LivingEntity entity, ItemStack stack) {
        return entity.entityAttackRange();
    }

    public static boolean canAttack(Player player, Entity target) {
        if (player == null || target == null) {
            return false;
        }
        return player.isWithinAttackRange(target.getBoundingBox(), 0.0);
    }

    public static boolean isWithinRange(Player player, Vec3 point) {
        if (player == null || point == null) {
            return false;
        }
        double range = player.entityInteractionRange();
        return player.distanceToSqr(point) <= range * range;
    }

    public static double getEffectiveMaxRange(Player player) {
        return player.entityInteractionRange();
    }
}
