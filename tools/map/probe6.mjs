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
p('net.minecraft.world.level.chunk.status...skip', 'NEVERMATCH', 'noop');
console.log('Registry getKey:', M['net.minecraft.core.Registry']?.methods.filter(x => /getKey|getResourceKey|Optional/.test(x[0])).slice(0, 6));
console.log('RegistryAccess all:', M['net.minecraft.core.RegistryAccess']?.methods.map(x => x[0] + '(' + x[1] + ')').join(' | '));
console.log('InteractionResult nested:', keys.filter(k => k.includes('InteractionResult')));
const ir = keys.filter(k => /InteractionResult\$SwingSource/.test(k));
if (ir[0]) console.log('SwingSource fields:', M[ir[0]].fields.map(f => f[0]).join(', '));
p('net.minecraft.world.level.Level', 'getTopY|Heightmap|getY|top', 'Level topY');
console.log('Heightmap classes:', keys.filter(k => /Heightmap/.test(k) && !k.includes('$')));
console.log('Lighting classes:', keys.filter(k => /Lighting/.test(k)));
console.log('Textures classes:', keys.filter(k => /blaze3d\.(textures|pipeline)\./.test(k)).slice(0, 12));
p('net.minecraft.world.level.Level', 'isAir|Air', 'Level air2');
const oa = M['net.minecraft.world.level.material.FlowingFluid'];
console.log('noop2:', !!oa);
p('net.minecraft.world.level.Level', 'Xa|getX|getDelta|relative', 'Level Xa');
