import { readFileSync, readdirSync, statSync } from 'node:fs';
import { join } from 'node:path';

const root = 'C:/Users/akash/EchoClient-26.3';
const M = JSON.parse(readFileSync(root + '/tools/map/members-26.3-p.json', 'utf8'));
const HIER = JSON.parse(readFileSync(root + '/tools/map/hierarchy.json', 'utf8'));
const YARN = JSON.parse(readFileSync(root + '/tools/map/yarn-to-mojmap.json', 'utf8'));
const DRIFT = JSON.parse(readFileSync(root + '/tools/map/drift.json', 'utf8'));
const MAN = JSON.parse(readFileSync(root + '/tools/map/manual.json', 'utf8'));

const revYarn = {};
for (const [yc, mc] of Object.entries(YARN.classes)) {
  if (!revYarn[mc]) revYarn[mc] = [];
  revYarn[mc].push(yc);
}
const oldToNewClass = {};
for (const [o, n] of Object.entries(DRIFT.classes || {})) oldToNewClass[o] = n;
for (const [o, n] of Object.entries(MAN.classes || {})) oldToNewClass[o] = n;
const newToOldClasses = {};
for (const [o, n] of Object.entries(oldToNewClass)) {
  if (!newToOldClasses[n]) newToOldClasses[n] = [];
  newToOldClasses[n].push(o);
}

function hasMember(fq, kind, name, seen = new Set()) {
  if (!fq || seen.has(fq)) return false;
  seen.add(fq);
  const c = M[fq];
  if (!c) return false;
  if (kind === 'm') { if (c.methods.some(x => x[0] === name)) return true; }
  else { if (c.fields.some(x => x[0] === name)) return true; }
  const sup = HIER[fq]?.sup;
  return sup ? hasMember(sup, kind, name, seen) : false;
}

function oldClassCandidates(newC) {
  const out = [];
  for (const x of (newToOldClasses[newC] || [])) if (!out.includes(x)) out.push(x);
  if (!out.includes(newC)) out.push(newC);
  return out;
}

function applyMan(oldC, kind, name) {
  const out = [];
  const e = MAN.members?.[oldC];
  if (!e) return out;
  const map = kind === 'm' ? e.m : e.f;
  if (!map) return out;
  for (const [k, v] of Object.entries(map)) {
    if (k === name || k.startsWith(name + '(')) out.push(v);
  }
  // manual might be keyed by new class too
  return out;
}

function applyDrift(oldC, kind, name) {
  const out = [];
  if (kind === 'm') {
    const dm = DRIFT.members?.[oldC]?.m || {};
    for (const [k, v] of Object.entries(dm)) {
      if (k === name || k.startsWith(name + '(')) out.push(v);
    }
  }
  return out;
}

function translate(newC, kind, name) {
  const cands = [];
  const add = (x) => { if (x && !cands.includes(x)) cands.push(x); };
  for (const oldC of oldClassCandidates(newC)) {
    for (const v of applyMan(oldC, kind, name)) add(v);
    for (const v of applyDrift(oldC, kind, name)) add(v);
    // yarn name -> old mojmap member
    for (const yc of (revYarn[oldC] || [])) {
      const e = YARN.members?.[yc];
      if (!e) continue;
      const map = kind === 'm' ? e.m : e.f;
      const oldName = map?.[name];
      if (oldName) {
        add(oldName);
        for (const v of applyMan(oldC, kind, oldName)) add(v);
        for (const v of applyDrift(oldC, kind, oldName)) add(v);
      }
      // Also yarn ambiguous map keys: md full signatures? ignore
    }
  }
  return cands.filter(c => hasMember(newC, kind, c));
}

function resolveType(t, imports) {
  t = t.trim();
  if (t.includes('.')) {
    const parts = t.split('.');
    if (imports[parts[0]]) return imports[parts[0]] + '$' + parts.slice(1).join('$');
    return t;
  }
  return imports[t] || t;
}

