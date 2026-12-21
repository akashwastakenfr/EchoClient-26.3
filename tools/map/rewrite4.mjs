// Targeted rewrites round 4.
import { readFileSync, writeFileSync, readdirSync } from 'node:fs';
import { join } from 'node:path';

const ROOT = 'C:/Users/akash/EchoClient-26.3/src/main/java';

function walk(dir, out = []) {
  for (const e of readdirSync(dir, { withFileTypes: true })) {
    const p = join(dir, e.name);
    if (e.isDirectory()) walk(p, out);
    else if (p.endsWith('.java')) out.push(p);
  }
  return out;
}

let changed = 0;
const log = [];
for (const file of walk(ROOT)) {
  let text = readFileSync(file, 'utf8');
  const orig = text;

  // Vec3 method references (getX/getY/getZ removed in 26.3)
  text = text.replace(/\bVec3::getX\b/g, 'v -> v.x()');
  text = text.replace(/\bVec3::getY\b/g, 'v -> v.y()');
  text = text.replace(/\bVec3::getZ\b/g, 'v -> v.z()');
  // level.isAirAt(pos) -> level.getBlockState(pos).isAir()
  text = text.replace(/\.isAirAt\(([^()\r\n]*)\)/g, '.getBlockState($1).isAir()');

  if (text !== orig) {
    writeFileSync(file, text, 'utf8');
    changed++;
    log.push(file.split(/src[\\\/]main[\\\/]java[\\\/]/)[1]);
  }
}
console.log('files changed:', changed);
log.forEach(f => console.log(' ', f));
