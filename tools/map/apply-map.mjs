// Applies the yarn->mojmap class map to Java sources + mixin configs.
// Class-level only; member names are fixed later by the compile-error loop.
import { readFileSync, writeFileSync, readdirSync, statSync } from 'node:fs';
import { join } from 'node:path';

const ROOT = 'C:/Users/akash/EchoClient-26.3/src/main/java';
const RES = 'C:/Users/akash/EchoClient-26.3/src/main/resources';
const MAP = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/yarn-to-mojmap.json', 'utf8'));
const classes = MAP.classes;

// sort yarn names longest-first so prefixes don't shadow
const yarnNames = Object.keys(classes).sort((a, b) => b.length - a.length);

function walk(dir, out = []) {
  for (const e of readdirSync(dir, { withFileTypes: true })) {
    const p = join(dir, e.name);
    if (e.isDirectory()) walk(p, out);
    else out.push(p);
  }
  return out;
}

function esc(s) { return s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&'); }
// not preceded by identifier chars/dot/$, not followed by identifier chars/$
const pre = String.raw`(?<![A-Za-z0-9_$])`, post = String.raw`(?![A-Za-z0-9_$])`;

// one alternation of all yarn FQCNs, longest first
const fqRe = new RegExp(pre + '(' + yarnNames.map(esc).join('|') + ')' + post, 'g');
const slashRe = new RegExp(pre + '(' + yarnNames.map(n => esc(n.replace(/\./g, '/'))).join('|') + ')' + post, 'g');
const fqMap = new Map(yarnNames.map(n => [n, classes[n]]));
const slashMap = new Map(yarnNames.map(n => [n.replace(/\./g, '/'), classes[n].replace(/\./g, '/')]));

const javaFiles = walk(ROOT);
const jsonFiles = ['echo.mixins.json', 'echo-render.mixins.json', 'fabric.mod.json']
  .map(f => RES + '/' + f);

let changedFiles = 0, fqReplacements = 0, simpleReplacements = 0, collisions = [];

for (const file of [...javaFiles, ...jsonFiles]) {
  let text = readFileSync(file, 'utf8');
  const orig = text;

  // 1) slash-form internal names in strings: Lnet/minecraft/client/MinecraftClient;
  text = text.replace(slashRe, m => { fqReplacements++; return slashMap.get(m); });
  // 2) dotted FQCN
  text = text.replace(fqRe, m => { fqReplacements++; return fqMap.get(m); });
  // 3) simple names for imported classes
  const imports = [...text.matchAll(/^\s*import\s+(?:static\s+)?([\w.]+);/gm)].map(m => m[1]);
  const importedYarn = new Map(); // yarnFqcn -> true for lines still referencing yarn names
  for (const imp of imports) if (classes[imp]) importedYarn.set(imp, true);
  // after step 2, import lines now say the mojmap name; re-derive what the file imports:
  const importsNow = [...text.matchAll(/^\s*import\s+(?:static\s+)?([\w.]+);/gm)].map(m => m[1]);
  const simpleToTargets = new Map();
  for (const imp of importsNow) {
    // find yarn classes whose mojmap name == imp (i.e. this import came from a yarn import)
    for (const [y, moj] of Object.entries(classes)) {
      if (moj === imp) {
        const ys = y.split('.').pop(), ms = moj.split('.').pop();
        if (ys !== ms) {
          if (!simpleToTargets.has(ys)) simpleToTargets.set(ys, new Set());
          simpleToTargets.get(ys).add(ms);
        }
        break;
      }
    }
  }
  for (const [ys, targets] of simpleToTargets) {
    if (targets.size > 1) { collisions.push([file, ys, [...targets]]); continue; }
    const target = [...targets][0];
    const re = new RegExp(pre + esc(ys) + post, 'g');
    if (re.test(text)) { text = text.replace(re, target); simpleReplacements++; }
  }

  if (text !== orig) { writeFileSync(file, text, 'utf8'); changedFiles++; }
}

console.log(`files changed: ${changedFiles}, fq replacements: ${fqReplacements}, simple replacements: ${simpleReplacements}`);
for (const c of collisions) console.log('COLLISION', c[0], c[1], '->', c[2].join('|'));
