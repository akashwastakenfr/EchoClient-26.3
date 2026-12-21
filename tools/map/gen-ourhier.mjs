// Builds a hierarchy map for OUR classes (from source 'extends' clauses) so
// member resolution can walk into MC superclasses.
import { readFileSync, writeFileSync, readdirSync } from 'node:fs';
import { join } from 'node:path';

const ROOT = 'C:/Users/akash/EchoClient-26.3/src/main/java';
const OUT = 'C:/Users/akash/EchoClient-26.3/tools/map/our-hierarchy.json';

function walk(dir, out = []) {
  for (const e of readdirSync(dir, { withFileTypes: true })) {
    const p = join(dir, e.name);
    if (e.isDirectory()) walk(p, out);
    else if (p.endsWith('.java')) out.push(p);
  }
  return out;
}

const hier = {};
for (const file of walk(ROOT)) {
  const text = readFileSync(file, 'utf8');
  const pkg = (text.match(/^package\s+([\w.]+);/m) || [])[1];
  if (!pkg) continue;
  const cls = file.slice(ROOT.length + 1, -5).replace(/\\/g, '/').split('/').pop();
  const fq = pkg + '.' + cls;
  const m = text.match(/(?:class|interface|enum|record)\s+\w+(?:<[^>]*>)?\s+extends\s+([\w.]+)/);
  if (m) {
    let sup = m[1].trim();
    if (!sup.includes('.')) {
      // try import
      const imp = text.match(new RegExp(`import\\s+([\\w.]+\\.${sup});`));
      sup = imp ? imp[1] : fq.replace(/\.[^.]+$/, '') + '.' + sup;
    }
    hier[fq] = { sup };
  }
}
writeFileSync(OUT, JSON.stringify(hier));
console.log('our hierarchy entries:', Object.keys(hier).length);
