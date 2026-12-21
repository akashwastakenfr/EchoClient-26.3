import { readFileSync } from 'node:fs';
const log = process.argv[2] || 'build-log-26.txt';
const t = readFileSync('C:/Users/akash/EchoClient-26.3/' + log, 'utf8');
const lines = t.split(/\r?\n/);
const files = new Map();
let total = 0;
for (let i = 0; i < lines.length; i++) {
  const m = lines[i].match(/^(.+?\.java):(\d+): error: (.*)$/);
  if (!m) continue;
  total++;
  const f = m[1].replace(/^.*src.main.java./, '');
  if (!files.has(f)) files.set(f, []);
  files.get(f).push(m[2] + ': ' + m[3]);
}
console.log('total', total, 'files', files.size);
for (const [f, arr] of [...files.entries()].sort((a, b) => b[1].length - a[1].length)) {
  console.log(String(arr.length).padStart(3), f, '|', arr[0].slice(0, 90));
}
