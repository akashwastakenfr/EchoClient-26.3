import { readFileSync } from 'node:fs';
import { execFileSync } from 'node:child_process';
const JAR = 'C:/Users/akash/AppData/Local/Temp/opencode/maps/client-26.3.jar';
const jp = (fq, pat) => {
  let out = '';
  try { out = execFileSync('javap', ['-cp', JAR, fq], { maxBuffer: 1 << 26 }).toString(); }
  catch (e) { out = (e.stdout || '').toString(); }
  console.log('==', fq);
  const lines = out.split(/\r?\n/).filter(l => new RegExp(pat, 'i').test(l));
  if (!lines.length) console.log('  (no match)');
  lines.slice(0, 24).forEach(l => console.log('  ' + l.trim()));
};
jp('net.minecraft.network.chat.FormattedText', 'static|styled');
jp('net.minecraft.util.FormattedCharSequence', 'static|styled');
jp('net.minecraft.core.BlockPos', 'static');
jp('net.minecraft.world.item.component.ResolvableProfile', 'static|Dynamic');
jp('net.minecraft.world.entity.PositionPath', 'public');
jp('net.minecraft.network.protocol.game.ClientboundMoveEntityPacket', 'public');
jp('net.minecraft.client.renderer.fog.FogRenderer', 'public');
