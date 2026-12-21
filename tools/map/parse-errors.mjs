// Parses a javac error log and applies member renames (yarn->mojmap) where the
// location type is identifiable. Usage: node parse-errors.mjs <logfile> [--apply]
import { readFileSync, writeFileSync } from 'node:fs';

const APPLY = process.argv.includes('--apply');
const LOG = process.argv[2] || 'build-log.txt';
const MAP = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/yarn-to-mojmap.json', 'utf8'));

const mojToYarn = new Map();          // moj FQCN -> [yarn FQCN]
const mojSimpleToYarn = new Map();    // moj simple name -> Set<yarn FQCN>
for (const [y, moj] of Object.entries(MAP.classes)) {
  if (!mojToYarn.has(moj)) mojToYarn.set(moj, new Set());
  mojToYarn.get(moj).add(y);
  const s = moj.split('.').pop();
  if (!mojSimpleToYarn.has(s)) mojSimpleToYarn.set(s, new Set());
  mojSimpleToYarn.get(s).add(y);
}
// also classes that were NOT renamed (yarn==moj) still have members
for (const y of Object.keys(MAP.members)) {
  const s = y.split('.').pop();
  if (!mojSimpleToYarn.has(s)) mojSimpleToYarn.set(s, new Set());
  mojSimpleToYarn.get(s).add(y);
  if (!mojToYarn.has(y)) mojToYarn.set(y, new Set());
  mojToYarn.get(y).add(y);
}

// normalize member signature keys to simple-name params so they match javac output
const NORM = { md: {}, mdAmb: {} }; // yarnFq -> normalized tables
for (const [y, mem] of Object.entries(MAP.members)) {
  const nmd = Object.create(null), namb = Object.create(null);
  for (const [k, v] of Object.entries(mem.md || {})) {
    const i = k.indexOf('(');
    nmd[k.slice(0, i) + simpleParams(k.slice(i + 1, -1))] = v;
  }
  for (const [k, v] of Object.entries(mem.mdAmb || {})) {
    const i = k.indexOf('(');
    namb[k.slice(0, i) + simpleParams(k.slice(i + 1, -1))] = v;
  }
  NORM.md[y] = nmd; NORM.mdAmb[y] = namb;
}

// hierarchy from the 26.3 jar for superclass/interface walking
const HIER = (() => {
  const jar = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/hierarchy.json', 'utf8'));
  const ours = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/our-hierarchy.json', 'utf8'));
  for (const [k, v] of Object.entries(ours)) jar[k] = { ...jar[k], ...v, kind: 'class', itf: jar[k]?.itf || [] };
  return jar;
})();
// 1.21.11-mojmap -> 26.3 method drift (sig-verified renames only)
const DRIFT = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/drift.json', 'utf8'));
// hand-curated renames verified against the 26.3 jar (probe*.mjs)
const MANUAL = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', 'utf8'));
DRIFT.classes = { ...DRIFT.classes, ...MANUAL.classes };
function manualLookup(fq, kind, name, sigArgs) {
  // if fq is a post-drift name, its 1.21.11 source name may hold the entry
  const fqs = [fq, ...Object.entries(DRIFT.classes).filter(([, n]) => n === fq).map(([o]) => o)];
  for (const f of fqs) {
    const m = MANUAL.members[f];
    if (!m) continue;
    const table = kind === 'method' ? m.m : m.f;
    if (!table) continue;
    if (kind === 'method') {
      if (sigArgs && table[name + sigArgs]) return table[name + sigArgs];
      if (table[name]) return table[name]; // bare fallback
    } else {
      if (table[name]) return table[name];
    }
  }
  return null;
}
function simpleParams(paramCsv) {
  if (!paramCsv) return '()';
  return '(' + paramCsv.split(',').map(p => {
    let s = p.trim();
    if (s.endsWith('...')) return s.split('.').pop().replace('...', '...');
    return s.split('.').pop();
  }).join(',') + ')';
}
function driftMethod(fq, cand, sigCompact) {
  const d = DRIFT.members[fq];
  if (!d) return null;
  if (sigCompact && d.m) {
    for (const [k, v] of Object.entries(d.m)) {
      const ki = k.indexOf('(');
      if (k.slice(0, ki) === cand && simpleParams(k.slice(ki + 1, -1)) === sigCompact) return v;
    }
  }
  if (d.mName?.[cand]) return d.mName[cand];
  return null;
}
const fqFromSimple = new Map();
const CLASS_UNIVERSE = new Set([
  ...Object.keys(HIER),
  ...Object.values(MAP.classes),
  ...Object.keys(MAP.members),
  ...Object.keys(DRIFT.classes),
  ...Object.values(DRIFT.classes),
]);
for (const k of CLASS_UNIVERSE) {
  const s = k.split('.').pop();
  if (!fqFromSimple.has(s)) fqFromSimple.set(s, []);
  fqFromSimple.get(s).push(k);
}

