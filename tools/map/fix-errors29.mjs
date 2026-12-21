import { readFileSync, writeFileSync } from 'node:fs';
const base = 'C:/Users/akash/EchoClient-26.3/src/main/java/dev/dov/hack/echo/client/';
function edit(rel, pairs) {
  const f = base + rel;
  let t = readFileSync(f, 'utf8');
  for (const [re, rep] of pairs) {
    const before = t;
    t = t.replace(re, rep);
    if (t === before) console.log('NO MATCH', rel, re);
  }
  writeFileSync(f, t);
  console.log('patched', rel);
}

edit('modules/impl/render/AimVisualizer.java', [
  [/AABB search = AABB\.of\(minimum, hitboxMargin, hitboxMargin, hitboxMargin\)\r?\n\s*\.stretch\(maximum\.subtract\(minimum\)\)\.expand\(1\.0\);/,
   'AABB search = new AABB(\n                minimum.x - hitboxMargin / 2.0, minimum.y - hitboxMargin / 2.0, minimum.z - hitboxMargin / 2.0,\n                minimum.x + hitboxMargin / 2.0, minimum.y + hitboxMargin / 2.0, minimum.z + hitboxMargin / 2.0)\n                .expandTowards(maximum.subtract(minimum)).inflate(1.0);'],
]);

edit('modules/impl/world/AttributeMine.java', [
  ['EnchantmentHelper.getLevel(efficiency.get(), stack)', 'EnchantmentHelper.getItemEnchantmentLevel(efficiency.get(), stack)'],
]);
edit('modules/impl/world/AutoTool.java', [
  ['EnchantmentHelper.getLevel(efficiency.get(), stack)', 'EnchantmentHelper.getItemEnchantmentLevel(efficiency.get(), stack)'],
]);

edit('modules/impl/combat/Backtrack.java', [
  [/serverTargetPosition = new Vec3\(\r?\n\s*Packets\.applyRelativeDelta\(serverTargetPosition\.x, relative\.getXa\(\)\), Packets\.applyRelativeDelta\(serverTargetPosition\.y, relative\.getYa\(\)\), Packets\.applyRelativeDelta\(serverTargetPosition\.z, relative\.getZa\(\)\)\);/,
   'VecDeltaCodec codec = new VecDeltaCodec();\n                codec.setBase(serverTargetPosition);\n                serverTargetPosition = relative.getPositionDelta().decode(codec).endPosition();'],
]);

edit('modules/impl/combat/Criticals.java', [
  ['client.player.connection.sendPacket(', 'client.player.connection.send('],
]);

edit('modules/impl/combat/Piercing.java', [
  [/if \(!ray\.player\(\)\.entityInteractionRange\(\)\.isWithinRange\(ray\.player\(\), position\)\) \{\r?\n\s*continue;\r?\n\s*\}/,
   'double interactionRange = ray.player().entityInteractionRange();\n            if (ray.start().distanceToSqr(position) > interactionRange * interactionRange) {\n                continue;\n            }'],
]);

edit('modules/impl/combat/XBow.java', [
  ['cart.getBoundingBox().deflate(CART_INSET).raycast(start, end)', 'cart.getBoundingBox().deflate(CART_INSET).clip(start, end)'],
]);
