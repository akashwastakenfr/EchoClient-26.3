// Targeted rewrites round 7 (narrow).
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

  // Entity.getRotationVector(pitch, yaw) removed -> Vec3.directionFromRotation
  text = text.replace(/(?:client\.player|player|entity)\.getRotationVector\(([^;()]*?),([^;()]*?)\)/g,
    'net.minecraft.world.phys.Vec3.directionFromRotation($1,$2)');
  // LivingEntity.swing(hand) -> swing(hand, SwingAnimation.DEFAULT, false)
  text = text.replace(/\.swing\((client\.player|player|this|\w*[Hh]and)\)/g, '.swing($1, SwingAnimation.DEFAULT, false)');
  if (/SwingAnimation\.DEFAULT/.test(text)) {
    text = ensureImport(text, 'net.minecraft.world.item.component.SwingAnimation');
  }
  // entityInteractionRange() now returns double; drop chained helpers
  text = text.replace(/\.entityInteractionRange\(\)\.getEffectiveMaxRange\((\w+)\)/g, '.entityInteractionRange()');

  if (text !== orig) {
    writeFileSync(file, text, 'utf8');
    changed++;
    log.push(file.split(/src[\\\/]main[\\\/]java[\\\/]/)[1]);
  }
}
console.log('files changed:', changed);
log.forEach(f => console.log(' ', f));
