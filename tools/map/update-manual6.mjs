import { readFileSync, writeFileSync } from 'node:fs';
const s = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', 'utf8'));
const add = (fq, table) => { s.members[fq] = { ...(s.members[fq] || {}), ...table }; };

add('net.minecraft.network.FriendlyByteBuf', { m: { writeEnumConstant: 'writeEnum' } });
add('net.minecraft.world.item.ItemStack', { m: { applyAttributeModifiers: 'forEachModifier' } });
add('net.minecraft.world.entity.projectile.ProjectileUtil', { m: { collectPiercingCollisions: 'getHitEntitiesAlong' } });
add('net.minecraft.world.item.component.ChargedProjectiles', { m: { getItems: 'items' } });
add('net.minecraft.client.Minecraft', { m: { ...(s.members['net.minecraft.client.Minecraft']?.m || {}), isSingleplayer: 'hasSingleplayerServer' } });
add('net.minecraft.client.renderer.GameRenderer', { m: { ...(s.members['net.minecraft.client.renderer.GameRenderer']?.m || {}), getMainCamera: 'mainCamera', getLighting: 'lighting', getFeatureRenderDispatcher: 'featureRenderDispatcher' } });
add('net.minecraft.world.level.Level', { m: { ...(s.members['net.minecraft.world.level.Level']?.m || {}), isClient: 'isClientSide' } });
add('net.minecraft.network.protocol.game.ServerboundContainerClickPacket', { m: { clickType: 'containerInput' } });
add('net.minecraft.world.entity.InterpolationHandler', { m: { position: 'target' } });
add('net.minecraft.client.renderer.LevelRenderer', { m: { allChanged: 'resetLevelRenderData' } });
add('net.minecraft.world.attribute.EnvironmentAttributeSystem', { m: { getAttributeValue: 'getValue' } });
add('net.minecraft.world.item.component.AttackRange', { m: { 'getHitResult(Entity,float,Predicate)': 'getClosesetHit', getHitResult: 'getClosesetHit' } });

writeFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', JSON.stringify(s, null, 2));
console.log('manual v6 written');
