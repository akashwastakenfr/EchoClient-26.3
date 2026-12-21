// Extracts the superclass hierarchy for every class in the 26.3 client jar
// using batched javap. Output: tools/map/hierarchy.json  { class: superOrInterfaces }
import { execFileSync } from 'node:child_process';
import { writeFileSync, readFileSync } from 'node:fs';

const JAR = process.env.MC_JAR;
const OUT = 'C:/Users/akash/EchoClient-26.3/tools/map/hierarchy.json';

// list all classes
let all = execFileSync('jar', ['--list', '--file', JAR], { maxBuffer: 1 << 28 }).toString().split(/\r?\n/)
  .filter(n => n.endsWith('.class') && !n.includes('$') && !n.startsWith('META-INF') && !n.includes('://'))
  .map(n => n.slice(0, -6).replace(/\//g, '.'));
console.log('classes:', all.length);

const hierarchy = {};
const BATCH = 400;
for (let i = 0; i < all.length; i += BATCH) {
  const batch = all.slice(i, i + BATCH);
  let out;
  try {
    out = execFileSync('javap', ['-cp', JAR, ...batch], { maxBuffer: 1 << 28 }).toString();
  } catch (e) { out = e.stdout ? e.stdout.toString() : ''; }
  // parse blocks: "public class X extends Y implements A,B"
  const cls = /^((?:public |final |abstract |sealed |non-sealed )*)(class|interface|enum|record)\s+([\w.$]+)(?:<.*?>)?\s*(?:extends\s+([\w.$]+(?:<.*?>)?))?\s*(?:implements\s+([\w.$,\s<>]+?))?\s*\{?/gm;
  let m;
  while ((m = cls.exec(out)) !== null) {
    const fq = m[3];
    const sup = m[4] ? m[4].split('<')[0] : null;
    const itf = m[5] ? m[5].split(',').map(s => s.trim().split('<')[0]).filter(s => s && s !== fq) : [];
    hierarchy[fq] = { kind: m[2], sup, itf };
  }
  if (i % 4000 === 0) console.log('progress', i);
}
writeFileSync(OUT, JSON.stringify(hierarchy));
console.log('hierarchy entries:', Object.keys(hierarchy).length);
