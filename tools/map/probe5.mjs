import { readFileSync } from 'node:fs';
const M = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/members-26.3.json', 'utf8'));
const p = (fq, pat, l) => {
  const c = M[fq];
  console.log('==', l || fq);
  if (!c) { console.log('  MISSING'); return; }
  const re = new RegExp(pat);
  for (const x of c.methods) if (re.test(x[0])) console.log('  ' + x[0] + '(' + x[1] + ') -> ' + x[2]);
  for (const f of c.fields) if (re.test(f[0])) console.log('  FIELD ' + f[0] + ' : ' + f[1]);
};
p('net.minecraft.world.level.block.state.properties.Direction$Axis', 'HORIZONTAL|VERTICAL', 'Axis');
p('net.minecraft.core.Direction$Axis', 'HORIZONTAL|VERTICAL', 'Direction$Axis');
p('net.minecraft.client.multiplayer.ClientPacketListener', 'PlayerListEntry|PlayerInfo|Player ', 'ClientPacketListener');
p('net.minecraft.core.RegistryAccess', 'Optional|lookup|Holder|get', 'RegistryAccess');
p('net.minecraft.world.effect.MobEffect', 'Instant', 'MobEffect');
p('net.minecraft.world.entity.player.Player', 'Name|name', 'Player name');
p('net.minecraft.world.entity.Entity', 'stream|SelfAndPassengers', 'Entity stream');
p('net.minecraft.client.Options', 'hideGui|hide', 'Options');
p('net.minecraft.core.Direction$AxisDirection', 'offset|step', 'AxisDirection');
p('com.mojang.blaze3d.systems.RenderSystem', 'output', 'RenderSystem output');
p('com.mojang.blaze3d.platform.InputConstants$Type', 'KEYSYM|KEYBOARD', 'InputConstants$Type');
p('net.minecraft.world.entity.projectile.ProjectileUtil', 'Collision|HitResult', 'ProjectileUtil');
p('com.mojang.blaze3d.pipeline.Lighting', 'Type|setup|flat', 'Lighting');