function oldTypeToNew(t) {
  const arr = t.endsWith('[]') ? '[]' : '';
  let base = arr ? t.slice(0, -2) : t;
  if (base.startsWith('L') && base.endsWith(';')) {
    const inner = base.slice(1, -1);
    const n = oldToNewClass[inner.replace(/\//g, '.')];
    return 'L' + (n ? n.replace(/\./g, '/') : inner) + ';' + arr;
  }
  return t;
}

function walk(d, out = []) {
  for (const e of readdirSync(d)) {
    const p = join(d, e);
    if (statSync(p).isDirectory()) walk(p, out); else if (p.endsWith('.java')) out.push(p);
  }
  return out;
}

const issues = [];
for (const f of walk(root + '/src/main/java/dev/dov/hack/echo/client/mixin')) {
  const t = readFileSync(f, 'utf8');
  const rel = f.replace(root + '/src/main/java/dev/dov/hack/echo/client/mixin/', '').replace(/\\/g, '/');
  const imports = {};
  for (const m of t.matchAll(/^import\s+(?:static\s+)?([\w.$]+);/gm)) {
    const fq = m[1];
    imports[fq.split('.').pop()] = fq;
  }
  const mixM = t.match(/@Mixin\s*\(([^)]*)\)/s);
  let targets = [];
  if (mixM) {
    const arg = mixM[1];
    const cm = arg.match(/([\w.$]+)\.class/g);
    if (cm) targets = cm.map(x => x.replace(/\.class$/, '')).map(x => {
      const parts = x.split('.');
      if (parts.length > 1 && imports[parts[0]]) return imports[parts[0]] + '$' + parts.slice(1).join('$');
      return resolveType(x, imports);
    });
  }
  if (!targets.length) continue;
  const mcTargets = targets.filter(x => x.startsWith('net.minecraft') || x.startsWith('com.mojang'));
  if (!mcTargets.length) continue;

  const methodNames = new Set();
  for (const m of t.matchAll(/@(?:Inject|Redirect|WrapOperation|ModifyVariable|ModifyArg|ModifyConstant|ModifyArgs|ModifyExpressionValue|Overwrite)\s*\([\s\S]{0,200}?method\s*=\s*(?:"([^"]+)"|\{([^}]*)\})/g)) {
    if (m[1]) methodNames.add(m[1]);
    if (m[2]) for (const x of m[2].matchAll(/"([^"]+)"/g)) methodNames.add(x[1]);
  }
  for (const raw of methodNames) {
    const name = raw.replace(/\(.*$/, '').replace(/^.*\//, '');
    const ok = mcTargets.some(tg => hasMember(tg, 'm', name));
    if (!ok) {
      const suggestions = [...new Set(mcTargets.flatMap(tg => translate(tg, 'm', name)))];
      issues.push(`${rel}: method '${raw}' on ${mcTargets.join(',')} -> ${suggestions.length ? suggestions.join(',') : 'NO SUGGESTION'}`);
    }
  }
  const lines = t.split(/\r?\n/);
  for (let i = 0; i < lines.length; i++) {
    const line = lines[i];
    const acc = line.match(/@(Accessor|Invoker)\s*\(\s*(?:value\s*=\s*)?"([^"]+)"/);
    if (acc) {
      const kind = acc[1] === 'Accessor' ? 'f' : 'm';
      const name = acc[2];
      if (!mcTargets.some(tg => hasMember(tg, kind, name))) {
        const suggestions = [...new Set(mcTargets.flatMap(tg => translate(tg, kind, name)))];
        issues.push(`${rel}: ${acc[1]} '${name}' on ${mcTargets.join(',')} -> ${suggestions.length ? suggestions.join(',') : 'NO SUGGESTION'}`);
      }
    }
    if (/^\s*@Shadow\b/.test(line) && !/@Shadow\s*\(/.test(line)) {
      let same = line.replace(/^\s*@Shadow\b/, '').trim();
      let decl = same;
      if (!decl || (!decl.includes('(') && !decl.endsWith(';'))) {
        let j = i + 1;
        while (j < lines.length && /^\s*$/.test(lines[j])) j++;
        decl = (lines[j] || '').trim();
        if (decl.startsWith('@')) continue;
      }
      if (decl.includes('(')) {
        const before = decl.slice(0, decl.indexOf('(')).trim();
        const name = before.split(/\s+/).pop();
        if (name && !mcTargets.some(tg => hasMember(tg, 'm', name))) {
          const suggestions = [...new Set(mcTargets.flatMap(tg => translate(tg, 'm', name)))];
          issues.push(`${rel}: shadow method '${name}' on ${mcTargets.join(',')} -> ${suggestions.length ? suggestions.join(',') : 'NO SUGGESTION'}`);
        }
      } else if (decl.endsWith(';')) {
        const name = decl.slice(0, -1).trim().split(/\s+/).pop();
        if (name && !mcTargets.some(tg => hasMember(tg, 'f', name))) {
          const suggestions = [...new Set(mcTargets.flatMap(tg => translate(tg, 'f', name)))];
          issues.push(`${rel}: shadow field '${name}' on ${mcTargets.join(',')} -> ${suggestions.length ? suggestions.join(',') : 'NO SUGGESTION'}`);
        }
      }
    }
  }
  // @At targets
  for (const m of t.matchAll(/target\s*=\s*"([^"]+)"/g)) {
    const raw = m[1];
    if (!raw.startsWith('L')) continue;
    const tm = raw.match(/^L([^;]+);([\w$<>]+)(.*)$/);
    if (!tm) continue;
    const oldOwner = tm[1].replace(/\//g, '.');
    const owner = oldToNewClass[oldOwner] || oldOwner;
    if (!owner.startsWith('net.minecraft') && !owner.startsWith('com.mojang')) continue;
    let member = tm[2];
    const rest = tm[3];
    const kind = rest.startsWith('(') ? 'm' : 'f';
    if (!hasMember(owner, kind, member)) {
      const suggestions = translate(owner, kind, member);
      issues.push(`${rel}: @At ${raw} -> owner ${owner}, member '${member}' -> ${suggestions.length ? suggestions.join(',') : 'NO SUGGESTION'}`);
    }
  }
}
console.log('=== RESOLVE (' + issues.length + ')');
for (const i of issues) console.log(i);
