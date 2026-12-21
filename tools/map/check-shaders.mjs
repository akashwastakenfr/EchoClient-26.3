// Verifies every "shaders/..." string referenced in java exists under assets/echo/.
import { readFileSync, readdirSync, statSync, existsSync } from 'node:fs';
import { join } from 'node:path';

const ROOT = 'C:/Users/akash/EchoClient-26.3';
const SRC = ROOT + '/src/main/java';
const RES = ROOT + '/src/main/resources/assets/echo';

function walk(d, out = []) {
  if (!existsSync(d)) return out;
  for (const e of readdirSync(d)) {
    const p = join(d, e);
    if (statSync(p).isDirectory()) walk(p, out);
    else out.push(p);
  }
  return out;
}

const javaFiles = walk(SRC).filter(f => f.endsWith('.java'));
const missing = new Set();
for (const f of javaFiles) {
  const src = readFileSync(f, 'utf8');
  for (const m of src.matchAll(/"((?:shaders|textures|gui)\/[^"]+)"/g)) {
    const p = m[1];
    if (!existsSync(join(RES, p)) && !existsSync(join(RES, p + '.png')) && !existsSync(join(RES, p + '.svg'))
        && !existsSync(join(RES, p + '.wgsl')) && !existsSync(join(RES, p + '.json'))) {
      missing.add(f.split(/[\\/]/).pop() + ' -> ' + p);
    }
  }
}
console.log('missing referenced assets: ' + missing.size);
for (const x of [...missing].slice(0, 30)) console.log('  ' + x);
