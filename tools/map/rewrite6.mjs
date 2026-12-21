// Targeted rewrites round 6.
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

  // corrupted double rename from an earlier pass
  text = text.replace(/\bjumpFromGroundFromGround\b/g, 'jumpFromGround');
  // InterpolationHandler.position() -> target().position()
  text = text.replace(/interpolator\.position\(\)/g, 'interpolator.target().position()');
  // TotemHand environment attributes: force the Reader overload
  text = text.replace(/client\.level\.environmentAttributes\(\)\.getAttributeValue\(/g,
    '((net.minecraft.world.attribute.EnvironmentAttributeReader) client.level.environmentAttributes()).getValue(');

  if (text !== orig) {
    writeFileSync(file, text, 'utf8');
    changed++;
    log.push(file.split(/src[\\\/]main[\\\/]java[\\\/]/)[1]);
  }
}
console.log('files changed:', changed);
log.forEach(f => console.log(' ', f));
