import { readFileSync, writeFileSync } from 'node:fs';
const s = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', 'utf8'));

s.members['com.mojang.blaze3d.platform.InputConstants$Type'] = { f: { KEYSYM: 'KEYBOARD' } };
Object.assign(s.members['net.minecraft.world.entity.Entity'].m, {
  'getEyePos()': 'getEyePosition',
  'streamSelfAndPassengers()': 'getSelfAndPassengers',
});
s.members['net.minecraft.world.entity.projectile.ProjectileUtil'] = {
  m: { raycast: 'getEntityHitResult', getEntityCollision: 'getEntityHitResult' },
};
s.members['net.minecraft.world.effect.MobEffect'] = { m: { 'isInstantenous()': 'isInstantaneous' } };
s.members['net.minecraft.world.entity.player.Player'] =
  { ...(s.members['net.minecraft.world.entity.player.Player'] || {}), m: { ...(s.members['net.minecraft.world.entity.player.Player']?.m || {}), 'getNameForScoreboard()': 'getScoreboardName' } };
s.members['net.minecraft.client.multiplayer.ClientPacketListener'] = {
  m: { 'getPlayerListEntry(UUID)': 'getPlayerInfo', 'getPlayerListEntry()': 'getPlayerInfo' },
};
s.classes['com.mojang.blaze3d.textures.TextureFormat'] = 'com.mojang.renderpearl.api.textures.TextureFormat';
s.classes['com.mojang.blaze3d.pipeline.Lighting'] = null; // investigate separately

writeFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', JSON.stringify(s, null, 2));
console.log('manual updated');
