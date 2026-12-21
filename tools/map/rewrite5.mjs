// Targeted rewrites round 5: chat hud access, imports for new constant classes.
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

// ensures an import exists in a file
function ensureImport(text, fqn) {
  if (text.includes('import ' + fqn + ';')) return text;
  const m = text.match(/^package\s+[\w.]+;\s*\r?\n/m);
  if (!m) return text;
  const idx = m.index + m[0].length;
  return text.slice(0, idx) + 'import ' + fqn + ';\n' + text.slice(idx);
}

let changed = 0;
const log = [];
for (const file of walk(ROOT)) {
  let text = readFileSync(file, 'utf8');
  const orig = text;

  // CharacterEvent has no modifiers in 26.3 (only in files that import it)
  if (/import net\.minecraft\.client\.input\.CharacterEvent;/.test(text)) {
    text = text.replace(/input\.modifiers\(\)/g, '0 /* modifiers unavailable on 26.3 CharacterEvent */');
  }
  // gui chat: 26.3 moved the chat component to Hud
  text = text.replace(/\.gui\.getChat\(\)/g, '.gui.hud.getChat()');
  // KeyEvent.hasShift() -> GLFW modifier bit (KeyEvent carries GLFW modifier bits)
  text = text.replace(/(\w+)\.hasShift\(\)/g, '($1.modifiers() & org.lwjgl.glfw.GLFW.GLFW_MOD_SHIFT) != 0');

  // imports for the new constants classes (rewrite-calls introduced usages)
  if (/\bEntityTypes\./.test(text) && !/interface EntityTypes|class EntityTypes/.test(text)) {
    text = ensureImport(text, 'net.minecraft.world.entity.EntityTypes');
  }
  if (/\bBlockEntityTypes\./.test(text)) {
    text = ensureImport(text, 'net.minecraft.world.level.block.entity.BlockEntityTypes');
  }
  if (/\bTextureFormat\b/.test(text) && /com\.mojang\.renderpearl/.test(text) === false && /renderpearl/.test(text) === false && /import com\.mojang\.blaze3d\.textures\.TextureFormat;/.test(text) === false && /\bTextureFormat\./.test(text)) {
    text = ensureImport(text, 'com.mojang.renderpearl.api.textures.TextureFormat');
  }

  if (text !== orig) {
    writeFileSync(file, text, 'utf8');
    changed++;
    log.push(file.split(/src[\\\/]main[\\\/]java[\\\/]/)[1]);
  }
}
console.log('files changed:', changed);
log.forEach(f => console.log(' ', f));
