import { readFileSync, readdirSync, statSync } from 'node:fs';
import { join } from 'node:path';
import { execFileSync } from 'node:child_process';

const JAR = process.env.TEMP + '/opencode/maps/client-26.3.jar';
const root = 'C:/Users/akash/EchoClient-26.3/src/main/java/dev/dov/hack/echo/client/mixin';
function walk(d, out=[]) { for (const e of readdirSync(d)) { const p=join(d,e); if (statSync(p).isDirectory()) walk(p,out); else if (p.endsWith('.java')) out.push(p); } return out; }

const classCache = new Map();
function getClassInfo(fqn) {
  if (classCache.has(fqn)) return classCache.get(fqn);
  let out;
  try {
    out = execFileSync('javap', ['-p', '-cp', JAR, fqn], { encoding: 'utf8', stdio: ['ignore','pipe','pipe'] });
  } catch (e) {
    const r = { exists: false, methods: new Set(), fields: new Set(), superName: null };
    classCache.set(fqn, r);
    return r;
  }
  const lines = out.split(/\r?\n/);
  const header = lines.find(l => /\b(class|interface|enum|record)\b/.test(l) && !l.includes('Compiled from')) || '';
  const methods = new Set();
  const fields = new Set();
  for (const line of lines) {
    const s = line.trim();
    if (!s.endsWith(';')) continue;
    if (s.startsWith('static {}')) continue;
    // method: contains '(' before ';'
    const p = s.indexOf('(');
    if (p >= 0) {
      const before = s.slice(0, p).trim();
      const name = before.split(/\s+/).pop();
      if (name) methods.add(name);
    } else {
      // field: last token before ;
      const before = s.slice(0, -1).trim();
      const name = before.split(/\s+/).pop();
      if (name) fields.add(name);
    }
  }
  let superName = null;
  const em = header.match(/extends\s+([\w$.]+)/);
  if (em && !em[1].startsWith('java.')) superName = em[1];
  const r = { exists: true, methods, fields, superName, header };
  classCache.set(fqn, r);
  return r;
}
function hasMember(fqn, kind, name, seen = new Set()) {
  if (!fqn || seen.has(fqn)) return false;
  seen.add(fqn);
  const info = getClassInfo(fqn);
  if (!info.exists) return false;
  if (kind === 'm' ? info.methods.has(name) : info.fields.has(name)) return true;
  if (info.superName && hasMember(info.superName, kind, name, seen)) return true;
  return false;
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

const issues = [];
const externals = [];
for (const f of walk(root)) {
  const t = readFileSync(f, 'utf8');
  const rel = f.replace(root+'/', '').replace(/\\/g,'/');
  const imports = {};
  for (const m of t.matchAll(/^import\s+(?:static\s+)?([\w.$]+);/gm)) {
    const fq = m[1];
    const simple = fq.split('.').pop();
    imports[simple] = fq;
    const parts = fq.split('.');
    if (parts.length >= 2) imports[parts.slice(-2).join('.')] = fq;
  }
  const mixM = t.match(/@Mixin\s*\(([^)]*)\)/s);
  let targets = [];
  if (mixM) {
    const arg = mixM[1];
    const cm = arg.match(/([\w.$]+)\.class/g);
    if (cm) {
      targets = cm.map(x => x.replace(/\.class$/, '')).map(x => {
        const parts = x.split('.');
        if (parts.length > 1 && imports[parts[0]]) return imports[parts[0]] + '$' + parts.slice(1).join('$');
        return resolveType(x, imports);
      });
    } else {
      const sm = arg.match(/targets\s*=\s*"([^"]+)"/);
      if (sm) {
        targets = [sm[1]];
        externals.push(rel + ' -> ' + sm[1]);
      } else if (/EXTERNAL_|targets\s*=/.test(arg)) {
        externals.push(rel + ' -> ' + arg.replace(/\s+/g,' ').slice(0,80));
      }
    }
  }
  if (targets.length === 0) { issues.push(`${rel}: NO TARGET`); continue; }
  for (const target of targets) {
    if (!target.startsWith('net.minecraft') && !target.startsWith('com.mojang')) { externals.push(rel + ' -> ' + target); continue; }
    if (!getClassInfo(target).exists) { issues.push(`${rel}: TARGET CLASS MISSING: ${target}`); continue; }
  }
  // method targets
  const methodNames = new Set();
  for (const m of t.matchAll(/@(?:Inject|Redirect|WrapOperation|ModifyVariable|ModifyArg|ModifyConstant|Overwrite)\s*\([\s\S]{0,160}?method\s*=\s*(?:"([^"]+)"|\{([^}]*)\})/g)) {
    if (m[1]) methodNames.add(m[1].replace(/\(.*$/, ''));
    if (m[2]) for (const x of m[2].matchAll(/"([^"]+)"/g)) methodNames.add(x[1].replace(/\(.*$/, ''));
  }
  for (const name of methodNames) {
    if (!targets.some(tg => hasMember(tg, 'm', name))) issues.push(`${rel}: MISSING method target '${name}' on ${targets.join(',')}`);
  }
  // @Accessor / @Invoker / @Shadow annotations
  const rawLines = t.split(/\r?\n/);
  for (let i = 0; i < rawLines.length; i++) {
    const line = rawLines[i];
    const acc = line.match(/@(Accessor|Invoker)\s*\(\s*(?:value\s*=\s*)?"([^"]+)"/);
    if (acc) {
      const kind = acc[1] === 'Accessor' ? 'f' : 'm';
      const name = acc[2];
      if (kind === 'f' && !targets.some(tg => hasMember(tg, 'f', name))) issues.push(`${rel}: MISSING accessor field '${name}' on ${targets.join(',')}`);
      if (kind === 'm' && !targets.some(tg => hasMember(tg, 'm', name))) issues.push(`${rel}: MISSING invoker method '${name}' on ${targets.join(',')}`);
    }
    if (/^\s*@Shadow\b/.test(line) && !/@Shadow\s*\(/.test(line)) {
      let same = line.replace(/^\s*@Shadow\b/, '').trim();
      let decl = same;
      if (!decl || (!decl.includes('(') && !decl.endsWith(';'))) {
        let j = i + 1;
        while (j < rawLines.length && /^\s*$/.test(rawLines[j])) j++;
        decl = (rawLines[j] || '').trim();
        if (decl.startsWith('@')) continue;
      }
      if (decl.includes('(')) {
        const before = decl.slice(0, decl.indexOf('(')).trim();
        const name = before.split(/\s+/).pop();
        if (name && !targets.some(tg => hasMember(tg, 'm', name))) issues.push(`${rel}: MISSING shadow method '${name}' on ${targets.join(',')}`);
      } else if (decl.endsWith(';')) {
        const name = decl.slice(0, -1).trim().split(/\s+/).pop();
        if (name && !targets.some(tg => hasMember(tg, 'f', name))) issues.push(`${rel}: MISSING shadow field '${name}' on ${targets.join(',')}`);
      }
    }
  }
  // @At targets
  for (const m of t.matchAll(/target\s*=\s*"(L[^;"]+;[\w$<>]+(?:\([^)]*\))?[^"]*)"/g)) {
    const raw = m[1];
    const tm = raw.match(/^L([^;]+);([\w$<>]+)(.*)$/);
    if (!tm) continue;
    const owner = tm[1].replace(/\//g, '.');
    const member = tm[2];
    const rest = tm[3];
    const kind = rest.startsWith('(') ? 'm' : 'f';
    if (owner.startsWith('net.minecraft') || owner.startsWith('com.mojang')) {
      if (!hasMember(owner, kind, member)) issues.push(`${rel}: MISSING @At target ${owner}.${member}`);
    }
  }
}
console.log('=== ISSUES (' + issues.length + ')');
for (const i of issues) console.log(i);
console.log('=== EXTERNALS');
for (const n of externals) console.log(n);
