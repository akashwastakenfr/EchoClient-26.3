// Targeted rewrites round 3.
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

  // nested class access via outer.Type that the class-map could not touch
  text = text.replace(/\bHeightmap\.Type\b/g, 'Heightmap.Types');
  text = text.replace(/\bDirection\.Axis\.(HORIZONTAL|VERTICAL)\b/g, 'Direction.Plane.$1');
  // Registry.getKey(entry).orElse(...) -> getResourceKey(entry).orElse(...)
  text = text.replace(/\.getKey\(([^()]*)\)\.orElse\(/g, '.getResourceKey($1).orElse(');
  // options.hideGui -> gui.hud.isHidden()
  text = text.replace(/\.options\.hideGui\b/g, '.gui.hud.isHidden()');

  if (text !== orig) {
    writeFileSync(file, text, 'utf8');
    changed++;
    log.push(file.split(/src[\\\/]main[\\\/]java[\\\/]/)[1]);
  }
}
console.log('files changed:', changed);
log.forEach(f => console.log(' ', f));
