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
  lines.slice(0, 14).forEach(l => console.log('  ' + l.trim()));
};
console.log('GuiEntity-ish:', keys.filter(k => /GuiEntity|EntityGui/.test(k)));
console.log('Enchant-ish:', keys.filter(k => /Enchantments$|EnchantmentRegistry/.test(k)));
console.log('chat component getters:', keys.filter(k => { const c = M[k]; return c && c.methods.some(x => x[2] === 'net.minecraft.client.gui.components.ChatComponent'); }));
jp('net.minecraft.network.protocol.game.VecDelta', 'public|abstract');
jp('net.minecraft.world.item.component.KineticWeapon$Condition', 'isSatisfied|satisfied|public');
jp('net.minecraft.world.level.LevelHeightAccessor', 'MinY|minY|getMinBuild|MaxY');
jp('net.minecraft.client.gui.render.state.GuiRenderState', 'public');
