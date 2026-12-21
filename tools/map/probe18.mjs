import { readFileSync } from 'node:fs';
import { execFileSync } from 'node:child_process';
const JAR = 'C:/Users/akash/AppData/Local/Temp/opencode/maps/client-26.3.jar';
const M = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/members-26.3.json', 'utf8'));
const keys = Object.keys(M);
const jp = (fq, pat) => {
  let out = '';
  try { out = execFileSync('javap', ['-cp', JAR, fq], { maxBuffer: 1 << 26 }).toString(); }
  catch (e) { out = (e.stdout || '').toString(); }
  console.log('==', fq);
  const lines = out.split(/\r?\n/).filter(l => new RegExp(pat, 'i').test(l));
  if (!lines.length) console.log('  (no match)');
  lines.slice(0, 16).forEach(l => console.log('  ' + l.trim()));
};
const p = (fq, pat, l) => {
  const c = M[fq];
  console.log('==', l || fq);
  if (!c) { console.log('  MISSING'); return; }
  const re = new RegExp(pat);
  for (const x of c.methods) if (re.test(x[0])) console.log('  ' + x[0] + '(' + x[1] + ') -> ' + x[2]);
};
jp('net.minecraft.core.Registry', 'get\\(|Optional|value');
console.log('Registries keys class:', keys.filter(k => /registries\.Registries|Registries$/.test(k)).slice(0, 4));
jp('net.minecraft.world.entity.projectile.ProjectileUtil', 'Pierc|Collisions');
jp('net.minecraft.world.item.component.AttackRange', 'HitResult|hit|getHit');
jp('net.minecraft.world.entity.Entity\$MoveEffect', 'public');
jp('net.minecraft.world.entity.Entity', 'getMoveEffect|MoveEffect');
jp('net.minecraft.world.entity.InterpolationHandler', 'public');
jp('net.minecraft.client.renderer.LevelRenderer', 'allChanged|changed|setSectionDirty|reload');
jp('net.minecraft.network.protocol.game.ServerboundContainerClickPacket', 'public');
jp('net.minecraft.world.level.Level', 'GameTime|gameTime|dayTime|Time');
console.log('VecDelta impls:', keys.filter(k => { const c = M[k]; return c && c.methods.some(x => x[0] === 'decode' && x[2] === 'net.minecraft.world.entity.PositionPath'); }).slice(0, 8));
jp('net.minecraft.world.entity.PositionPath\$Type', 'public');