function ownerFqs(typeName) {
  if (typeName.includes('.')) return [typeName];
  const out = [...(fqFromSimple.get(typeName) || [])];
  // nested classes: javac reports the simple name after '$'
  for (const k of CLASS_UNIVERSE) {
    const last = k.split('.').pop();
    if (last.includes('$') && last.split('$').pop() === typeName && !out.includes(k)) out.push(k);
  }
  return out;
}

// true when a broken import shows up as a variable/method symbol whose name is
// actually a moved MC class
function classRenameForName(n) {
  let count = 0;
  for (const o of Object.keys(DRIFT.classes)) if (o.split('.').pop() === n) count++;
  return count === 1;
}

// BFS up the hierarchy collecting candidate renames for a member
function memberCandidates(kind, name, sigArgs, typeNames) {
  const out = new Set();
  const mdOut = new Set(); // sig-precise hits dominate
  let haveMap = false, haveMd = false;
  const queue = [];
  const seen = new Set();
  for (const t of typeNames) ownerFqs(t).forEach(f => queue.push(f));
  const tableKey = kind === 'method' ? 'm' : 'f';
  let depth = 0;
  while (queue.length && depth < 14) {
    const next = [];
    for (const fq of queue) {
      if (seen.has(fq)) continue;
      seen.add(fq);
      if (fq.startsWith('java.') || !HIER[fq] && !mojToYarn.has(fq)) continue;
      for (const y of (mojToYarn.get(fq) || [fq])) {
        const mem = MAP.members[y];
        if (mem) {
          if (kind === 'method' && NORM.md[y]) {
            const hit = NORM.md[y][name + sigArgs];
            if (hit) { haveMap = true; haveMd = true; mdOut.add(driftMethod(fq, hit, sigArgs) || hit); }
            const hitAmb = NORM.mdAmb[y]?.[name + sigArgs];
            if (hitAmb) { haveMap = true; haveMd = true; hitAmb.forEach(c => mdOut.add(driftMethod(fq, c, sigArgs) || c)); }
          }
          const table = mem[tableKey];
          const amb = mem.ambiguous?.[tableKey];
          if (table?.[name]) { haveMap = true; out.add(table[name]); }
          else if (amb?.[name]) { haveMap = true; amb[name].forEach(c => out.add(c)); }
        }
      }
      const man = manualLookup(fq, kind, name, sigArgs);
      if (man) {
        haveMap = true;
        if (kind === 'method') { haveMd = true; mdOut.add(man); } else out.add(man);
      }
      const h = HIER[fq];
      if (h) {
        if (h.sup) next.push(h.sup);
        if (h.itf) h.itf.forEach(i => next.push(i));
      }
    }
    queue.length = 0; queue.push(...next);
    depth++;
  }
  const candidates = haveMd ? mdOut : out;
  return { haveMap, candidates };
}

const text = readFileSync('C:/Users/akash/EchoClient-26.3/' + LOG, 'utf8');
const blocks = text.split(/\r?\n(?=\S.*\.java:\d+: error:)/);

const fixes = new Map();   // file -> Array<[kind, from, to]>
const classFixes = new Map(); // file -> Array<[oldFq, newFq]>
const memberTally = new Map(); // unmapped member tally
const classTally = new Map();  // missing class tally
let mappedCount = 0, classCount = 0;

const pre = String.raw`(?<![A-Za-z0-9_$])`, post = String.raw`(?![A-Za-z0-9_$])`;

function normArgs(a) {
  if (!a || !a.trim()) return '()';
  const parts = [];
  let depth = 0, cur = '';
  for (const ch of a) {
    if (ch === '<') depth++;
    else if (ch === '>') depth--;
    else if (ch === ',' && depth === 0) { parts.push(cur); cur = ''; }
    else cur += ch;
  }
  parts.push(cur);
  const norm = p => {
    let s = p.trim().replace(/<[^<>]*>/g, '').trim();
    s = s.replace(/\.(\w+)(\[\])*/g, '$1$2');      // fqcn -> simple, keep [] dims
    s = s.replace(/\.\.\./, ' []...');             // varargs marker
    s = s.replace(/\s+/g, ' ');
    const m = s.match(/(?:final\s+)?([\w$]+(?:\s*\[\s*\])*(?:\s*\[\.\.\.)?\]?)$/);
    return m ? m[1].replace(/\s+/g, '') : s.replace(/\s+/g, '');
  };
  return '(' + parts.map(norm).join(',') + ')';
}

