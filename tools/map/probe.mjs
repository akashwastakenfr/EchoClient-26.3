// Research helper: given a symbol name and a 26.3 class, print likely matches.
// Usage: node probe.mjs <memberName> <MoClassSimpleOrFq> [argCount]
import { readFileSync } from 'node:fs';

const [name, cls, argc] = process.argv.slice(2);
const M = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/members-26.3.json', 'utf8'));
const HIER = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/hierarchy.json', 'utf8'));

let fq = cls.includes('.') ? cls : Object.keys(M).find(k => k.split('.').pop() === cls && !k.includes('$'));
if (!fq) { console.log('class not found:', cls); process.exit(1); }

const seen = new Set();
let cur = fq, depth = 0;
while (cur && depth++ < 6 && !seen.has(cur)) {
  seen.add(cur);
  const c = M[cur];
  if (c) {
    console.log('== ' + cur);
    for (const [n, params, ret] of c.methods) {
      if (n === name || (argc === undefined ? n.toLowerCase().includes(name.toLowerCase()) : n === name && params.split(',').length === +argc + (params ? 0 : 1)))
        console.log(`  ${n}(${params}) -> ${ret}`);
    }
    for (const [n, type] of c.fields) {
      if (n.toLowerCase().includes(name.toLowerCase())) console.log(`  FIELD ${n} : ${type}`);
    }
  }
  cur = HIER[cur]?.sup;
}
