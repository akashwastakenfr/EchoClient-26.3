package dev.dov.hack.echo.client.utils.targeting;

import static dev.dov.hack.echo.client.MinecraftAccess.CLIENT;

import dev.dov.hack.echo.client.modules.internals.Targets;
import dev.dov.hack.echo.client.handlers.BlockingTicksTracker;
import dev.dov.hack.echo.client.handlers.LatencyTracker;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class EntityPredicates {
    private static final int LATENCY_GRACE_MILLIS = 25;
    private static final int MILLIS_PER_TICK = 50;

    public EntityPredicates() {}

    
    public static boolean isUsingBlockingItem(Player player) {
        if (player == null || !player.isUsingItem()) {
            return false;
        }
        ItemStack activeItem = player.getActiveItem();
        if (activeItem.isEmpty()) {
            return false;
        }
        return activeItem.getItem().getUseAnimation(activeItem) == ItemUseAnimation.BLOCK;
    }

    
    public static boolean isBlocking(Player player) {
        if (player == null) {
            return false;
        }
        if (Targets.usesVanillaShieldDetection()) {
            return player.isBlocking();
        }
        int requiredTicks = Targets.shieldTicks.getValue();
        if (Targets.pingCompensation.getValue()) {
            requiredTicks -= Math.max(0, LatencyTracker.milliseconds() - LATENCY_GRACE_MILLIS)
                    / MILLIS_PER_TICK;
        }
        return BlockingTicksTracker.ticksBlocking(player) >= Math.max(requiredTicks, 1);
    }

    
    public static boolean isOutsideBlockingArc(Player player) {
        if (CLIENT().player == null || player == null) {
            return false;
        }
        Vec3 localPosition = CLIENT().player.position();
        Vec3 playerPosition = player.position();
        Vec3 direction = localPosition.subtract(playerPosition);
        direction = new Vec3(direction.x, 0.0, direction.z);
        if (direction.lengthSqr() == 0.0) {
            return false;
        }
        direction = direction.normalize();
        Vec3 facing = Vec3.directionFromRotation(0.0F, player.getYHeadRot());
        double angle = Math.acos(Mth.clamp(direction.dot(facing), -1.0, 1.0));

        BlocksAttacks blocking = player.getActiveItem().get(DataComponents.BLOCKS_ATTACKS);
        if (blocking == null) {
            ItemStack heldItem = player.getItemInHand(player.getUsedItemHand());
            blocking = heldItem.get(DataComponents.BLOCKS_ATTACKS);
        }
        double maximumAngleDegrees = 90.0;
        if (blocking != null && !blocking.damageReductions().isEmpty()) {
            maximumAngleDegrees = 0.0;
            for (BlocksAttacks.DamageReduction reduction : blocking.damageReductions()) {
                maximumAngleDegrees = Math.max(maximumAngleDegrees, reduction.horizontalBlockingAngle());
            }
        }
        return angle > (Math.PI / 180.0) * maximumAngleDegrees;
    }

    
    public static Player nearestPlayer() {
        if (CLIENT().player == null || CLIENT().level == null) {
            return null;
        }
        Player nearest = null;
        double nearestSquaredDistance = Double.MAX_VALUE;
        for (Player player : CLIENT().level.players()) {
            if (player == CLIENT().player || player.isDeadOrDying() || player.isSpectator()) {
                continue;
            }
            double squaredDistance = CLIENT().player.distanceToSqr(player);
            if (squaredDistance < nearestSquaredDistance) {
                nearestSquaredDistance = squaredDistance;
                nearest = player;
            }
        }
        return nearest;
    }

    
    public static LivingEntity nearestLivingEntity(int range) {
        if (CLIENT().player == null || CLIENT().level == null) {
            return null;
        }
        LivingEntity nearest = null;
        double nearestSquaredDistance = Double.MAX_VALUE;
        AABB searchBox = CLIENT().player.getBoundingBox().inflate((double) range);
        for (LivingEntity entity : CLIENT().level.getEntitiesOfClass(
                LivingEntity.class, searchBox, EntityPredicates::isLivingCandidate)) {
            double squaredDistance = CLIENT().player.distanceToSqr(entity);
            if (squaredDistance < nearestSquaredDistance) {
                nearestSquaredDistance = squaredDistance;
                nearest = entity;
            }
        }
        return nearest;
    }

    private static boolean isLivingCandidate(LivingEntity entity) {
        return entity != CLIENT().player && !entity.isDeadOrDying();
    }

    
    public static double verticalDifference(Player player) {
        if (CLIENT().player == null || player == null) {
            return 0.0;
        }
        return CLIENT().player.getY() - player.getY();
    }

    public static double horizontalDistance(Player player) {
        if (CLIENT().player == null || player == null) {
            return 0.0;
        }
        double x = CLIENT().player.getX() - player.getX();
        double z = CLIENT().player.getZ() - player.getZ();
        return Math.sqrt(x * x + z * z);
    }

    public static double distanceTo(Player player) {
        if (CLIENT().player == null || player == null) {
            return 0.0;
        }
        double x = CLIENT().player.getX() - player.getX();
        double y = CLIENT().player.getY() - player.getY();
        double z = CLIENT().player.getZ() - player.getZ();
        return Math.sqrt(x * x + y * y + z * z);
    }

    
    public static double heightAboveGround() {
        if (CLIENT().player == null || CLIENT().level == null) {
            return 0.0;
        }
        double playerY = CLIENT().player.getY();
        for (int y = (int) Math.floor(playerY); y >= 0; y--) {
            if (!CLIENT().level.getBlockState(CLIENT().player.blockPosition().atY(y)).isAir()) {
                return playerY - y - 1.0;
            }
        }
        return playerY;
    }

    public static boolean isPlayer(Entity entity) {
        return entity instanceof Player;
    }

    public static boolean isHostile(Entity entity) {
        if (entity instanceof Enemy) {
            return !(entity instanceof ZombifiedPiglin piglin) || piglin.isAggressive();
        }
        if (entity instanceof Slime slime && slime.isTiny()) {
            return false;
        }
        return entity instanceof Enemy || entity instanceof Mob mob && mob.isAggressive();
    }

    public static boolean isPassive(Entity entity) {
        return entity instanceof AgeableMob;
    }

    public static boolean isNeutral(Entity entity) {
        return entity instanceof Mob && !isHostile(entity) && !isPassive(entity);
    }

    
    public static boolean isUnarmored(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (!entity.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            return false;
        }
        if (!chest.isEmpty() && chest.getItem() != Items.ELYTRA) {
            return false;
        }
        return entity.getItemBySlot(EquipmentSlot.LEGS).isEmpty()
                && entity.getItemBySlot(EquipmentSlot.FEET).isEmpty();
    }
}
