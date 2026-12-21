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
  lines.slice(0, 22).forEach(l => console.log('  ' + l.trim()));
};
jp('net.minecraft.world.item.enchantment.Enchantments', 'EFFICIENCY|MULTISHOT');
jp('net.minecraft.core.HolderLookup$RegistryLookup', 'get|Optional');
jp('net.minecraft.world.entity.LivingEntity', 'Range|range');
jp('net.minecraft.network.protocol.game.ServerboundUseItemPacket', 'public');
jp('net.minecraft.world.entity.ai.attributes.AttributeModifier\$Operation', 'ADD|MULTIPLY');
console.log('FogType:', keys.filter(k => /FogType/.test(k)));
console.log('EnvironmentAttributes-ish:', keys.filter(k => /EnvironmentAttribute|GameRules|LevelAttribute/.test(k)).slice(0, 6));
jp('net.minecraft.world.level.levelgen.EnvironmentAttributes', 'RESPAWN_ANCHOR');
console.log('ResolvableProfile:', keys.filter(k => /ResolvableProfile/.test(k)));
jp('net.minecraft.world.item.component.ResolvableProfile', 'ofDynamic|dynamic|public ResolvableProfile');
console.log('Lighting Type classes:', keys.filter(k => /Lighting\$|LightType|LightingType/.test(k)).slice(0, 8));
jp('com.mojang.blaze3d.systems.RenderSystem', 'ModelView|modelView');
jp('com.mojang.blaze3d.pipeline.RenderTarget', 'blit');
console.log('Level.isClient-ish:', keys.filter(k => /LevelReader|Level\b/.test(k)).slice(0, 4));
jp('net.minecraft.world.level.Level', 'isClient|isClientSide');
