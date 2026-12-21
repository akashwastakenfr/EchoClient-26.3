// debug memberCandidates for a synthetic error
process.argv = ['x', 'x'];
const src = (await import('node:fs')).readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/parse-errors.mjs', 'utf8');
// emulate: import the module pieces by evaluating up to function defs is hard; re-implement quickly using same data
const MAP = JSON.parse((await import('node:fs')).readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/yarn-to-mojmap.json', 'utf8'));
const MANUAL = JSON.parse((await import('node:fs')).readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', 'utf8'));
const HIERraw = JSON.parse((await import('node:fs')).readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/hierarchy.json', 'utf8'));
const ours = JSON.parse((await import('node:fs')).readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/our-hierarchy.json', 'utf8'));
const HIER = { ...HIERraw };
for (const [k, v] of Object.entries(ours)) HIER[k] = { ...HIERraw[k], ...v, kind: 'class', itf: HIERraw[k]?.itf || [] };
const mojToYarn = new Map();
for (const [y, moj] of Object.entries(MAP.classes)) {
  if (!mojToYarn.has(moj)) mojToYarn.set(moj, new Set());
  mojToYarn.get(moj).add(y);
}
for (const y of Object.keys(MAP.members)) {
  if (!mojToYarn.has(y)) mojToYarn.set(y, new Set());
  mojToYarn.get(y).add(y);
}
function simpleParams(p) { if (!p || !p.trim()) return '()'; return '(' + p.split(',').map(x => x.trim().split('.').pop()).join(',') + ')'; }
const NORM = { md: {}, mdAmb: {} };
for (const [y, mem] of Object.entries(MAP.members)) {
  const nmd = {}, namb = {};
  for (const [k, v] of Object.entries(mem.md || {})) { const i = k.indexOf('('); nmd[k.slice(0, i) + simpleParams(k.slice(i + 1, -1))] = v; }
  for (const [k, v] of Object.entries(mem.mdAmb || {})) { const i = k.indexOf('('); namb[k.slice(0, i) + simpleParams(k.slice(i + 1, -1))] = v; }
  NORM.md[y] = nmd; NORM.mdAmb[y] = namb;
}
function manualLookup(fq, kind, name, sigArgs) {
  const fqs = [fq, ...Object.entries(MANUAL.classes || {}).filter(([, n]) => n === fq).map(([o]) => o)];
  for (const f of fqs) {
    const m = MANUAL.members[f];
    if (!m) continue;
    const table = kind === 'method' ? m.m : m.f;
    if (!table) continue;
    if (kind === 'method') {
      if (sigArgs && table[name + sigArgs]) return table[name + sigArgs];
      if (table[name]) return table[name];
    } else if (table[name]) return table[name];
  }
  return null;
}
function resolve(kind, name, sigArgs, typeName) {
  const out = new Set(), mdOut = new Set();
  let haveMap = false, haveMd = false;
  const seen = new Set();
  let queue = [typeName], depth = 0;
  while (queue.length && depth++ < 8) {
    const next = [];
    for (const fq of queue) {
      if (!fq || seen.has(fq)) continue;
      seen.add(fq);
      if (fq.startsWith('java.') || (!HIER[fq] && !mojToYarn.has(fq))) continue;
      for (const y of (mojToYarn.get(fq) || [fq])) {
        const mem = MAP.members[y];
        if (mem) {
          const hit = NORM.md[y]?.[name + sigArgs];
          if (hit) { haveMap = true; haveMd = true; mdOut.add(hit); }
          const hitAmb = NORM.mdAmb[y]?.[name + sigArgs];
          if (hitAmb) { haveMap = true; haveMd = true; hitAmb.forEach(c => mdOut.add(c)); }
          const table = mem[kind === 'method' ? 'm' : 'f'];
          const amb = mem.ambiguous?.[kind === 'method' ? 'm' : 'f'];
          if (table?.[name]) { haveMap = true; out.add(table[name]); }
          else if (amb?.[name]) { haveMap = true; amb[name].forEach(c => out.add(c)); }
        }
      }
      const man = manualLookup(fq, kind, name, sigArgs);
      if (man) { haveMap = true; if (kind === 'method') { haveMd = true; mdOut.add(man); } else out.add(man); }
      const h = HIER[fq];
      if (h?.sup) next.push(h.sup);
      if (h?.itf) h.itf.forEach(i => next.push(i));
    }
    queue = next;
  }
  return { haveMap, haveMd, md: [...mdOut], name: [...out] };
}
console.log('getEntityPos @ SimulatedPlayer:', JSON.stringify(resolve('method', 'getEntityPos', '()', 'SimulatedPlayer')));
console.log('isOnGround @ SimulatedPlayer:', JSON.stringify(resolve('method', 'isOnGround', '()', 'SimulatedPlayer')));
console.log('getCode @ InputConstants$Key:', JSON.stringify(resolve('method', 'getCode', '()', 'com.mojang.blaze3d.platform.InputConstants$Key')));
console.log('getCode @ Key(simple):', JSON.stringify(resolve('method', 'getCode', '()', 'Key')));
