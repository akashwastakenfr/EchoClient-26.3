// Fixes "incompatible types: X cannot be converted to Y" / "cannot be applied
// to given types" errors by renaming the enclosing method call at the caret.
// Usage: node fix-mismatch.mjs <logfile> [--apply]
import { readFileSync, writeFileSync } from 'node:fs';

const APPLY = process.argv.includes('--apply');
const LOG = process.argv[2] || 'build-log.txt';
const text = readFileSync('C:/Users/akash/EchoClient-26.3/' + LOG, 'utf8');
const blocks = text.split(/\r?\n(?=\S.*\.java:\d+: error:)/);

// old call name -> { argType -> new call name } (26.3 overload table)
const OVERLOADS = {
  multiply: { double: 'scale', float: 'scale', int: 'scale' },
  offset: { Direction: 'relative' },
  getXa: { '*': 'xa' }, // handled structurally elsewhere
};

// "method NAME in class X cannot be applied to given types" arity fixes
const ARITY = {
  getRotationVector: 'ROTVEC', // replace call with Vec3.directionFromRotation(a, b)
  swing: 'SWING',
  getX: 'CHUNK_GETX',
  getZ: 'CHUNK_GETZ',
  addMessage: 'ADDCLIENTMSG',
  hashCode: 'HASHCOMPONENTS',
  contract: 'SKIP',
};

const perFile = new Map();
let matched = 0;

for (const b of blocks) {
  const hdr = b.match(/^([A-Za-z]:\\[^:\r\n]+?\.java):(\d+): error: (.*)/);
  if (!hdr) continue;
  const [, file, lineNoS, msg] = hdr;
  const lineNo = parseInt(lineNoS, 10);
  const lines = b.split(/\r?\n/);
  const caretIdx = lines.findIndex(l => /^\s+\^\s*$/.test(l));
  if (caretIdx < 1) continue;
  const caretText = lines[caretIdx];
  const col = caretText.indexOf('^') + 1;

  let action = null;
  const mm = msg.match(/incompatible types: (double|float|int) cannot be converted to (Vec3|Vec3i|Vector4fc)/);
  if (mm) {
    action = { kind: 'SCALAR_OVERLOAD', scalar: mm[1] };
  } else if (/Direction cannot be converted to Vec3i/.test(msg)) {
    action = { kind: 'DIR_OFFSET' };
  } else {
    const am = msg.match(/method (\w+) in class [\w.$]+ cannot be applied to given types/);
    if (am && ARITY[am[1]]) action = { kind: ARITY[am[1]], name: am[1] };
    const ns = msg.match(/no suitable method found for (\w+)\(/);
    if (ns && ns[1] === 'getEntities') action = { kind: 'GETENTITIES' };
  }
  if (!action) continue;
  matched++;
  if (!perFile.has(file)) perFile.set(file, []);
  perFile.get(file).push({ lineNo, col, action, codeLine: lines[caretIdx - 1], caretText });
}

console.log('mismatch errors matched:', matched);

if (!APPLY) {
  const tally = new Map();
  for (const l of perFile.values()) for (const e of l) tally.set(e.action.kind, (tally.get(e.action.kind) || 0) + 1);
  for (const [k, c] of tally) console.log(k, c);
  process.exit(0);
}

let filesChanged = 0, applied = 0, skipped = 0;
for (const [file, list] of perFile) {
  let t = readFileSync(file, 'utf8');
  const crlf = /\r\n/.test(t);
  let lines = t.split(/\r?\n/);
  for (const { lineNo, col, action, caretText } of list) {
    const line = lines[lineNo - 1];
    if (line === undefined) { skipped++; continue; }
    const caretCol = caretText.indexOf('^') + 1;

    // find the enclosing call: scan backwards from the argument start for ".name("
    const before = line.slice(0, caretCol);
    const callMatch = before.match(/\.(\w+)\((?:[^()]|\([^()]*\))*$/);
    if (!callMatch) { skipped++; continue; }
    const callName = callMatch[1];
    const dotIdx = before.length - callMatch[0].length;                 // index of '.'
    const argStart = dotIdx + callName.length + 2;                      // first arg char
    const afterDot = line.slice(dotIdx + 1);

    let replacement = null;
    if (action.kind === 'SCALAR_OVERLOAD' && callName === 'multiply') replacement = 'scale(';
    else if (action.kind === 'DIR_OFFSET' && callName === 'offset') replacement = 'relative(';
    else if (action.kind === 'ROTVEC' && callName === 'getRotationVector') {
      // entity.getRotationVector(p, y) -> Vec3.directionFromRotation(p, y)
      const callEnd = findCallEnd(line, dotIdx + 1);
      const args = line.slice(argStart, callEnd - 1);
      lines[lineNo - 1] = line.slice(0, dotIdx) + 'net.minecraft.world.phys.Vec3.directionFromRotation(' + args + ')' + line.slice(callEnd);
      applied++;
      continue;
    } else if (action.kind === 'SWING' && callName === 'swing') {
      const callEnd = findCallEnd(line, dotIdx + 1);
      const args = line.slice(argStart, callEnd - 1);
      lines[lineNo - 1] = line.slice(0, dotIdx) + '.swing(' + args + ', SwingAnimation.DEFAULT, false)' + line.slice(callEnd);
      applied++;
      continue;
    } else if (action.kind === 'CHUNK_GETX' && callName === 'getX') replacement = null; // handled manually
    else if (action.kind === 'ADDCLIENTMSG' && callName === 'addMessage') replacement = 'addClientSystemMessage(';
    else if (action.kind === 'HASHCOMPONENTS' && callName === 'hashCode') replacement = null; // handled manually
    else if (action.kind === 'GETENTITIES') {
      skipped++;
      continue;
    } else { skipped++; continue; }

    if (replacement) {
      lines[lineNo - 1] = line.slice(0, dotIdx + 1) + replacement + line.slice(argStart);
      applied++;
    }
  }
  const out = lines.join(crlf ? '\r\n' : '\n');
  if (out !== t) { writeFileSync(file, out, 'utf8'); filesChanged++; }
}
console.log(`files patched: ${filesChanged}, applied: ${applied}, skipped: ${skipped}`);

function findCallEnd(line, startIdx) {
  // startIdx points at call name start; returns index just after ')'
  let i = line.indexOf('(', startIdx);
  let depth = 0;
  for (; i < line.length; i++) {
    if (line[i] === '(') depth++;
    else if (line[i] === ')') { depth--; if (depth === 0) return i + 1; }
  }
  return line.length;
}
