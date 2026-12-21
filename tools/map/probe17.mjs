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
const p = (fq, pat, l) => {
  const c = M[fq];
  console.log('==', l || fq);
  if (!c) { console.log('  MISSING'); return; }
  const re = new RegExp(pat);
  for (const x of c.methods) if (re.test(x[0])) console.log('  ' + x[0] + '(' + x[1] + ') -> ' + x[2]);
  for (const f of c.fields) if (re.test(f[0])) console.log('  FIELD ' + f[0] + ' : ' + f[1]);
};
console.log('RegistryKeys-ish:', keys.filter(k => /RegistryKeys|BuiltInRegistries/.test(k)).slice(0, 5));
jp('net.minecraft.core.registries.BuiltInRegistries', 'ENCHANTMENT|static');
jp('net.minecraft.world.item.enchantment.Enchantment', 'holder|getHolder|static');
p('net.minecraft.network.FriendlyByteBuf', 'writeEnum|Enum', 'FriendlyByteBuf enum');
console.log('GlConst:', keys.filter(k => /GlConst/.test(k)));
p('net.minecraft.client.Minecraft', 'Overlay|overlay|singleplayer|Singleplayer|SinglePlayer', 'Minecraft overlay/single');
p('net.minecraft.client.renderer.LevelRenderer', 'allChanged|setBlocksDirty|reload', 'LevelRenderer');
p('net.minecraft.network.protocol.game.ServerboundContainerClickPacket', 'clickType|ClickType|ContainerInput', 'ContainerClickPacket');
p('net.minecraft.world.entity.Entity', 'MoveEffect|moveEffect', 'Entity MoveEffect');
p('net.minecraft.world.entity.projectile.ProjectileUtil', 'Piercing|piercing|HitEntities', 'ProjectileUtil piercing');
p('net.minecraft.world.item.ItemStack', 'Attribute|attribute|forEachModifier', 'ItemStack attribute');
p('net.minecraft.world.item.component.ChargedProjectiles', 'Items|items|list|get', 'ChargedProjectiles');
p('net.minecraft.world.level.Level', 'Time|time|dayTime|GameTime', 'Level time');
p('net.minecraft.world.entity.InterpolationHandler', 'position|Position', 'InterpolationHandler');
