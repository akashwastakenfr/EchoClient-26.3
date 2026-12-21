// Computes 1.21.11-mojmap -> 26.3 class + member drift.
// Sources: mojmap-1.21.11.txt (proguard, official names) vs 26.3 jar javap dump.
// Strict rules to avoid silent corruption:
//  - method renames: old name fully gone in B (and its 26.3 superclass chain),
//    candidate is new in B, signature (params+ret) matches, candidate unique
//  - field renames: NOT auto-computed (removed fields stay compile errors)
//  - class renames: same simple name, or member-set Jaccard >= 0.6 (top-level only)
import { readFileSync, writeFileSync } from 'node:fs';

const clientTxt = readFileSync(process.env.MOJMAP_TXT, 'utf8').split(/\r?\n/);
const M263 = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/members-26.3.json', 'utf8'));
const HIER = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/hierarchy.json', 'utf8'));

// manual moves Mojang made between 1.21.11 and 26.3 (whole subsystems)
const MANUAL_CLASSES = {
  'com.mojang.blaze3d.textures.GpuTextureView': 'com.mojang.renderpearl.api.textures.GpuTextureView',
  'com.mojang.blaze3d.textures.GpuTexture': 'com.mojang.renderpearl.api.textures.GpuTexture',
  'com.mojang.blaze3d.systems.CommandEncoder': 'com.mojang.renderpearl.api.commands.CommandEncoder',
  'com.mojang.blaze3d.systems.RenderPass': 'com.mojang.renderpearl.api.commands.RenderPass',
  'com.mojang.blaze3d.systems.RenderPassDescriptor': 'com.mojang.renderpearl.api.commands.RenderPassDescriptor',
  'com.mojang.blaze3d.buffers.GpuBufferSlice': 'com.mojang.renderpearl.api.buffers.GpuBufferSlice',
  'com.mojang.blaze3d.buffers.GpuBuffer': 'com.mojang.renderpearl.api.buffers.GpuBuffer',
};

// ---- parse 1.21.11 proguard into members ----
const A = new Map(); // fq -> { fields: Map<name, Set<type>>, methods: Map<name, Map<params, Set<ret>>> }
let cur = null;
for (const raw of clientTxt) {
  const line = raw.trim();
  if (!line || line.startsWith('#')) continue;
  const cls = line.match(/^([\w.$]+)\s+->\s+([a-zA-Z0-9_$]+):$/);
  if (cls) {
    cur = cls[1];
    if (!A.has(cur)) A.set(cur, { fields: new Map(), methods: new Map() });
    continue;
  }
  if (!cur) continue;
  const strip = line.replace(/^\d+:\d+:/, '');
  const method = strip.match(/([\w.$[\]<>]+)\s+([\w.$<>]+)\((.*)\)\s+->\s+([\w.$<>]+)$/);
  if (method && strip.includes('(') && strip.includes(') -> ')) {
    const e = A.get(cur);
    if (method[2] === '<init>' || method[2] === '<clinit>') continue;
    if (!e.methods.has(method[2])) e.methods.set(method[2], new Map());
    const bySig = e.methods.get(method[2]);
    const sig = method[3].replace(/\s+/g, '');
    if (!bySig.has(sig)) bySig.set(sig, new Set());
    bySig.get(sig).add(method[1]);
    continue;
  }
  const field = strip.match(/([\w.$[\]<>]+)\s+([\w.$]+)\s+->\s+([\w.$]+)$/);
  if (field) {
    const e = A.get(cur);
    if (!e.fields.has(field[2])) e.fields.set(field[2], new Set());
    e.fields.get(field[2]).add(field[1]);
  }
}
console.log('1.21.11 classes:', A.size, '26.3 classes:', Object.keys(M263).length);

const onlyA = [], onlyB = [];
for (const fq of A.keys()) if (!M263[fq]) onlyA.push(fq);
for (const fq of Object.keys(M263)) if (!A.has(fq) && (fq.startsWith('net.minecraft') || fq.startsWith('com.mojang'))) onlyB.push(fq);

