import { readFileSync, writeFileSync } from 'node:fs';
const base = 'C:/Users/akash/EchoClient-26.3/src/main/java/dev/dov/hack/echo/client/';

function patch(rel, edits) {
  const f = base + rel;
  let t = readFileSync(f, 'utf8');
  for (const [oldS, newS] of edits) {
    if (!t.includes(oldS)) {
      console.log('MISSING in', rel, ':', oldS.slice(0, 80).replace(/\n/g, '\\n'));
      continue;
    }
    t = t.split(oldS).join(newS);
  }
  writeFileSync(f, t);
  console.log('patched', rel);
}

patch('modules/impl/render/AimVisualizer.java', [
  ['direction.multiply(range.effectiveMinRange(client.player))', 'direction.scale(range.effectiveMinRange(client.player))'],
  ['direction.multiply(range.effectiveMaxRange(client.player)', 'direction.scale(range.effectiveMaxRange(client.player)'],
  ['AABB search = AABB.of(minimum, hitboxMargin, hitboxMargin, hitboxMargin)\n                .stretch(maximum.subtract(minimum)).expand(1.0);',
   'AABB search = new AABB(\n                minimum.x - hitboxMargin / 2.0, minimum.y - hitboxMargin / 2.0, minimum.z - hitboxMargin / 2.0,\n                minimum.x + hitboxMargin / 2.0, minimum.y + hitboxMargin / 2.0, minimum.z + hitboxMargin / 2.0)\n                .expandTowards(maximum.subtract(minimum)).inflate(1.0);'],
]);

patch('modules/impl/world/AttributeMine.java', [
  ['import net.minecraft.core.BlockPos;', 'import net.minecraft.core.BlockPos;\nimport net.minecraft.core.registries.Registries;'],
]);

patch('modules/impl/world/AutoTool.java', [
  ['import net.minecraft.core.BlockPos;', 'import net.minecraft.core.BlockPos;\nimport net.minecraft.core.registries.Registries;'],
]);

patch('modules/impl/combat/AutoAnchor.java', [
  ['support.offset(hit.getDirection())', 'support.relative(hit.getDirection())'],
  ['BlockPos.ofFloored(playerCenter.add(direction.scale(step * 0.95)))', 'BlockPos.containing(playerCenter.add(direction.scale(step * 0.95)))'],
  ['client.player.getRotationVector(effectivePitch(), effectiveYaw()).multiply(client.player.blockInteractionRange())', 'Vec3.directionFromRotation(effectivePitch(), effectiveYaw()).scale(client.player.blockInteractionRange())'],
]);

patch('modules/impl/combat/AutoCart.java', [
  ['client.player.blockPosition().offset(Direction.getApproximateNearest(towardRail.x, 0.0, towardRail.z))', 'client.player.blockPosition().relative(Direction.getApproximateNearest(towardRail.x, 0.0, towardRail.z))'],
]);

patch('modules/impl/combat/AutoCrystal.java', [
  ['position.offset(hit.getDirection())', 'position.relative(hit.getDirection())'],
]);

patch('modules/impl/utility/AutoTrap.java', [
  ['rotationVector(rotation.yaw(), rotation.pitch()).multiply(client.player.blockInteractionRange())', 'rotationVector(rotation.yaw(), rotation.pitch()).scale(client.player.blockInteractionRange())'],
  ['Comparator.comparingDouble(client.player::squaredDistanceTo)', 'Comparator.comparingDouble(entity -> client.player.distanceToSqr(entity))'],
  ['BlockPos.stream(entity.getBoundingBox().contract(1.0E-4))', 'BlockPos.betweenClosedStream(entity.getBoundingBox().deflate(1.0E-4))'],
]);

patch('modules/impl/combat/Backtrack.java', [
  ['import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;', 'import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;\nimport net.minecraft.network.protocol.game.VecDeltaCodec;'],
  [`            if (entity != null && entity.getId() == trackedTarget.getId()) {\n                serverTargetPosition = new Vec3(\n                        Packets.applyRelativeDelta(serverTargetPosition.x, relative.getXa()), Packets.applyRelativeDelta(serverTargetPosition.y, relative.getYa()), Packets.applyRelativeDelta(serverTargetPosition.z, relative.getZa()));\n            }`,
   `            if (entity != null && entity.getId() == trackedTarget.getId()) {\n                VecDeltaCodec codec = new VecDeltaCodec();\n                codec.setBase(serverTargetPosition);\n                serverTargetPosition = relative.getPositionDelta().decode(codec).endPosition();\n            }`],
  ['serverTargetPosition = position.values().position();', 'serverTargetPosition = position.position().endPosition();'],
]);

patch('modules/impl/combat/Criticals.java', [
  ['ServerboundMovePlayerPacket.PositionAndOnGround(', 'ServerboundMovePlayerPacket.Pos('],
]);

