// Phase 1 renames: fully verified by javap.
import { readFileSync, writeFileSync } from 'node:fs';

const ROOT = 'C:/Users/akash/EchoClient-26.3/src/main/java/dev/dov/hack/echo/client/mixin/';

const EDITS = [
  // accessors
  ['accessor/ClientPlayerInteractionManagerAccessor.java', [
    ['"syncSelectedSlot"', '"ensureHasSentCarriedItem"'],
    ['invokeSyncSelectedSlot', 'invokeEnsureHasSentCarriedItem'],
    ['"attackWithPiercingWeapon"', '"piercingAttack"'],
    ['invokeAttackWithPiercingWeapon', 'invokePiercingAttack'],
  ]],
  ['accessor/EntityAccessor.java', [
    ['@Invoker("setFlag")', '@Invoker("setSharedFlag")'],
  ]],
  ['accessor/FireworkRocketEntityAccessor.java', [
    ['"lifeTime"', '"lifetime"'],
  ]],
  ['accessor/GameRendererAccessor.java', [
    ['"pool"', '"resourcePool"'],
  ]],
  ['accessor/HandledScreenAccessor.java', [
    ['"focusedSlot"', '"hoveredSlot"'],
  ]],
  ['accessor/InputAccessor.java', [
    ['"playerInput"', '"keyPresses"'],
    ['"movementVector"', '"moveVector"'],
  ]],
  ['accessor/KeyBindingAccessor.java', [
    ['"boundKey"', '"key"'],
    ['"timesPressed"', '"clickCount"'],
  ]],
  ['accessor/LivingEntityAccessor.java', [
    ['"forwardSpeed"', '"zza"'],
    ['"sidewaysSpeed"', '"xxa"'],
    ['"jumpingCooldown"', '"noJumpDelay"'],
    ['"ticksSinceHandEquipping"', '"itemSwapTicker"'],
    ['"maxHurtTime"', '"hurtDuration"'],
    ['"lastDamageTime"', '"lastDamageStamp"'],
  ]],
  ['accessor/LivingEntityRendererAccessor.java', [
    ['"addFeature"', '"addLayer"'],
  ]],
  ['accessor/MinecraftClientAccessor.java', [
    ['"doItemUse"', '"startUseItem"'],
    ['"itemUseCooldown"', '"rightClickDelay"'],
  ]],
  ['accessor/MouseAccessor.java', [
    ['"onMouseButton"', '"onButton"'],
  ]],
  // mixins
  ['CameraMixin.java', [
    ['@Shadow protected abstract void setPos(Vec3 position);', '@Shadow protected abstract void setPosition(Vec3 position);'],
    ['setPos(position);', 'setPosition(position);'],
  ]],
  ['ChunkOcclusionDataBuilderMixin.java', [
    ['method = "markClosed"', 'method = "setOpaque"'],
  ]],
  ['ChunkRenderingDataPreparerMixin.java', [
    ['method = "updateSectionOcclusionGraph"', 'method = "update"'],
  ]],
  ['ClientConnectionMixin.java', [
    ['method = "handlePacket"', 'method = "genericsFtw"'],
  ]],
  ['ClientPlayerEntityMixin.java', [
    // movement packets
    [/sendMovementPackets/g, 'sendPosition'],
    ['target = "Lnet/minecraft/client/player/LocalPlayer;getYaw()F"', 'target = "Lnet/minecraft/client/player/LocalPlayer;getYRot()F"'],
    ['target = "Lnet/minecraft/client/player/LocalPlayer;getPitch()F"', 'target = "Lnet/minecraft/client/player/LocalPlayer;getXRot()F"'],
    ['target = "Lnet/minecraft/client/player/LocalPlayer;isOnGround()Z"', 'target = "Lnet/minecraft/client/player/LocalPlayer;onGround()Z"'],
    ['target = "Lnet/minecraft/client/player/LocalPlayer;getEntityPos()Lnet/minecraft/world/phys/Vec3;"', 'target = "Lnet/minecraft/client/player/LocalPlayer;position()Lnet/minecraft/world/phys/Vec3;"'],
    ['target = "Lnet/minecraft/client/player/LocalPlayer;isBlockedFromSprinting()Z"', 'target = "Lnet/minecraft/client/player/LocalPlayer;isSlowDueToUsingItem()Z"'],
    ['target = "Lnet/minecraft/client/player/LocalPlayer;getActiveItemSpeedMultiplier()F"', 'target = "Lnet/minecraft/client/player/LocalPlayer;itemUseSpeedMultiplier()F"'],
    ['target = "Lnet/minecraft/client/player/LocalPlayer;shouldSlowDown()Z"', 'target = "Lnet/minecraft/client/player/LocalPlayer;isMovingSlowly()Z"'],
    [/target = "Lnet\/minecraft\/client\/player\/LocalPlayer;hasVehicle\(\)Z"/g, 'target = "Lnet/minecraft/client/player/LocalPlayer;isPassenger()Z"'],
    ['method = "tickMovement"', 'method = "aiStep"'],
    ['method = "getCrosshairTarget"', 'method = "raycastHitResult"'],
  ]],
];

for (const [file, pairs] of EDITS) {
  const path = ROOT + file;
  let text = readFileSync(path, 'utf8');
  let changed = 0;
  for (const [oldS, newS] of pairs) {
    let n;
    if (oldS instanceof RegExp) {
      const before = text;
      text = text.replace(oldS, newS);
      n = before === text ? 0 : 1;
      // count actual matches
      n = (before.match(oldS) || []).length;
    } else {
      const parts = text.split(oldS);
      n = parts.length - 1;
      text = parts.join(newS);
    }
    if (n === 0) console.log('MISS', file, JSON.stringify(oldS.toString ? oldS.source : oldS));
    else changed += n;
  }
  writeFileSync(path, text);
  console.log('OK', file, changed, 'replacements');
}
