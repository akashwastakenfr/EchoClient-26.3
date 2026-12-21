import { readFileSync } from 'node:fs';
const path = process.env.SECTION_DUMP || 'C:/Users/akash/AppData/Local/Temp/sog-263.txt';
const lines = readFileSync(path, 'utf8').split(/\r?\n/);
let cur = '?';
for (const l of lines) {
  const t = l.trim();
  if (/^[A-Za-z].*\(.*\);$/.test(t) && !t.startsWith('//')) cur = t;
  if (l.includes('smartCull')) console.log('M: ' + cur + ' | ' + t);
}

