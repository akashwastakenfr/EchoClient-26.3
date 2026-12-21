import { readFileSync, writeFileSync } from 'node:fs';
const s = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', 'utf8'));
const add = (fq, table) => { s.members[fq] = { ...(s.members[fq] || {}), ...table }; };

add('net.minecraft.client.Minecraft', { m: { ...(s.members['net.minecraft.client.Minecraft']?.m || {}), 'uuidEquals(UUID)': 'isLocalPlayer' } });
add('net.minecraft.world.scores.Scoreboard', { m: { ...(s.members['net.minecraft.world.scores.Scoreboard']?.m || {}), 'getTeam(String)': 'getPlayersTeam' } });
add('com.mojang.blaze3d.platform.InputConstants', { m: { ...(s.members['com.mojang.blaze3d.platform.InputConstants']?.m || {}), 'fromTranslationKey(String)': 'getKey' } });
add('net.minecraft.client.renderer.PostChain', { m: { render: 'process' } });
add('net.minecraft.client.renderer.ShaderManager', { m: { ...(s.members['net.minecraft.client.renderer.ShaderManager']?.m || {}), loadPostEffect: 'getPostChain' } });
add('net.minecraft.world.entity.projectile.FireworkRocketEntity', { m: { getStack: 'getItem' } });
add('net.minecraft.world.item.component.KineticWeapon$Condition', { m: { isSatisfied: 'test' } });
add('net.minecraft.world.entity.player.Player', { m: { ...(s.members['net.minecraft.world.entity.player.Player']?.m || {}), entityAttackRange: 'entityInteractionRange' } });
add('net.minecraft.client.multiplayer.ClientLevel', { m: { ...(s.members['net.minecraft.client.multiplayer.ClientLevel']?.m || {}), 'getBottomY()': 'getMinY', getNonSpectatingEntities: 'getEntitiesOfClass', 'canPlace(BlockState,BlockPos,CollisionContext)': 'canPlace', canPlace: 'canPlace' } });
add('net.minecraft.world.entity.projectile.ProjectileUtil', { m: { getEntityCollision: 'getEntityHitResult' } });
// Scoreboard.getTeam(PlayerEntity)? add bare
add('net.minecraft.world.scores.Scoreboard', { m: { ...(s.members['net.minecraft.world.scores.Scoreboard']?.m || {}), getTeam: 'getPlayersTeam' } });

writeFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', JSON.stringify(s, null, 2));
console.log('manual v3 written');
