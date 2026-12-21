// Consolidated idempotent repair pass for fixes lost in a git checkout.
import { readFileSync, writeFileSync, readdirSync } from 'node:fs';
import { join } from 'node:path';

const ROOT = 'C:/Users/akash/EchoClient-26.3/src/main/java';

function walk(dir, out = []) {
  for (const e of readdirSync(dir, { withFileTypes: true })) {
    const p = join(dir, e.name);
    if (e.isDirectory()) walk(p, out);
    else if (p.endsWith('.java')) out.push(p);
  }
  return out;
}

let changed = 0;
for (const file of walk(ROOT)) {
  let text = readFileSync(file, 'utf8');
  const orig = text;

  text = text.replace(/\bjumpFromGroundFromGround\b/g, 'jumpFromGround');
  text = text.replace(/\.writeEnumConstant\(/g, '.writeEnum(');
  text = text.replace(/\bworld\.isClient\(\)/g, 'world.isClientSide()');
  text = text.replace(/\.isSingleplayer\(\)/g, '.hasSingleplayerServer()');
  text = text.replace(/\.gameRenderer\.getMainCamera\(\)/g, '.gameRenderer.mainCamera()');
  text = text.replace(/\.levelRenderer\.allChanged\(\)/g, '.levelRenderer.resetLevelRenderData()');
  text = text.replace(/\.clickType\(\)\.name\(\)/g, '.containerInput().name()');
  text = text.replace(/\.applyAttributeModifiers\(/g, '.forEachModifier(');
  text = text.replace(/\.collectPiercingCollisions\(/g, '.getHitEntitiesAlong(');
  text = text.replace(/\.getHitResult\(player/g, '.getClosesetHit(player');
  text = text.replace(/\.getPlayerListEntry\(/g, '.getPlayerInfo(');
  text = text.replace(/\.getTextures\(/g, '.textures(');
  text = text.replace(/interpolator\.position\(\)/g, 'interpolator.target().position()');
  text = text.replace(/client\.level\.environmentAttributes\(\)\.getAttributeValue\(/g,
    '((net.minecraft.world.attribute.EnvironmentAttributeReader) client.level.environmentAttributes()).getValue(');
  text = text.replace(/\.getKey\(entry\)\.orElse\(/g, '.getResourceKey($1).orElse(');
  text = text.replace(/client\.level\.registryAccess\(\)\.getOptionalEntry\((Enchantments\.\w+)\)/g,
    'client.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get($1)');

  // InputAccessor: fix bogus duplicate import
  if (file.endsWith('InputAccessor.java')) {
    text = text.replace(/import net\.minecraft\.world\.entity\.player\.ClientInput;/g, 'import net.minecraft.world.entity.player.Input;');
    text = text.replace(/\bInput getPlayerInput\(\);/g, 'Input getPlayerInput();');
  }

  // MinecraftRenderState.getOverlay(): MC API removed
  if (file.endsWith('MinecraftRenderState.java')) {
    text = text.replace(/return Minecraft\.getInstance\(\)\.getOverlay\(\);/,
      'return null; // 26.3 removed Minecraft.getOverlay()');
  }

  if (text !== orig) { writeFileSync(file, text, 'utf8'); changed++; console.log('fixed', file.split(/src[\\\/]main[\\\/]java[\\\/]/)[1]); }
}
console.log('files fixed:', changed);
