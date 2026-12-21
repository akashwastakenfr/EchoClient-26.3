import { readFileSync, writeFileSync } from 'node:fs';
let s = readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/parse-errors.mjs', 'utf8');
const re = /  \/\/ resolve candidate yarn owner classes[\s\S]*?if \(!owners\.size\) continue;\n\n  const tableKey = kind === 'method' \? 'm' : 'f';\n  const candidates = new Set\(\);\n  let haveMap = false;\n  for \(const y of owners\) \{[\s\S]*?\n  \}\n/g;
const repl = "  const { haveMap, candidates } = memberCandidates(kind, name, sigArgs, [...typeNames]);\n";
const count = (s.match(re) || []).length;
console.log('sites found:', count);
s = s.replace(re, repl);
writeFileSync('C:/Users/akash/EchoClient-26.3/tools/map/parse-errors.mjs', s);
