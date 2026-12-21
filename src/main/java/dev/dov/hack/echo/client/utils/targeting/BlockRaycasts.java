package dev.dov.hack.echo.client.utils.targeting;

import static dev.dov.hack.echo.client.MinecraftAccess.CLIENT;

import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.MinecraftAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;

public final class BlockRaycasts implements MinecraftAccess {
    private BlockRaycasts() {
    }

    
    public static BlockHitResult raycast(float yaw, float pitch) {
        if (CLIENT.player == null || CLIENT.level == null) {
            return null;
        }
        return raycast(CLIENT.player.getEyePosition(1.0F), yaw, pitch);
    }

    
    public static BlockHitResult raycast(Vec3 origin, float yaw, float pitch) {
        if (CLIENT.player == null || CLIENT.level == null) {
            return null;
        }
        Vec3 end = origin.add(CLIENT.net.minecraft.world.phys.Vec3.directionFromRotation(pitch, yaw)
                .multiply(CLIENT.player.blockInteractionRange()));
        return CLIENT.level.clip(new ClipContext(origin, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, CLIENT.player));
    }

    
    public static HitResult raycastTo(Vec3 end, float tickDelta) {
        if (CLIENT.player == null || CLIENT.level == null) {
            return null;
        }
        Vec3 origin = CLIENT.player.getEyePosition(tickDelta);
        return CLIENT.level.clip(new ClipContext(origin, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, CLIENT.player));
    }

    
    public static boolean matchesHit(BlockHitResult expected, boolean requireSameSide) {
        BlockHitResult actual = raycast(
                EchoClient.handlerManager.getRotationManager().effectiveRotation().yaw(), EchoClient.handlerManager.getRotationManager().effectiveRotation().pitch());
        if (actual == null || actual.getType() != HitResult.Type.BLOCK
                || !actual.getBlockPos().equals(expected.getBlockPos())) {
            return false;
        }
        if (requireSameSide && actual.getDirection() != expected.getDirection()) {
            return false;
        }
        Vec3 origin = CLIENT.player.getEyePosition(1.0F);
        return ProjectileUtil.raycast(CLIENT.player, origin, actual.getLocation(), new AABB(origin, actual.getLocation()).inflate(1.0), Entity::canHit, origin.distanceToSqr(actual.getLocation())) == null;
    }

    
    public static boolean intersectsBlock(float yaw, float pitch, BlockPos position) {
        if (CLIENT.player == null || position == null) {
            return false;
        }
        Vec3 origin = CLIENT.player.getEyePosition(1.0F);
        Vec3 direction = CLIENT.net.minecraft.world.phys.Vec3.directionFromRotation(pitch, yaw);
        Vec3 end = origin.add(direction.multiply(CLIENT.player.blockInteractionRange()));
        return new AABB(position).inflate(1.0E-4).clip(origin, end).isPresent();
    }
}
