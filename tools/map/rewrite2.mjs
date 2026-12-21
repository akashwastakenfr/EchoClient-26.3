// Targeted rewrites round 2: component API + input grabbing.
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

  // stack.isOf(Items.X) -> stack.getItem() == Items.X
  text = text.replace(/\.isOf\(/g, '.getItem() == ');
  // stack.contains(DataComponents.X) -> stack.has(DataComponents.X)
  text = text.replace(/\.contains\((DataComponents|net\.minecraft\.core\.component\.DataComponents)\./g, '.has($1.');
  // InputConstants.grabOrReleaseMouse(w, GLFW.GLFW_CURSOR_NORMAL, x, y) -> InputConstants.releaseMouse(w, x, y)
  text = text.replace(/InputConstants\.grabOrReleaseMouse\(([^,]+),\s*GLFW\.GLFW_CURSOR_NORMAL,\s*/g, 'InputConstants.releaseMouse($1, ');

  if (text !== orig) {
    writeFileSync(file, text, 'utf8');
    changed++;
    log.push(file.split(/src[\\\/]main[\\\/]java[\\\/]/)[1]);
  }
}
console.log('files changed:', changed);
log.forEach(f => console.log(' ', f));
