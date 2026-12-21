import { readFileSync, writeFileSync, readdirSync } from 'node:fs';
import { join } from 'node:path';
const ROOT = 'C:/Users/akash/EchoClient-26.3/src/main/java/dev/dov/hack/echo/client/modules';
function walk(dir, out = []) {
  for (const e of readdirSync(dir, { withFileTypes: true })) {
    const p = join(dir, e.name);
    if (e.isDirectory()) walk(p, out);
    else if (p.endsWith('.java')) out.push(p);
  }
  return out;
}
const REPL = 'client.level.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(Entity.class), client.player.getBoundingBox().inflate(512.0), e -> true)';
let n = 0;
for (const f of walk(ROOT)) {
  let t = readFileSync(f, 'utf8');
  const o = t;
  t = t.replace(/client\.level\.getEntities\(\)/g, REPL);
  if (t !== o) { writeFileSync(f, t); n++; console.log('fixed', f.split('\\').pop()); }
}
console.log('files', n);
