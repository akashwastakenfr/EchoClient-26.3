import { readFileSync } from 'node:fs';
import { execFileSync } from 'node:child_process';
const JAR = 'C:/Users/akash/AppData/Local/Temp/opencode/maps/client-26.3.jar';
const M = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/members-26.3.json', 'utf8'));
const keys = Object.keys(M);
const show = (fq, pat) => {
  let out = '';
  try { out = execFileSync('javap', ['-cp', JAR, fq], { maxBuffer: 1 << 26 }).toString(); }
  catch (e) { out = (e.stdout || '').toString(); }
  console.log('==', fq);
  const lines = out.split(/\r?\n/).filter(l => new RegExp(pat, 'i').test(l));
  if (!lines.length) console.log('  (no match)');
  lines.slice(0, 20).forEach(l => console.log('  ' + l.trim()));
};
show('net.minecraft.client.renderer.entity.GuiEntityRenderer', 'render|init|GuiEntityRenderer\\(');
show('net.minecraft.network.protocol.game.ServerboundUseItemPacket', 'Rot|rot|yRot|xRot');
show('net.minecraft.world.item.component.Weapon', 'ondition|isSatisfied|dismount|knockback|damage');
console.log('Condition-ish classes:', keys.filter(k => /Condition\b/.test(k) && /item|weapon|enchant/i.test(k)).slice(0, 10));
show('net.minecraft.world.item.Enchantments', 'EFFICIENCY|MULTISHOT');
show('net.minecraft.network.protocol.game.VecDelta', 'public double|public float|x\\(|y\\(|z\\(');
show('net.minecraft.world.level.Level', 'MinY|minY|getMaxY|MaxY|MinBuild|getMinBuild');
show('net.minecraft.client.Minecraft', 'Chat|chat');
show('net.minecraft.client.renderer.RenderBuffers', 'public');
show('com.mojang.blaze3d.platform.CrossFrameResourcePool', 'public');
console.log('CrossFrameResourcePool classes:', keys.filter(k => /CrossFrameResourcePool/.test(k)));
show('net.minecraft.client.renderer.entity.state.GuiEntityRenderState', 'public');
