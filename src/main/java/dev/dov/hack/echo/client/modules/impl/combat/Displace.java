package dev.dov.hack.echo.client.modules.impl.combat;

import dev.dov.hack.echo.client.init.CatalogSettings;
import dev.dov.hack.echo.client.init.CatalogText;
import dev.dov.hack.echo.client.event.EventPriority;
import dev.dov.hack.echo.client.event.Subscribe;
import dev.dov.hack.echo.client.event.input.HandleInputEvent;
import dev.dov.hack.echo.client.event.interaction.AttackAttemptEvent;
import dev.dov.hack.echo.client.event.interaction.BlockBreakingEvent;
import dev.dov.hack.echo.client.event.interaction.EntityAttackEvent;
import dev.dov.hack.echo.client.event.interaction.ItemUseEvent;
import dev.dov.hack.echo.client.event.movement.MovementPacketEvent;
import dev.dov.hack.echo.client.modules.ModuleCategory;
import dev.dov.hack.echo.client.modules.Module;
import dev.dov.hack.echo.client.modules.ModuleInfo;
import dev.dov.hack.echo.client.handlers.rotation.RotationPriority;
import dev.dov.hack.echo.client.handlers.rotation.RotationScope;
import dev.dov.hack.echo.client.settings.BooleanSetting;
import dev.dov.hack.echo.client.settings.ChoiceSetting;
import dev.dov.hack.echo.client.settings.FloatSetting;
import dev.dov.hack.echo.client.utils.Rotation;
import dev.dov.hack.echo.client.utils.items.ActiveHand;
import dev.dov.hack.echo.client.utils.items.ItemProperties;
import dev.dov.hack.echo.client.utils.targeting.AttackRange;
import dev.dov.hack.echo.client.utils.targeting.AttackRangeProperties;
import dev.dov.hack.echo.client.utils.targeting.EntityPredicates;
import dev.dov.hack.echo.client.utils.targeting.TargetSelection;
import dev.dov.hack.echo.client.utils.strings.Concat;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.levelgen.Heightmap;

public class Displace extends Module {
    private static final CharSequence LEFT = CatalogText.literal("Left");
    private static final CharSequence RIGHT = CatalogText.literal("Right");
    private static final CharSequence BACK = CatalogText.literal("Back");
    private static final CharSequence SEPARATOR = CatalogText.literal(" ");
    private static final int ATTACK_DELAY = 1;
    private static final int HAZARD_HORIZONTAL_RANGE = 4;
    private static final int HAZARD_VERTICAL_RANGE = 2;
    private static final int MINIMUM_DROP = 5;
    private static BooleanSetting knockbackEnchant;
    private static BooleanSetting dynamic;
    private static ChoiceSetting direction;
    private static FloatSetting yawOffset;
    private boolean waitingForMovementPacket;
    private boolean attackQueued;
    private boolean resetAfterMovementPacket;
    private boolean performingQueuedAttack;
    private int queuedTargetId;
    private int remainingInputTicks;
    private int lastAttackAge;
    private float queuedYaw;
    private float queuedPitch;
    private RotationScope rotationScope;

    public Displace() {
        super(new ModuleInfo(CatalogText.literal("Displace"), CatalogText.literal("Delays knockback hits by one tick to redirect knockback"), ModuleCategory.COMBAT));
    }

    @Override
    public void postInitialize() {
        queuedTargetId = -1;
        lastAttackAge = -1;
        yawOffset.setVisibilityPredicate(value -> !direction.isSelected(BACK));
        dynamic.description(CatalogText.literal("Knock the target toward nearby fire, lava, or a drop of over 5 blocks when one is within 4 blocks, otherwise use Direction"));
    }

    @Override
    public CharSequence getSuffix() {
        if (direction.isSelected(BACK)) return BACK;
        Concat degrees = Concat.integer(Math.round(yawOffset.getValue()));
        return Concat.sequences(direction.isSelected(RIGHT) ? RIGHT : LEFT, SEPARATOR, degrees);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        closeRotationScopeAndReset();
    }

