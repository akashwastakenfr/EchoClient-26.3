package dev.dov.hack.echo.client.utils.targeting;

import java.util.Collection;
import java.util.List;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.level.ClipContext;

public final class KineticCollisionQueries {
    private KineticCollisionQueries() {
    }

    public static Collection<EntityHitResult> collectHits(LivingEntity attacker, AttackRange range) {
        return ProjectileUtil.collectPiercingCollisions(attacker, range, target -> PiercingWeapon.canHitEntity(attacker, target), ClipContext.Block.COLLIDER).map(blockHit -> List.of(), entityHits -> entityHits);
    }
}
