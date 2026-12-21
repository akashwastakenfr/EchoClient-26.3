// Builds a Yarn(1.21.11) -> Mojmap(1.21.11) mapping by joining both mapping
// sets on the obfuscated jar names. Output feeds apply-map.mjs which rewrites
// the Java sources; the remaining 1.21.11 -> 26.3 API drift is fixed by the
// compile-error loop afterwards.
import { readFileSync, writeFileSync } from 'node:fs';

const yarnPath = process.env.YARN_TINY;
const clientPath = process.env.MOJMAP_TXT;
const outPath = process.env.OUT_JSON;

const yarnLines = readFileSync(yarnPath, 'utf8').split(/\r?\n/);
const clientLines = readFileSync(clientPath, 'utf8').split(/\r?\n/);

// ---- parse yarn tiny v1: namespaces official intermediary named ----
const yarnClass = new Map();      // obfShort -> Set<yarnFqcn>
const yarnMember = new Map();     // obfShort(owner) -> { fields: Map<obfName, Set<yarnName>>, methods: Map<obfName, Set<yarnName>> }
const yarnMethodSigs = new Map(); // obfShort(owner) -> Map<obfName, Map<yarnDesc, Set<yarnName>>>
const yarnOwnerOf = new Map();    // yarnFqcn -> obfShort

