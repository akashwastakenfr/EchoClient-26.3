import { readFileSync } from 'node:fs';
import { execFileSync } from 'node:child_process';
const M = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/members-26.3.json', 'utf8'));
const JAR = process.env.MC_JAR || 'C:/Users/akash/AppData/Local/Temp/opencode/maps/client-26.3.jar';
const jp = (fq) => {
  try {
    return execFileSync('javap', ['-cp', JAR, fq], { maxBuffer: 1 << 26 }).toString();
  } catch (e) { return (e.stdout || '').toString(); }
};
const show = (fq, pat) => {
  const out = jp(fq).split(/\r?\n/).filter(l => new RegExp(pat).test(l));
  console.log('==', fq);
  out.slice(0, 18).forEach(l => console.log('  ' + l.trim()));
};
show('net.minecraft.core.HolderLookup$RegistryLookup', 'get\\(|Optional|lookup');
show('net.minecraft.network.protocol.game.VecDelta', 'x\\(|y\\(|z\\(|getX|public double|public float|public long');
show('net.minecraft.network.chat.FormattedText', 'styled|visit|Styled');
show('net.minecraft.util.FormattedCharSequence', 'styled|visit|Styled');
show('net.minecraft.world.level.CardinalLighting$Type', 'public static');
show('com.mojang.blaze3d.platform.Lighting', 'public');
show('net.minecraft.client.gui.Gui', 'ChatComponent|chat');
show('net.minecraft.client.renderer.GameRenderer', 'submit|Storage|feature|lighting');
show('net.minecraft.world.level.Level', 'MinY|minY|getMin|Bottom|getMaxY|MaxY');
show('net.minecraft.core.BlockPos', 'findClosest|closest|Closest|find');
show('net.minecraft.client.Minecraft', 'uuid|Uuid|UUID|NameAndId|equals');
show('net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket', 'public');
