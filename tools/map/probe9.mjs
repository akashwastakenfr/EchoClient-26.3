import { readFileSync } from 'node:fs';
const lines = readFileSync('C:/Users/akash/AppData/Local/Temp/opencode/maps/mojmap-1.21.11.txt', 'utf8').split(/\r?\n/);
let cur = null, out = [];
for (const raw of lines) {
  const l = raw.trim();
  const c = l.match(/^([\w.$]+)\s+->\s+/);
  if (c) { cur = c[1]; continue; }
  if (cur === 'net.minecraft.world.InteractionResult$SwingSource') out.push(l);
}
console.log('1.21.11 SwingSource:');
console.log(out.join('\n'));
const M = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/members-26.3.json', 'utf8'));
console.log('26.3 Types MOTION_BLOCKING:', M['net.minecraft.world.level.levelgen.Heightmap$Types']?.fields.filter(f => f[0] === 'MOTION_BLOCKING'));
console.log('26.3 Options hideGui-ish methods:', M['net.minecraft.client.Options']?.methods.filter(x => /hide|Gui/i.test(x[0])).slice(0, 8));
