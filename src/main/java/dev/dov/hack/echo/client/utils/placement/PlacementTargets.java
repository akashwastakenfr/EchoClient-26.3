package dev.dov.hack.echo.client.utils.placement;

import dev.dov.hack.echo.client.MinecraftAccess;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.ClipContext;

public final class PlacementTargets implements MinecraftAccess {
    private static final double FACE_SAMPLE_INSET = 0.49;
    private static final double[][] FACE_SAMPLES = {
            {0.0, 0.0}, {FACE_SAMPLE_INSET, FACE_SAMPLE_INSET}, {FACE_SAMPLE_INSET, -FACE_SAMPLE_INSET}, {-FACE_SAMPLE_INSET, FACE_SAMPLE_INSET}, {-FACE_SAMPLE_INSET, -FACE_SAMPLE_INSET}
    };

    private PlacementTargets() {
    }

    public static PlacementTarget find(BlockPos position, boolean requireVisible) {
        return find(position, requireVisible, false);
    }

    public static PlacementTarget find(BlockPos position, boolean requireVisible, boolean allowPartialSupport) {
        return find(position, requireVisible, allowPartialSupport, false);
    }

    public static PlacementTarget find(BlockPos position, boolean requireVisible, boolean allowPartialSupport, boolean ignoreEntities) {
        if (position == null || MinecraftAccess.CLIENT().level == null || MinecraftAccess.CLIENT().player == null) {
            return null;
        }
        Vec3 eye = MinecraftAccess.CLIENT().player.getEyePosition();
        PlacementTarget nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        if (requireVisible) {
            PlacementTarget directlyHit = findReplaceableOutline(eye, position);
            if (directlyHit != null) {
                nearest = directlyHit;
                nearestDistance = eye.distanceToSqr(directlyHit.hitResult().getLocation());
            }
        }
        for (Direction neighborDirection : Direction.values()) {
            BlockPos neighbor = position.relative(neighborDirection);
            Direction face = neighborDirection.getOpposite();
            if (!supportsFace(neighbor, face, allowPartialSupport)) {
                continue;
            }
            PlacementTarget candidate = findAgainstNeighbor(eye, position, neighbor, neighborDirection, face, requireVisible, ignoreEntities);
            if (candidate == null) {
                continue;
            }
            double distance = eye.distanceToSqr(candidate.hitResult().getLocation());
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = candidate;
            }
        }
        return nearest;
    }

    private static PlacementTarget findReplaceableOutline(Vec3 eye, BlockPos position) {
        BlockState state = MinecraftAccess.CLIENT().level.getBlockState(position);
        if (!state.canBeReplaced()) {
            return null;
        }
        VoxelShape shape = state.getShape(MinecraftAccess.CLIENT().level, position);
        if (shape.isEmpty()) {
            return null;
        }
        for (AABB bounds : shape.toAabbs()) {
            Vec3 center = new Vec3(position.getX() + (bounds.minX + bounds.maxX) * 0.5, position.getY() + (bounds.minY + bounds.maxY) * 0.5, position.getZ() + (bounds.minZ + bounds.maxZ) * 0.5);
            BlockHitResult hit = MinecraftAccess.CLIENT().level.clip(new ClipContext(eye, center, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, MinecraftAccess.CLIENT().player));
            if (hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(position)) {
                return new PlacementTarget(position, hit);
            }
        }
        return null;
    }

    public static boolean hasSupport(BlockPos position) {
        return hasSupport(position, false);
    }

    public static boolean hasSupport(BlockPos position, boolean allowPartialSupport) {
        if (position == null || MinecraftAccess.CLIENT().level == null) {
            return false;
        }
        for (Direction direction : Direction.values()) {
            if (supportsFace(position.relative(direction), direction.getOpposite(), allowPartialSupport)) {
                return true;
            }
        }
        return false;
    }

    public static boolean supportsFace(BlockPos position, Direction face, boolean allowPartialSupport) {
        BlockState state = MinecraftAccess.CLIENT().level.getBlockState(position);
        if (state.isFaceSturdy(MinecraftAccess.CLIENT().level, position, face)) {
            return true;
        }
        return allowPartialSupport && !state.canBeReplaced()
                && !state.getShape(MinecraftAccess.CLIENT().level, position).isEmpty()
                && !state.getCollisionShape(MinecraftAccess.CLIENT().level, position).isEmpty();
    }

    private static PlacementTarget findAgainstNeighbor(Vec3 eye, BlockPos position, BlockPos neighbor, Direction neighborDirection, Direction face, boolean requireVisible, boolean ignoreEntities) {
        VoxelShape outline = MinecraftAccess.CLIENT().level.getBlockState(neighbor).getShape(MinecraftAccess.CLIENT().level, neighbor);
        if (outline.isEmpty()) {
            return null;
        }
        AABB bounds = outline.bounds().move(neighbor);
        double reachSquared = Mth.square(MinecraftAccess.CLIENT().player.blockInteractionRange());
        for (double[] offset : FACE_SAMPLES) {
            Vec3 point = PlacementRaycasts.pointOnFace(bounds, face, offset[0], offset[1]);
            BlockHitResult hit = new BlockHitResult(point, face, neighbor, false);
            if (eye.distanceToSqr(point) > reachSquared || !PlacementRaycasts.facesEye(hit, eye)) {
                continue;
            }
            if (requireVisible) {
                if (!PlacementRaycasts.canSeeHit(eye, hit)) {
                    continue;
                }
                if (!ignoreEntities && PlacementRaycasts.hitsEntity(eye, point)) {
                    continue;
                }
            }
            return new PlacementTarget(position, hit);
        }
        return null;
    }
}
