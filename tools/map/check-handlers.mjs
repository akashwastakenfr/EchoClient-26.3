// Checks @Inject/@Redirect/@ModifyArgs/@WrapOperation handler params vs 26.3 target params.
// DB params are javap-style Java text ("net.minecraft.core.BlockPos"); mixin method refs carry JVM descriptors.
import { readFileSync, readdirSync, statSync } from 'node:fs';
import { join } from 'node:path';

const ROOT = 'C:/Users/akash/EchoClient-26.3';
const M = JSON.parse(readFileSync(ROOT + '/tools/map/members-26.3-p.json', 'utf8'));

const PRIM = { I: 'int', J: 'long', F: 'float', D: 'double', Z: 'boolean', B: 'byte', S: 'short', C: 'char' };

function jvmTypeToJava(t) {
  let arr = '';
  while (t.startsWith('[')) { arr += '[]'; t = t.slice(1); }
  if (PRIM[t]) return PRIM[t] + arr;
  if (t.startsWith('L') && t.endsWith(';')) return t.slice(1, -1).replace(/\//g, '.') + arr;
  return t + arr;
}
function jvmParams(desc) {
  const out = [];
  let i = 1;
  while (i < desc.length && desc[i] !== ')') {
    let start = i;
    while (desc[i] === '[') i++;
    if (desc[i] === 'L') { while (desc[i] !== ';') i++; i++; }
    else i++;
    out.push(jvmTypeToJava(desc.slice(start, i)));
  }
  return out;
}
function javapParams(text) {
  const out = [];
  let depth = 0, cur = '';
  for (const ch of text.trim()) {
    if (ch === ',' && depth === 0) { out.push(cur.trim()); cur = ''; continue; }
    if (ch === '<' || ch === '(') depth++;
    if (ch === '>' || ch === ')') depth--;
    cur += ch;
  }
  if (cur.trim()) out.push(cur.trim());
  return out.filter(x => x.length > 0);
}
function lastSeg(t) { return t.replace(/<.*>/g, '').split('.').pop().split('$').pop(); }
function typeEq(a, b) {
  if (!a || !b) return false;
  const an = a.replace(/\s+/g, ''), bn = b.replace(/\s+/g, '');
  if (an === bn) return true;
  if (lastSeg(a) === lastSeg(b)) return true;
  if (an.replace(/<.*>/g, '') === bn.replace(/<.*>/g, '')) return true;
  return false;
}

function walk(d, out = []) {
  for (const e of readdirSync(d)) {
    const p = join(d, e);
    if (statSync(p).isDirectory()) walk(p, out);
    else if (p.endsWith('.java')) out.push(p);
  }
  return out;
}

const issues = [];
for (const f of walk(ROOT + '/src/main/java/dev/dov/hack/echo/client/mixin')) {
  const src = readFileSync(f, 'utf8');
  const rel = f.replace(/\\/g, '/').replace(ROOT.replace(/\\/g, '/') + '/', '');
  const imports = {};
  for (const m of src.matchAll(/^import\s+(?:static\s+)?([\w.$]+);/gm)) imports[m[1].split('.').pop()] = m[1];
  const mixM = src.match(/@Mixin\s*\((?:value\s*=\s*)?([\w.$]+)\.class/);
  if (!mixM) continue;
  const tParts = mixM[1].split('.');
  const target = (tParts.length > 1 && imports[tParts[0]]) ? imports[tParts[0]] + '$' + tParts.slice(1).join('$') : tParts.join('.');
  const db = M[target];
  if (!db) continue;

  const annoRe = /@(Inject|Redirect|ModifyArgs|WrapOperation)\s*\(([\s\S]{0,800}?)\)\s*\n\s*((?:public|private|protected|static|final|default|abstract|\s)*)[\w.$<>,?\[\]\s]+?\s+(\w+)\s*\(([^)]*)\)\s*\{/g;
  for (const m of src.matchAll(annoRe)) {
    const anno = m[1], meta = m[2], mods = m[3] || '', handler = m[4], paramList = m[5];
    const mm = meta.match(/method\s*=\s*(?:\{([^}]*)\}|"([^"]*)")/);
    if (!mm) continue;
    const methods = (mm[1] ? [...mm[1].matchAll(/"([^"]+)"/g)].map(x => x[1]) : [mm[2]]);
    const handlerStatic = /\bstatic\b/.test(mods) || /^\s*private static|\bstatic\b/.test(paramList) === null ? /\bstatic\b/.test(mods) : false;
    const params = paramList.split(',').map(s => s.trim()).filter(Boolean)
      .map(s => s.replace(/^final\s+/, '').split(/\s+/))
      .filter(p => p.length >= 2)
      .map(p => p[p.length - 2]);
    const core = params.filter(p => !/CallbackInfo|Operation|Args|Local/.test(p));

    for (const mstr of methods) {
      const dm = mstr.match(/^([\w$<>]+)(\(([^)]*)\))?/);
      const name = dm[1], desc = dm[3];
      let tParamsList;
      if (desc !== undefined) {
        tParamsList = [jvmParams('(' + desc + ')')];
      } else {
        const cands = db.methods.filter(x => x[0] === name);
        if (!cands.length) { issues.push(`${rel}: ${handler} -> ${name} NOT FOUND`); continue; }
        tParamsList = cands.map(c => javapParams(c[1]));
      }
      let anyOk = false;
      for (const tParams of tParamsList) {
        // Redirect: handler for instance method = (receiver, ...targetParams); static handler = (...targetParams)
        // We accept: core matches tParams, or core matches [receiver?, ...tParams]
        const candidates = [tParams];
        if (anno === 'Redirect' && !handlerStatic) candidates.push([target, ...tParams]);
        for (const expected of candidates) {
          if (core.length > expected.length) continue;
          let all = true;
          for (let i = 0; i < core.length; i++) {
            if (!typeEq(core[i], expected[i])) { all = false; break; }
          }
          if (all) { anyOk = true; break; }
        }
        if (anyOk) break;
      }
      if (!anyOk) {
        issues.push(`${rel}: ${handler} (${anno} -> ${name}${desc ? '(' + desc + ')' : ''}) handler[${core.join(', ')}] vs target(${tParamsList.map(t => t.join(' | ')).join(' ;; ')})`);
      }
    }
  }
}
console.log('=== HANDLER CHECK (' + issues.length + ')');
for (const i of issues) console.log(i);