patch('modules/impl/combat/Displace.java', [
  ['BlockPos hazard = BlockPos.findClosest(origin, HAZARD_HORIZONTAL_RANGE, HAZARD_VERTICAL_RANGE, pos -> isHazard(pos, origin.getY())).orElse(null);',
   `BlockPos hazard = null;\n            double bestHazardDistance = Double.MAX_VALUE;\n            for (int dx = -HAZARD_HORIZONTAL_RANGE; dx <= HAZARD_HORIZONTAL_RANGE; dx++) {\n                for (int dz = -HAZARD_HORIZONTAL_RANGE; dz <= HAZARD_HORIZONTAL_RANGE; dz++) {\n                    if (Math.abs(dx) + Math.abs(dz) > HAZARD_HORIZONTAL_RANGE) continue;\n                    for (int dy = -HAZARD_VERTICAL_RANGE; dy <= HAZARD_VERTICAL_RANGE; dy++) {\n                        BlockPos candidate = origin.offset(dx, dy, dz);\n                        if (!isHazard(candidate, origin.getY())) continue;\n                        double distance = candidate.distSqr(origin);\n                        if (distance < bestHazardDistance) {\n                            bestHazardDistance = distance;\n                            hazard = candidate;\n                        }\n                    }\n                }\n            }`],
  ['Vec3 look = client.player.getRotationVector(client.player.getXRot(), client.player.getYRot());', 'Vec3 look = Vec3.directionFromRotation(client.player.getXRot(), client.player.getYRot());'],
  ['look.multiply(AttackRangeProperties.getEffectiveMaxRange(client.player))', 'look.scale(AttackRangeProperties.getEffectiveMaxRange(client.player))'],
]);

patch('modules/impl/render/ItemESP.java', [
  ['selected.stream().map(registry::get).filter(Objects::nonNull)', 'selected.stream().map(registry::getValue).filter(Objects::nonNull)'],
]);

patch('modules/impl/render/Xray.java', [
  ['BlockPos.Mutable neighbor = new BlockPos.Mutable();', 'BlockPos.MutableBlockPos neighbor = new BlockPos.MutableBlockPos();'],
  ['Block.shouldDrawSide(state, world.getBlockState(neighbor.set(position, side)), side)', 'Block.shouldRenderFace(state, world.getBlockState(neighbor.setWithOffset(position, side)), side)'],
]);

patch('modules/impl/utility/MLG.java', [
  ['client.player.getRotationVector(0.0F, client.player.getYRot())', 'Vec3.directionFromRotation(0.0F, client.player.getYRot())'],
]);

patch('modules/impl/combat/Piercing.java', [
  ['player.getViewVector(1.0F).multiply(attackRayLength(player))', 'player.getViewVector(1.0F).scale(attackRayLength(player))'],
  ['player.getViewVector(1.0F).multiply(player.blockInteractionRange())', 'player.getViewVector(1.0F).scale(player.blockInteractionRange())'],
  [`            if (!ray.player().entityInteractionRange().isWithinRange(ray.player(), position)) {\n                continue;\n            }`,
   `            double interactionRange = ray.player().entityInteractionRange();\n            if (ray.start().distanceToSqr(position) > interactionRange * interactionRange) {\n                continue;\n            }`],
]);

patch('modules/impl/combat/XBow.java', [
  ['targetHitPosition = Vec3.add(target, 0.5, 0.35, 0.5);', 'targetHitPosition = new Vec3(target.getX() + 0.5, target.getY() + 0.35, target.getZ() + 0.5);'],
  ['targetHitPosition = Vec3.add(target, 0.5 + bestDirection.getStepX() * 0.3, 0.35, 0.5 + bestDirection.getStepZ() * 0.3);', 'targetHitPosition = new Vec3(target.getX() + 0.5 + bestDirection.getStepX() * 0.3, target.getY() + 0.35, target.getZ() + 0.5 + bestDirection.getStepZ() * 0.3);'],
  ['BlockPos.ofFloored(eye.add(direction.scale(along)))', 'BlockPos.containing(eye.add(direction.scale(along)))'],
  ['cart.getBoundingBox().contract(CART_INSET).raycast(start, end)', 'cart.getBoundingBox().deflate(CART_INSET).raycast(start, end)'],
]);

patch('modules/impl/utility/AntiTrapTargeting.java', [
  ['player.getBoundingBox().stretch(look.scale(entityRayLength)).expand(1.0, 1.0, 1.0)', 'player.getBoundingBox().expandTowards(look.scale(entityRayLength)).inflate(1.0, 1.0, 1.0)'],
]);

patch('modules/impl/internals/Protect.java', [
  ['client.playerSkinRenderCache().getFuture(ResolvableProfile.createUnresolved(profileName))', 'client.playerSkinRenderCache().lookup(ResolvableProfile.createUnresolved(profileName))'],
  ['.ifPresent(entry -> event.textures = entry.textures());', '.ifPresent(entry -> event.textures = entry.playerSkin());'],
]);

patch('modules/impl/internals/Transactions.java', [
  ['Component.translationArg(Concat.sequences(TRANSACTION_PREFIX, Concat.integer(parameter)).toString())', 'Component.literal(Concat.sequences(TRANSACTION_PREFIX, Concat.integer(parameter)).toString())'],
]);

patch('runtime/api/EntityView.java', [
  ['BuiltInRegistries.ENTITY_TYPE.getId(entity.getType()).toString()', 'BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString()'],
]);

patch('runtime/api/ItemStackView.java', [
  ['BuiltInRegistries.ITEM.getId(stack.getItem()).toString()', 'BuiltInRegistries.ITEM.getKey(stack.getItem()).toString()'],
]);

patch('runtime/api/BlockStateView.java', [
  ['BuiltInRegistries.BLOCK.getId(state.getBlock()).toString()', 'BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString()'],
]);

patch('runtime/api/PlayerView.java', [
  ['void swingHand(String hand) { player.swing(parseHand(hand)); }', 'void swingHand(String hand) { player.swing(parseHand(hand), net.minecraft.world.item.component.SwingAnimation.DEFAULT, false); }'],
]);

patch('runtime/api/ChatApi.java', [
  ['client.gui.hud.getChat().addMessage(message);', 'client.gui.hud.getChat().addClientSystemMessage(message);'],
]);
