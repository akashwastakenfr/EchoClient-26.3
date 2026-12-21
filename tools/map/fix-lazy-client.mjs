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
let changed = 0;
for (const f of files) {
  const norm = f.replace(/\\/g, '/');
  let t = readFileSync(f, 'utf8');
  const before = t;

  if (norm.endsWith('/MinecraftAccess.java')) {
    t = t.replace('    Minecraft CLIENT = Minecraft.getInstance();',
        '    static Minecraft CLIENT() {\n        return Minecraft.getInstance();\n    }');
    t = t.replace(/\bCLIENT\.client\(\)/g, 'CLIENT()'); // safety
  } else if (norm.endsWith('/handlers/ClientHandler.java')) {
    t = t.replace('    protected static final Minecraft CLIENT = Minecraft.getInstance();',
        '    protected static Minecraft CLIENT() {\n        return Minecraft.getInstance();\n    }');
  } else if (norm.endsWith('/gfx/TextureResources.java')) {
    t = t.replace('    private static final Minecraft CLIENT = Minecraft.getInstance();',
        '    private static Minecraft CLIENT() {\n        return Minecraft.getInstance();\n    }');
  } else {
    t = t.replace(/\bCLIENT\b(?!\s*\()/g, 'CLIENT()');
  }
  if (t !== before) { writeFileSync(f, t); changed++; }
}
console.log('files changed:', changed);
