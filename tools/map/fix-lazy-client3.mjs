import { readFileSync, writeFileSync, readdirSync, statSync } from 'node:fs';
import { join } from 'node:path';

const SRC = 'C:/Users/akash/EchoClient-26.3/src/main/java';

function walk(d, out = []) {
  for (const e of readdirSync(d)) {
    const p = join(d, e);
    if (statSync(p).isDirectory()) walk(p, out);
    else if (p.endsWith('.java')) out.push(p);
  }
  return out;
}

let n = 0;
for (const f of walk(SRC)) {
  const norm = f.replace(/\\/g, '/');
  let t = readFileSync(f, 'utf8');
  const before = t;

  if (norm.endsWith('/gfx/TextureResources.java')) {
    t = t.replace(/\bCLIENT\b(?!\s*\()/g, 'CLIENT()');
  } else if (/implements[^{]*MinecraftAccess/.test(t)) {
    // qualify bare CLIENT() calls with the interface (static interface methods are not inherited)
    t = t.replace(/(?<![.\w])CLIENT\(\)(?!\s*\{)/g, 'MinecraftAccess.CLIENT()');
    // don't qualify the method declaration if any
    t = t.replace(/MinecraftAccess\.CLIENT\(\)\s*\{\s*\n\s*return Minecraft\.getInstance\(\);/, 'CLIENT() {\n        return Minecraft.getInstance();');
    if (/MinecraftAccess\.CLIENT\(\)/.test(t) && !/import dev\.dov\.hack\.echo\.client\.MinecraftAccess;/.test(t)) {
      t = t.replace(/^(import [\w.]+;$)/m, 'import dev.dov.hack.echo.client.MinecraftAccess;\n$1');
    }
  }
  if (t !== before) { writeFileSync(f, t); n++; }
}
console.log('fixed', n);