    @Subscribe(priority = EventPriority.HIGHEST)
    private void onAttackAttempt(AttackAttemptEvent event) {
        if (attackedThisTick() && event.getTarget() == null) {
            event.cancel();
            return;
        }
        if (!shouldQueueAttack(event)) return;
        queuedYaw = queuedYaw((LivingEntity) event.getTarget());
        queuedPitch = client.player.getXRot();
        queuedTargetId = event.getTarget().getId();
        remainingInputTicks = ATTACK_DELAY;
        rotationScope = rotations().override(this, RotationPriority.CRITICAL, new Rotation(queuedYaw, queuedPitch)).orElse(null);
        if (rotationScope == null) return;
        waitingForMovementPacket = true;
        attackQueued = false;
        performingQueuedAttack = false;
        event.cancel();
    }

    @Subscribe(priority = EventPriority.LOWEST)
    private void afterMovementPacket(MovementPacketEvent.Post event) {
        if (waitingForMovementPacket) {
            waitingForMovementPacket = false;
            attackQueued = true;
            return;
        }
        if (!resetAfterMovementPacket) return;
        resetAttackState();
    }

    @Subscribe(priority = EventPriority.HIGHEST)
    private void beforeHandleInput(HandleInputEvent.Pre event) {
        if (!attackQueued) return;
        remainingInputTicks--;
        if (remainingInputTicks < 0) {
            closeRotationScopeAndReset();
            return;
        }
        Entity target = client.level == null ? null : client.level.getEntity(queuedTargetId);
        if (!canAttack(target) || !intersectsCrosshair(target)) {
            closeRotationScopeAndReset();
            return;
        }
        attackQueued = false;
        performingQueuedAttack = true;
        lastAttackAge = client.player.tickCount;
        client.gameMode.attack(client.player, target);
        if (!client.player.isSpectator()) ActiveHand.swingHand(client.player, InteractionHand.MAIN_HAND);
    }

    @Subscribe(priority = EventPriority.HIGHEST)
    private void beforeBlockBreaking(BlockBreakingEvent.Pre event) {
        if (attackedThisTick()) event.cancel();
    }

    @Subscribe(priority = EventPriority.HIGHEST)
    private void beforeItemUse(ItemUseEvent.Pre event) {
        if (attackedThisTick() && event.isBlockHit()) event.cancel();
    }

    private boolean attackedThisTick() {
        return client.player != null && client.player.tickCount == lastAttackAge;
    }

    @Subscribe(priority = EventPriority.HIGHEST)
    private void afterEntityAttack(EntityAttackEvent.Post event) {
        if (!performingQueuedAttack) return;
        if (client.player == null || event.getPlayer() != client.player) return;
        if (event.getTarget() == null || event.getTarget().getId() != queuedTargetId) return;
        if (rotationScope != null) rotationScope.close();
        rotationScope = null;
        resetAfterMovementPacket = true;
    }