for (const b of blocks) {
  const symM = b.match(/symbol:\s+method\s+([\w<>]+)\(([^)]*)\)/);
  const symC = symM ? null : b.match(/symbol:\s+(class|interface|enum|record)\s+([\w<>]+)/);
  const symF = (!symM && !symC) ? b.match(/symbol:\s+(variable|field)\s+([\w<>]+)/) : null;
  const kind = symM ? 'method' : symC ? symC[1] : symF ? symF[1] : null;
  const name = symM ? symM[1] : symC ? symC[2] : symF ? symF[2] : null;
  const sigArgs = symM ? normArgs(symM[2]) : null;
  if (!kind) continue;
  const fileM = b.match(/^([A-Za-z]:\\[^\r\n]+?src\\main\\java\\[^\r\n]+?\.java):(\d+):/);
  if (!fileM) continue;

  if (kind === 'class' || kind === 'interface' || kind === 'enum' || kind === 'record'
      || ((kind === 'variable' || kind === 'method' || kind === 'field') && classRenameForName(name))) {
    classCount++;
    classTally.set(name, (classTally.get(name) || 0) + 1);
    // error-driven class rename: find the 1.21.11-mojmap FQCN(s) for this simple
    // name, then map through drift.classes
    const fileM = b.match(/^([A-Za-z]:\\[^\r\n]+?src\\main\\java\\[^\r\n]+?\.java):(\d+):/);
    if (APPLY && fileM) {
      const mojFqs = [];
      for (const [oldFq, newFq] of Object.entries(DRIFT.classes)) {
        if (oldFq.split('.').pop() === name) mojFqs.push([oldFq, newFq]);
      }
      const uniq = new Map(mojFqs);
      if (uniq.size === 1) {
        const [oldFq, newFq] = [...uniq][0];
        if (!classFixes.has(fileM[1])) classFixes.set(fileM[1], []);
        const list = classFixes.get(fileM[1]);
        if (!list.some(x => x[0] === oldFq)) list.push([oldFq, newFq]);
      } else if (uniq.size > 1) {
        classTally.set('AMBIG:' + name, (classTally.get('AMBIG:' + name) || 0) + 1);
      } else {
        classTally.set('NOMAP:' + name, (classTally.get('NOMAP:' + name) || 0) + 1);
      }
    }
    continue;
  }

  // location line -> owner type(s)
  const locLine = (b.match(/location:.*(?:\r?\n\s+.*)*/) || [''])[0];
  const typeNames = new Set();
  for (const m of locLine.matchAll(/(?:of type|class|interface|extends)\s+([\w.$]+)/g)) typeNames.add(m[1]);
  for (const m of locLine.matchAll(/location:\s+(?:class|interface)\s+([\w.$]+)/g)) typeNames.add(m[1]);
  if (!typeNames.size) continue;

  const { haveMap, candidates } = memberCandidates(kind, name, sigArgs, [...typeNames]);
  if (!haveMap) {
    const key = `${kind} ${name} @ ${[...typeNames].join(',')}`;
    memberTally.set(key, (memberTally.get(key) || 0) + 1);
    continue;
  }
  mappedCount++;
  if (candidates.size !== 1) {
    const key = `AMBIG ${kind} ${name} @ ${[...typeNames].join(',')} -> ${[...candidates].join('|')}`;
    memberTally.set(key, (memberTally.get(key) || 0) + 1);
    continue;
  }
  const file = fileM[1];
  if (!fixes.has(file)) fixes.set(file, []);
  fixes.get(file).push([kind, name, [...candidates][0]]);
}

console.log(`member errors mappable: ${mappedCount}, class-symbol errors: ${classCount}, unresolved: ${memberTally.size}`);

