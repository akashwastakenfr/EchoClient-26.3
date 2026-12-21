// Dumps per-class members of a jar via batched javap.
// Output JSON: { fq: { fields: [[name, type]], methods: [[name, paramsCsv, ret]] } }
import { execFileSync } from 'node:child_process';
import { writeFileSync } from 'node:fs';

const JAR = process.env.MC_JAR;
const OUT = process.env.OUT_JSON2;

let all = execFileSync('jar', ['--list', '--file', JAR], { maxBuffer: 1 << 28 }).toString().split(/\r?\n/)
  .filter(n => n.endsWith('.class') && !n.startsWith('META-INF') && !n.includes('://'))
  .map(n => n.slice(0, -6).replace(/\//g, '.'));
console.log('classes:', all.length);

const members = {};
const BATCH = 300;
for (let i = 0; i < all.length; i += BATCH) {
  const batch = all.slice(i, i + BATCH);
  let out;
  try {
    out = execFileSync('javap', ['-p', '-cp', JAR, ...batch], { maxBuffer: 1 << 28 }).toString();
  } catch (e) { out = (e.stdout || '').toString(); }
  let cur = null;
  for (const raw of out.split(/\r?\n/)) {
    const line = raw.trim();
    const hdr = line.match(/(?:class|interface|enum|record)\s+([\w.$]+)/);
    if (hdr && !line.includes('(') && !raw.startsWith(' ')) { cur = hdr[1]; members[cur] = { fields: [], methods: [] }; continue; }
    if (!cur || !line.endsWith(';') || line.startsWith('Compiled') || line.startsWith('}')) continue;
    const isMethod = line.includes('(');
    if (isMethod) {
      const m = line.match(/^(?:[\w$<>\s,.\[\]?&]+?)\s+([\w$<>]+)\((.*)\);$/) || line.match(/^([\w.$<>]+)\((.*)\);$/);
      if (!m) continue;
      const name = m[1], params = m[2];
      // return type: text before name
      const retMatch = line.match(/^(.*?)[\s*]([\w$<>]+)\(/);
      const ret = m[2] === undefined && m.length === 3 && !retMatch ? 'void' : (retMatch ? retMatch[1].trim().split(/\s+/).pop() : 'void');
      if (name === cur) continue; // constructor
      members[cur].methods.push([name, params.replace(/\s+/g, ' '), ret]);
    } else {
      const m = line.match(/^(?:[\w$<>\s,.\[\]?&]+?)\s+([\w$]+);$/);
      if (!m) continue;
      const typeMatch = line.match(/^(.*?)[\s*][\w$]+;$/);
      const type = typeMatch ? typeMatch[1].trim().split(/\s+/).filter(t => t !== 'final' && !/^(public|private|protected|static|transient|volatile|abstract|synthetic|native|strictfp)$/.test(t)).pop() : '';
      members[cur].fields.push([m[1], type || '']);
    }
  }
  if (i % 6000 === 0) console.log('progress', i);
}
writeFileSync(OUT, JSON.stringify(members));
console.log('member entries:', Object.keys(members).length);
