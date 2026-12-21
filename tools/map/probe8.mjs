import { readFileSync } from 'node:fs';
const M = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/members-26.3.json', 'utf8'));
const PL = 'net.minecraft.core.Direction$Plane';
console.log('Plane fields:', M[PL]?.fields.map(f => f[0] + ':' + f[1]));
console.log('Plane methods:', M[PL]?.methods.map(x => x[0] + '(' + x[1] + ')').join(' | '));
console.log('Level getHeight:', M['net.minecraft.world.level.Level']?.methods.filter(x => /getHeight|getDepth/i.test(x[0])).slice(0, 6));
const hm = M['net.minecraft.world.level.levelgen.Heightmap'];
console.log('Heightmap:', hm ? hm.methods.filter(x => /get|Height/i.test(x[0])).slice(0, 8) : 'none');
// 1.21.11: does Direction$Axis have HORIZONTAL? check via client.txt
const lines = readFileSync(process.env.MOJMAP_TXT || 'C:/Users/akash/AppData/Local/Temp/opencode/maps/mojmap-1.21.11.txt', 'utf8').split(/\r?\n/);
let cur = null, found = [];
for (const raw of lines) {
  const l = raw.trim();
  const cls = l.match(/^([\w.$]+)\s+->\s+/);
  if (cls) { cur = cls[1]; continue; }
  if (cur === 'net.minecraft.core.Direction$Axis' && /HORIZONTAL|VERTICAL/.test(l)) found.push(l);
}
console.log('1.21.11 Axis HORIZONTAL:', found);