if (!APPLY) {
  console.log('--- unresolved member symbols (top 80) ---');
  for (const [k, c] of [...memberTally.entries()].sort((a, b) => b[1] - a[1]).slice(0, 80)) console.log(`${String(c).padStart(4)}  ${k}`);
  console.log('--- missing classes (top 60) ---');
  for (const [k, c] of [...classTally.entries()].sort((a, b) => b[1] - a[1]).slice(0, 60)) console.log(`${String(c).padStart(4)}  ${k}`);
} else {
  // class renames first (imports/FQCNs), then member renames
  let classChanged = 0;
  for (const [file, list] of classFixes) {
    let text = readFileSync(file, 'utf8');
    for (const [oldFq, newFq] of list) {
      const os = oldFq.split('.').pop(), ns = newFq.split('.').pop();
      text = text.split(oldFq.replace(/\./g, '/')).join(newFq.replace(/\./g, '/'));
      text = text.replace(new RegExp(pre + oldFq.replace(/\./g, '\\.') + post, 'g'), newFq);
      if (os !== ns) text = text.replace(new RegExp(pre + os + post, 'g'), ns);
    }
    if (text !== readFileSync(file, 'utf8')) { writeFileSync(file, text, 'utf8'); classChanged++; }
  }
  console.log(`class files patched: ${classChanged}`);
  // build line-indexed map: file -> { lineNo -> Array<[name, to, col]> }
  const perFile = new Map(); // file -> Array<{lineNo, col, name, to, lineText, caretText}>
  for (const b of blocks) {
    const symM = b.match(/symbol:\s+method\s+([\w<>]+)\(([^)]*)\)/);
    const symC = symM ? null : b.match(/symbol:\s+(class|interface|enum|record)\s+([\w<>]+)/);
    const symF = (!symM && !symC) ? b.match(/symbol:\s+(variable|field)\s+([\w<>]+)/) : null;
    const kind = symM ? 'method' : symC ? symC[1] : symF ? symF[1] : null;
    const name = symM ? symM[1] : symC ? symC[2] : symF ? symF[2] : null;
    const sigArgs = symM ? normArgs(symM[2]) : null;
    if (!kind) continue;
    const fileM2 = b.match(/^([A-Za-z]:\\[^\r\n]+?src\\main\\java\\[^\r\n]+?\.java):(\d+):/);
    if (!fileM2) continue;

    const locLine = (b.match(/location:.*(?:\r?\n\s+.*)*/) || [''])[0];
    const typeNames = new Set();
    for (const m of locLine.matchAll(/(?:of type|class|interface|extends)\s+([\w.$]+)/g)) typeNames.add(m[1]);
    for (const m of locLine.matchAll(/location:\s+(?:class|interface)\s+([\w.$]+)/g)) typeNames.add(m[1]);
    if (!typeNames.size) continue;
    const { haveMap, candidates } = memberCandidates(kind, name, sigArgs, [...typeNames]);
    if (!haveMap || candidates.size !== 1) continue;
    const lines = b.split(/\r?\n/);
    const lineNo = parseInt(fileM2[2], 10);
    const caretIdx = lines.findIndex(l => /^\s+\^\s*$/.test(l));
    if (caretIdx < 1) continue;
    const codeLine = lines[caretIdx - 1];
    const col = lines[caretIdx].indexOf('^') + 1; // 1-based
    if (!perFile.has(fileM2[1])) perFile.set(fileM2[1], []);
    perFile.get(fileM2[1]).push({ lineNo, col, name, kind, to: [...candidates][0], lineText: codeLine, caretText: lines[caretIdx] });
  }

  let changed = 0, applied = 0, skipped = 0;
  for (const [file, list] of perFile) {
    let text = readFileSync(file, 'utf8');
    let lines = text.split(/\r?\n/);
    let usedCrlf = /\r\n/.test(text);
    for (const { lineNo, col, name, kind, to, lineText, caretText } of list) {
      const line = lines[lineNo - 1];
      if (line === undefined) { skipped++; continue; }
      const caretCol = caretText.indexOf('^') + 1;
      // code line in log may have leading spaces stripped; align by matching from caret position
      let idx = -1;
      if (line.slice(caretCol - 1).startsWith(name)) idx = caretCol - 1;
      else {
        // fall back: find first occurrence of the member at/after an identifier boundary near col
        const re = kind === 'method'
          ? new RegExp(String.raw`(?<![A-Za-z0-9_$])` + name + String.raw`\b(?=\()`, 'g')
          : new RegExp(String.raw`(?<![A-Za-z0-9_$])` + name + String.raw`(?![A-Za-z0-9_$])`, 'g');
        re.lastIndex = Math.max(0, caretCol - 5);
        const mm = re.exec(line);
        if (mm) idx = mm.index;
      }
      if (idx < 0) { skipped++; continue; }
      lines[lineNo - 1] = line.slice(0, idx) + to + line.slice(idx + name.length);
      applied++;
    }
    const out = lines.join(usedCrlf ? '\r\n' : '\n');
    if (out !== text) { writeFileSync(file, out, 'utf8'); changed++; }
  }
  console.log(`files patched: ${changed}, renames applied: ${applied}, skipped: ${skipped}`);
}