for (const line of yarnLines) {
  if (line.startsWith('CLASS\t')) {
    const [, obf, itf, namedRaw] = line.split('\t');
    const named = namedRaw.replace(/\//g, '.');
    if (!yarnClass.has(obf)) yarnClass.set(obf, new Set());
    yarnClass.get(obf).add(named);
    yarnOwnerOf.set(named, obf);
  } else if (line.startsWith('FIELD\t') || line.startsWith('METHOD\t')) {
    const [, owner, desc, obf, itf, named] = line.split('\t');
    if (!yarnMember.has(owner)) yarnMember.set(owner, { fields: new Map(), methods: new Map() });
    const m = yarnMember.get(owner);
    const bucket = line.startsWith('FIELD\t') ? m.fields : m.methods;
    if (!bucket.has(obf)) bucket.set(obf, new Set());
    bucket.get(obf).add(named);
    if (line.startsWith('METHOD\t')) {
      if (!yarnMethodSigs.has(owner)) yarnMethodSigs.set(owner, new Map());
      const sm = yarnMethodSigs.get(owner);
      if (!sm.has(obf)) sm.set(obf, new Map());
      if (!sm.get(obf).has(desc)) sm.get(obf).set(desc, new Set());
      sm.get(obf).get(desc).add(named);
    }
  }
}

// ---- parse client.txt (proguard: mojmap -> obf) ----
const clientClass = new Map();    // obfShort -> Set<mojFqcn>
const clientMember = new Map();   // obfShort(owner) -> { fields: Set<obfName>, methods: Set<obfName> }
let currentMoj = null, currentObf = null;

for (const raw of clientLines) {
  const line = raw.trim();
  if (!line || line.startsWith('#')) continue;
  const cls = line.match(/^([\w.$]+)\s+->\s+([a-zA-Z0-9_$]+):$/);
  if (cls) {
    currentMoj = cls[1]; currentObf = cls[2];
    if (!clientClass.has(currentObf)) clientClass.set(currentObf, new Set());
    clientClass.get(currentObf).add(currentMoj);
    if (!clientMember.has(currentObf)) clientMember.set(currentObf, { fields: new Set(), methods: new Set() });
    continue;
  }
  if (!currentObf) continue;
  const m = clientMember.get(currentObf);
  const strip = line.replace(/^\d+:\d+:/, '');
  const method = strip.match(/[\w.$\[\]<>]+\s+([\w.$<>]+)\((.*)\)\s+->\s+([\w.$<>]+)$/);
  if (method && strip.includes('(') && strip.includes(') -> ')) {
    m.methods.add(method[3]);
    continue;
  }
  const field = strip.match(/[\w.$\[\]<>]+\s+([\w.$]+)\s+->\s+([\w.$]+)$/);
  if (field) m.fields.add(field[2]);
}

// ---- join classes ----
const classMap = new Map();   // yarnFqcn -> mojFqcn
const conflicts = [];
let unmatched = 0;

for (const [obf, yarnNames] of yarnClass) {
  const mojNames = clientClass.get(obf);
  if (!mojNames) { unmatched++; continue; }
  if (yarnNames.size === 1 && mojNames.size === 1) {
    classMap.set([...yarnNames][0], [...mojNames][0]);
    continue;
  }
  // disambiguate via member-name intersection
  const ym = yarnMember.get(obf);
  const cm = clientMember.get(obf);
  const ySet = ym ? new Set([...ym.fields.values()].flat().concat([...ym.methods.values()].flat())) : new Set();
  const cSet = cm ? new Set([...cm.fields, ...cm.methods]) : new Set();
  const scored = [];
  for (const y of yarnNames) for (const c of mojNames) scored.push([y, c]);
  // choose pairs greedily by intersection size is overkill; flag instead
  conflicts.push({ obf, yarn: [...yarnNames], moj: [...mojNames], memberOverlap: [...ySet].filter(x => cSet.has(x)).length });
}

// ---- class map obf -> moj (for descriptor translation) ----
const obfToMoj = new Map();
for (const [obf, mojNames] of clientClass) {
  if (mojNames.size === 1) obfToMoj.set(obf, [...mojNames][0]);
}
function yarnDescToMojArgs(desc) {
  // "(Lgfj;I)V" -> "(net.minecraft.client.Minecraft,int)"
  const args = desc.slice(desc.indexOf('(') + 1, desc.lastIndexOf(')'));
  const out = [];
  for (let i = 0; i < args.length;) {
    const c = args[i];
    if (c === 'L') {
      const end = args.indexOf(';', i);
      const obf = args.slice(i + 1, end).replace(/\//g, '');
      const moj = obfToMoj.get(obf);
      out.push(moj || obf);
      i = end + 1;
    } else if (c === '[') {
      // count array dims, attach to element
      let dims = 0;
      while (args[i] === '[') { dims++; i++; }
      let elem;
      if (args[i] === 'L') {
        const end = args.indexOf(';', i);
        elem = obfToMoj.get(args.slice(i + 1, end).replace(/\//g, '')) || args.slice(i + 1, end);
        i = end + 1;
      } else { elem = ({ B: 'byte', C: 'char', D: 'double', F: 'float', I: 'int', J: 'long', S: 'short', Z: 'boolean' })[args[i]] || args[i]; i++; }
      out.push(elem + '[]'.repeat(dims));
    } else {
      out.push(({ B: 'byte', C: 'char', D: 'double', F: 'float', I: 'int', J: 'long', S: 'short', Z: 'boolean' })[c] || c);
      i++;
    }
  }
  return '(' + out.join(',') + ')';
}

// ---- client.txt member index: obfShort -> { fields: Map<obfName, Set<mojName>>, methods: Map<obfName, Map<mojParams, Set<mojName>>> } ----
const clientMemberNames = new Map();
currentMoj = null; currentObf = null;
for (const raw of clientLines) {
  const line = raw.trim();
  if (!line || line.startsWith('#')) continue;
  const cls = line.match(/^([\w.$]+)\s+->\s+([a-zA-Z0-9_$]+):$/);
  if (cls) { currentMoj = cls[1]; currentObf = cls[2];
    if (!clientMemberNames.has(currentObf)) clientMemberNames.set(currentObf, { fields: new Map(), methods: new Map() });
    continue;
  }
  if (!currentObf) continue;
  const m = clientMemberNames.get(currentObf);
  const strip = line.replace(/^\d+:\d+:/, '');
  const method = strip.match(/[\w.$\[\]<>]+\s+([\w.$<>]+)\((.*)\)\s+->\s+([\w.$<>]+)$/);
  if (method && strip.includes('(') && strip.includes(') -> ')) {
    if (!m.methods.has(method[3])) m.methods.set(method[3], new Map());
    const bySig = m.methods.get(method[3]);
    const sig = '(' + method[2].trim() + ')';
    if (!bySig.has(sig)) bySig.set(sig, new Set());
    bySig.get(sig).add(method[1]);
    continue;
  }
  const field = strip.match(/[\w.$\[\]<>]+\s+([\w.$]+)\s+->\s+([\w.$]+)$/);
  if (field) {
    if (!m.fields.has(field[2])) m.fields.set(field[2], new Set());
    m.fields.get(field[2]).add(field[1]);
  }
}

// ---- finalize members ----
const members = {};  // yarnFqcn -> { f, m, ambiguous:{f,m}, md, mdAmb }
let fieldRenames = 0, methodRenames = 0, ambiguous = 0;

for (const [yarnFq, mojFq] of classMap) {
  const obf = yarnOwnerOf.get(yarnFq);
  const ym = yarnMember.get(obf);
  const cmn = clientMemberNames.get(obf);
  if (!ym || !cmn) continue;
  const f = Object.create(null), m = Object.create(null);
  const fa = Object.create(null), ma = Object.create(null);
  const md = Object.create(null), mdAmb = Object.create(null);

  // fields: yarn obfName -> yarn names ; client obfName -> moj names
  for (const [obfName, yarnNames] of ym.fields) {
    const mojNames = cmn.fields.get(obfName);
    if (!mojNames || mojNames.size === 0) continue;
    const moj = [...mojNames];
    for (const y of yarnNames) {
      if (moj.length === 1) {
        if (moj[0] !== y) { f[y] = moj[0]; fieldRenames++; }
      } else { fa[y] = moj; ambiguous++; }
    }
  }
  // methods: yarn (obfName, yarnDesc, yarnName) -> client (obfName, mojParams) -> mojName
  const sigs = yarnMethodSigs.get(obf) || new Map();
  const nameUnion = new Map(); // yarnName -> Set<mojName>
  for (const [obfName, descs] of sigs) {
    const bySig = cmn.methods.get(obfName);
    for (const [yarnDesc, yarnNames] of descs) {
      const params = yarnDescToMojArgs(yarnDesc);
      const mojNames = bySig?.get(params);
      if (!mojNames || mojNames.size === 0) continue;
      const moj = [...mojNames];
      for (const y of yarnNames) {
        if (!nameUnion.has(y)) nameUnion.set(y, new Set());
        moj.forEach(n => nameUnion.get(y).add(n));
        if (moj.length === 1) {
          const key = y + params;
          if (moj[0] !== y) md[key] = moj[0];
        } else if (!mdAmb[y + params]) mdAmb[y + params] = moj;
      }
    }
  }
  for (const [y, set] of nameUnion) {
    if (set.size === 1) {
      const n = [...set][0];
      if (n !== y) { m[y] = n; methodRenames++; }
    } else { ma[y] = [...set]; ambiguous++; }
  }
  members[yarnFq] = { f, m, ambiguous: { f: fa, m: ma }, md, mdAmb };
}

const classes = {};
for (const [y, moj] of classMap) if (y !== moj) classes[y] = moj;

const result = { classes, members };
writeFileSync(outPath, JSON.stringify(result));
console.log(`classes total: ${yarnClass.size}, unmatched: ${unmatched}, class renames: ${Object.keys(classes).length}`);
console.log(`field renames: ${fieldRenames}, method renames: ${methodRenames}, ambiguous: ${ambiguous}`);
console.log(`obf-name conflicts: ${conflicts.length}`);
for (const c of conflicts.slice(0, 20)) console.log('  CONFLICT', c.obf, c.yarn.join('|'), '<->', c.moj.join('|'), `overlap=${c.memberOverlap}`);
