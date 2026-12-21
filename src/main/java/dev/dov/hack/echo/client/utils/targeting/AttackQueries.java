package dev.dov.hack.echo.client.utils.targeting;

import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public final class AttackQueries {
    private static final EntityQueryCache contactCache = new EntityQueryCache();
    private static int previousElapsedUseTicks = Integer.MAX_VALUE;

    private AttackQueries() {
    }

    
    public static List<AttackEvaluation> findKineticWeaponTargets(LivingEntity user, ItemStack stack, int remainingUseTicks) {
        int elapsedUseTicks = stack.getUseDuration(user) - remainingUseTicks;
        if (elapsedUseTicks <= previousElapsedUseTicks) {
            contactCache.clear();
        }
        previousElapsedUseTicks = elapsedUseTicks;
        return KineticAttackEvaluation.predict(user, stack, remainingUseTicks, contactCache);
    }
}