// ---- class matching ----
function memberSet(entries) {
  const s = new Set();
  for (const [n] of entries.fields) s.add('f:' + n);
  for (const [n] of entries.methods) s.add('m:' + n);
  return s;
}
function jaccard(a, b) {
  let inter = 0;
  for (const x of a) if (b.has(x)) inter++;
  return inter / (a.size + b.size - inter);
}
const driftClasses = { ...MANUAL_CLASSES };
for (const [k, v] of Object.entries(MANUAL_CLASSES)) if (onlyA.includes(k)) onlyA.splice(onlyA.indexOf(k), 1);
const fuzzyB = onlyB.filter(c => !c.includes('$'));
const fuzzyBSets = new Map(fuzzyB.map(c => [c, memberSet(M263[c])]));
let fuzzyMatched = 0;
for (const fq of onlyA) {
  const simple = fq.split('.').pop();
  if (!simple.includes('$')) {
    const candidates = fuzzyB.filter(c => c.split('.').pop() === simple);
    if (candidates.length === 1) { driftClasses[fq] = candidates[0]; fuzzyMatched++; continue; }
  }
  if (fq.includes('$')) continue;
  const aSet = memberSet(A.get(fq));
  let best = null, bestScore = 0;
  for (const c of fuzzyB) {
    const score = jaccard(aSet, fuzzyBSets.get(c));
    if (score > bestScore) { bestScore = score; best = c; }
  }
  if (best && bestScore >= 0.6) { driftClasses[fq] = best; fuzzyMatched++; }
}
console.log('class renames: fuzzy', fuzzyMatched, '+ manual', Object.keys(MANUAL_CLASSES).length);

// ---- member drift for every class pair (same-FQCN and renamed) ----
const driftMembers = {};
let mRenames = 0, pairs = 0;

function computeDrift(oldFq, a, newFq, b) {
  pairs++;
  const bMethods = new Map();
  const bBySig = new Map();
  for (const [name, params, ret] of b.methods) {
    const sigKey = params.replace(/\s+/g, '') + ':' + ret;
    if (!bMethods.has(name)) bMethods.set(name, new Set());
    bMethods.get(name).add(sigKey);
    if (!bBySig.has(sigKey)) bBySig.set(sigKey, new Set());
    bBySig.get(sigKey).add(name);
  }
  // 26.3 hierarchy walk: if the member still exists up the chain, it is
  // inherited, NOT renamed.
  const stillExists = (name) => {
    let fq2 = newFq, guard = 0;
    const seen = new Set();
    while (fq2 && HIER[fq2] && guard++ < 8 && !seen.has(fq2)) {
      seen.add(fq2);
      const b2 = M263[fq2];
      if (b2 && b2.methods.some(x => x[0] === name)) return true;
      fq2 = HIER[fq2].sup;
    }
    return false;
  };
  const sigRenames = {};
  const bNewNames = new Set(b.methods.map(x => x[0]).filter(n => !a.methods.has(n)));
  const consumed = new Set();
  for (const [name, bySig] of a.methods) {
    if (bMethods.has(name)) continue;
    if (stillExists(name)) continue;
    for (const [sig, rets] of bySig) {
      for (const ret of rets) {
        const key = sig + ':' + ret;
        const cands = [...(bBySig.get(key) || [])].filter(n => bNewNames.has(n) && !consumed.has(n));
        if (cands.length === 1) {
          sigRenames[name + '(' + sig + ')'] = cands[0];
          consumed.add(cands[0]);
          mRenames++;
        }
      }
    }
  }
  if (Object.keys(sigRenames).length) {
    // key by both old and new fq so the compile loop resolves either side
    driftMembers[oldFq] = { m: sigRenames };
    if (newFq !== oldFq) driftMembers[newFq] = { m: sigRenames };
  }
}

for (const [oldFq, newFq] of Object.entries(driftClasses)) {
  const a = A.get(oldFq), b = M263[newFq];
  if (a && b) computeDrift(oldFq, a, newFq, b);
}
for (const oldFq of A.keys()) {
  if (driftClasses[oldFq]) continue;
  const b = M263[oldFq];
  if (b) computeDrift(oldFq, A.get(oldFq), oldFq, b);
}
console.log('member sig renames:', mRenames, 'across', pairs, 'pairs');

writeFileSync('C:/Users/akash/EchoClient-26.3/tools/map/drift.json',
  JSON.stringify({ classes: driftClasses, members: driftMembers }));
