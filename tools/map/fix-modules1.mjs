import { readFileSync, writeFileSync, readdirSync } from 'node:fs';
import { join } from 'node:path';

const ROOT = 'C:/Users/akash/EchoClient-26.3/src/main/java/dev/dov/hack/echo/client';

function walk(dir, out = []) {
  for (const e of readdirSync(dir, { withFileTypes: true })) {
    const p = join(dir, e.name);
    if (e.isDirectory()) walk(p, out);
    else if (p.endsWith('.java')) out.push(p);
  }
  return out;
}

function addImport(t, imp) {
  if (t.includes(imp)) return t;
  // insert after package line
  return t.replace(/^(package [^;]+;\s*)/, `$1\n${imp}\n`);
}

let changedFiles = 0;
const files = [...walk(ROOT + '/modules'), ...walk(ROOT + '/runtime'), ...walk(ROOT + '/keyboard'), ROOT + '/EchoClient.java'];
for (const f of files) {
  let t = readFileSync(f, 'utf8');
  const orig = t;
  let needSwing = false;
  let needVec3 = false;

  // entity.getRotationVector(pitch, yaw) -> Vec3.directionFromRotation(pitch, yaw)
  t = t.replace(/\b(?:[A-Za-z_][A-Za-z0-9_]*\.)*[A-Za-z_][A-Za-z0-9_]*\.getRotationVector\(([^(),]+),\s*([^()]+)\)/g, (m, a, b) => {
    needVec3 = true;
    return `Vec3.directionFromRotation(${a}, ${b})`;
  });

  // .swing(hand) -> .swing(hand, SwingAnimation.DEFAULT, false)
  t = t.replace(/\.swing\(([^(),]+)\)/g, (m, hand) => {
    needSwing = true;
    return `.swing(${hand}, SwingAnimation.DEFAULT, false)`;
  });

  if (needVec3) t = addImport(t, 'import net.minecraft.world.phys.Vec3;');
  if (needSwing) t = addImport(t, 'import net.minecraft.world.item.component.SwingAnimation;');

  if (f.endsWith('EchoClient.java')) {
    t = t.replace('public void reload(ResourceManager resources)', 'public void onResourceManagerReload(ResourceManager resources)');
  }
  if (f.endsWith('InputKey.java')) {
    t = t.replace('.getLocalizedText().getString()', '.getDisplayName().getString()');
  }
  if (t !== orig) {
    writeFileSync(f, t);
    changedFiles++;
    console.log('fixed', f.replace(/^.*client\//, ''));
  }
}
console.log('changed', changedFiles);