    private boolean shouldQueueAttack(AttackAttemptEvent event) {
        if (isOutsideWorld() || event.cancelled || waitingForMovementPacket || attackQueued
                || resetAfterMovementPacket || performingQueuedAttack) return false;
        if (event.getPlayer() != client.player || !(event.getTarget() instanceof LivingEntity target)) return false;
        if (!TargetSelection.isValidTarget(target)) return false;
        if (!(client.player.getAttackStrengthScale(0.5F) > 0.9F)) return false;
        if (target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) >= 1.0) return false;
        if (target instanceof Player player && EntityPredicates.isBlocking(player)) return false;
        if (!hasKnockback()) return false;
        return canAttack(target);
    }

    private boolean canAttack(Entity entity) {
        if (!(entity instanceof LivingEntity target)) return false;
        if (client.player == null || client.gameMode == null) return false;
        if (!TargetSelection.isValidTarget(target)) return false;
        ItemStack stack = client.player.getItemInHand(InteractionHand.MAIN_HAND);
        if (!stack.isItemEnabled(client.level.enabledFeatures())) return false;
        if (client.player.isHandsBusy()) return false;
        if (client.player.cannotAttackWithItem(stack, 0)) return false;
        return AttackRange.canAttack(client.player, target);
    }

    private float queuedYaw(LivingEntity target) {
        if (dynamic.getValue()) {
            BlockPos origin = target.blockPosition();
            BlockPos hazard = null;
            double bestHazardDistance = Double.MAX_VALUE;
            for (int dx = -HAZARD_HORIZONTAL_RANGE; dx <= HAZARD_HORIZONTAL_RANGE; dx++) {
                for (int dz = -HAZARD_HORIZONTAL_RANGE; dz <= HAZARD_HORIZONTAL_RANGE; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) > HAZARD_HORIZONTAL_RANGE) continue;
                    for (int dy = -HAZARD_VERTICAL_RANGE; dy <= HAZARD_VERTICAL_RANGE; dy++) {
                        BlockPos candidate = origin.offset(dx, dy, dz);
                        if (!isHazard(candidate, origin.getY())) continue;
                        double distance = candidate.distSqr(origin);
                        if (distance < bestHazardDistance) {
                            bestHazardDistance = distance;
                            hazard = candidate;
                        }
                    }
                }
            }
            if (hazard != null) {
                Vec3 destination = Vec3.atCenterOf(hazard);
                double x = destination.x - target.getX();
                double z = destination.z - target.getZ();
                if (x * x + z * z > 0.01) {
                    return Rotation.lookingAt(target.position(), destination).yaw();
                }
            }
        }
        float yaw = client.player.getYRot();
        if (direction.isSelected(LEFT)) return Mth.wrapDegrees(yaw - yawOffset.getValue());
        if (direction.isSelected(RIGHT)) return Mth.wrapDegrees(yaw + yawOffset.getValue());
        return Mth.wrapDegrees(yaw + 180.0F);
    }

    private boolean hasKnockback() {
        if (client.player.isSprinting()) return true;
        if (!knockbackEnchant.getValue()) return false;
        return ItemProperties.hasEnchantment(client.player.getItemInHand(InteractionHand.MAIN_HAND), Enchantments.KNOCKBACK);
    }

    private void resetAttackState() {
        rotationScope = null;
        waitingForMovementPacket = false;
        attackQueued = false;
        resetAfterMovementPacket = false;
        performingQueuedAttack = false;
        queuedTargetId = -1;
        remainingInputTicks = 0;
    }

    private void closeRotationScopeAndReset() {
        if (rotationScope != null) rotationScope.close();
        resetAttackState();
    }

    private boolean intersectsCrosshair(Entity target) {
        Vec3 eyes = client.player.getEyePosition(1.0F);
        Vec3 look = Vec3.directionFromRotation(client.player.getXRot(), client.player.getYRot());
        Vec3 end = eyes.add(look.scale(AttackRangeProperties.getEffectiveMaxRange(client.player)));
        AABB box = target.getBoundingBox().inflate(target.getPickRadius());
        return box.contains(eyes) || box.clip(eyes, end).isPresent();
    }

    private boolean isHazard(BlockPos position, int targetY) {
        if (client.level.getBlockState(position).is(BlockTags.FIRE)) return true;
        if (client.level.getFluidState(position).is(FluidTags.LAVA)) return true;
        return targetY - client.level.getHeight(Heightmap.Types.MOTION_BLOCKING, position.getX(), position.getZ()) > MINIMUM_DROP;
    }

    public static CharSequence bootstrapDirectionOption() { return BACK; }
    public static CharSequence bootstrapDirectionOption3() { return LEFT; }
    public static CharSequence bootstrapDirectionOption2() { return RIGHT; }

    public static void appendBootstrapSettings(Displace Module) {
        CatalogSettings.append(Module, knockbackEnchant);
        CatalogSettings.append(Module, dynamic);
        CatalogSettings.append(Module, direction);
        CatalogSettings.append(Module, yawOffset);
    }

    public static void assignBootstrapSettings(Displace Module, FloatSetting preparedYawOffset, ChoiceSetting preparedDirection, BooleanSetting preparedDynamic, BooleanSetting preparedKnockbackEnchant) {
        yawOffset = preparedYawOffset;
        direction = preparedDirection;
        dynamic = preparedDynamic;
        knockbackEnchant = preparedKnockbackEnchant;
    }
}
