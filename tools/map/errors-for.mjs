import { readFileSync } from 'node:fs';
const log = process.argv[2] || 'build-log-26.txt';
const filter = new RegExp(process.argv[3] || '.', 'i');
const max = parseInt(process.argv[4] || '1000', 10);
const t = readFileSync('C:/Users/akash/EchoClient-26.3/' + log, 'utf8');
const lines = t.split(/\r?\n/);
let count = 0;
for (let i = 0; i < lines.length; i++) {
  const m = lines[i].match(/^(.+?\.java):(\d+): error: (.*)$/);
  if (!m) continue;
  if (!filter.test(m[1])) continue;
  console.log(m[1].replace(/^.*src.main.java./, '') + ':' + m[2] + ': ' + m[3]);
  // print next 4 lines for symbol/location info
  for (let j = i + 1; j < Math.min(lines.length, i + 6); j++) {
    if (/^(.+?\.java):\d+: error:/.test(lines[j]) || /^\d+ errors?$/.test(lines[j])) break;
    if (/symbol:|location:|required:|found:|reason:|no suitable|^\s+\^/.test(lines[j])) console.log('   ' + lines[j].trim());
  }
  if (++count >= max) break;
}
console.log('--- shown', count);
