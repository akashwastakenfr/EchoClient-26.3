import { readFileSync, writeFileSync } from 'node:fs';
let s = readFileSync('tools/map/gen-members.mjs', 'utf8');
s = s.replace("execFileSync('javap', ['-cp', JAR", "execFileSync('javap', ['-p', '-cp', JAR");
s = s.replace(/OUT_JSON/g, 'OUT_JSON2');
writeFileSync('tools/map/gen-members-p.mjs', s);
console.log('written');
