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

const files = walk(SRC);
let fixed = 0;
for (const f of files) {
  let t = readFileSync(f, 'utf8');
  const before = t;
  // own field decl that got mangled: `... Minecraft CLIENT() = Minecraft.getInstance();`
  t = t.replace(/(private|protected|public)?\s*static final Minecraft CLIENT\(\) = Minecraft\.getInstance\(\);/,
      '$1 static Minecraft CLIENT() {\n        return Minecraft.getInstance();\n    }');
  if (t !== before) { writeFileSync(f, t); fixed++; console.log('fixed decl:', f.replace(/\\/g, '/').replace(SRC.replace(/\\/g, '/') + '/', '')); }
}
console.log('fixed', fixed);
