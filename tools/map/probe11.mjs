import { readFileSync } from 'node:fs';
const M = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/members-26.3.json', 'utf8'));
const keys = Object.keys(M);
const p = (fq, pat, l) => {
  const c = M[fq];
  console.log('==', l || fq);
  if (!c) { console.log('  MISSING'); return; }
  const re = new RegExp(pat);
  for (const x of c.methods) if (re.test(x[0])) console.log('  ' + x[0] + '(' + x[1] + ') -> ' + x[2]);
  for (const f of c.fields) if (re.test(f[0])) console.log('  FIELD ' + f[0] + ' : ' + f[1]);
};
console.log('FormattedText-ish:', keys.filter(k => /FormattedText|FormattedCharSequence/.test(k)));
p('net.minecraft.world.level.CardinalLighting$Type', 'ITEMS|3D|FLAT', 'CardinalLighting$Type');
p('com.mojang.blaze3d.platform.Lighting', 'ITEMS|setup|Type|flat', 'Lighting 26.3');
p('net.minecraft.client.gui.Gui', 'ChatComponent|chatComponent|Chat', 'Gui chatComponent');
p('net.minecraft.client.renderer.GameRenderer', 'submit|Submit|Storage', 'GameRenderer submit');
p('net.minecraft.world.entity.projectile.FireworkRocketEntity', 'Stack|Item|firework', 'FireworkRocketEntity');
p('com.mojang.blaze3d.platform.InputConstants', 'translation|Translation|Key|key', 'InputConstants');
p('net.minecraft.world.level.Level', '\\bY\\b|minY|getMin|MinBuild|Bottom', 'Level Y');
p('net.minecraft.core.BlockPos', 'findClosest|closest|Closest', 'BlockPos closest');
p('net.minecraft.client.Minecraft', 'uuid|Uuid|UUID|NameAndId', 'Minecraft uuid');
console.log('VecDelta:', M['net.minecraft.network.protocol.game.VecDelta']?.methods.map(x => x[0] + ' -> ' + x[2]).join(' | '));
console.log('VecDelta fields:', M['net.minecraft.network.protocol.game.VecDelta']?.fields.map(f => f[0] + ':' + f[1]).join(' | '));
console.log('Firework classes:', keys.filter(k => /Firework/.test(k) && !k.includes('$')));
console.log('RegistryLookup:', keys.filter(k => k.includes('RegistryLookup')));
const rl = keys.filter(k => k === 'net.minecraft.core.HolderLookup$RegistryLookup');
if (rl[0]) console.log('RegistryLookup methods:', M[rl[0]].methods.filter(x => /get|Optional/.test(x[0])).slice(0, 8));
