// Structural rewrites for 26.3 API shape changes that a rename cannot express.
import { readFileSync, writeFileSync, readdirSync } from 'node:fs';
import { join } from 'node:path';

const ROOT = 'C:/Users/akash/EchoClient-26.3/src/main/java';
const DRY = process.argv.includes('--dry');

function walk(dir, out = []) {
  for (const e of readdirSync(dir, { withFileTypes: true })) {
    const p = join(dir, e.name);
    if (e.isDirectory()) walk(p, out);
    else if (p.endsWith('.java')) out.push(p);
  }
  return out;
}

// receivers on which the old Minecraft facade methods appear
const MC_RECV = String.raw`(Minecraft\.getInstance\(\)|CLIENT|client|mc|minecraft|minecraftClient)`;
const rules = [
  // mc.screen (field read) -> mc.gui.screen()
  { re: new RegExp(`\\b${MC_RECV}\\.screen(?![A-Za-z0-9_$(])`, 'g'), to: '$1.gui.screen()' },
  // mc.setScreen(x) -> mc.gui.setScreen(x)
  { re: new RegExp(`\\b${MC_RECV}\\.setScreen\\(`, 'g'), to: '$1.gui.setScreen(' },
  // mc.getMainRenderTarget() -> mc.gameRenderer.mainRenderTarget()
  { re: new RegExp(`\\b${MC_RECV}\\.getMainRenderTarget\\(\\)`, 'g'), to: '$1.gameRenderer.mainRenderTarget()' },
  // mc.renderBuffers() -> mc.gameRenderer.renderBuffers()
  { re: new RegExp(`\\b${MC_RECV}\\.renderBuffers\\(\\)`, 'g'), to: '$1.gameRenderer.renderBuffers()' },
  // entity type constants moved to EntityTypes
  { re: /\bEntityType\.(PLAYER|ARMOR_STAND|CHEST_MINECART|END_CRYSTAL|ENDER_PEARL|GLOW_ITEM_FRAME|ITEM_FRAME|PAINTING|WIND_CHARGE)\b/g, to: 'EntityTypes.$1' },
  // block entity type constants moved to BlockEntityTypes
  { re: /\bBlockEntityType\.(BARREL|CHEST|SHULKER_BOX|ENDER_CHEST|TRAPPED_CHEST|HOPPER|FURNACE|DISPENSER|DROPPER|JUKEBOX|SIGN|CRAFTER|VAULT|BANNER|SKULL|BEACON|BELL|LECTERN)\b/g, to: 'BlockEntityTypes.$1' },
  // InputConstants.grabOrReleaseMouse(window, grab, x, y) -> grab/release pair is
  // handled manually (ternary), count occurrences
];

let changed = 0, total = 0;
const perRule = new Map();
for (const file of walk(ROOT)) {
  let text = readFileSync(file, 'utf8');
  const orig = text;
  for (const r of rules) {
    text = text.replace(r.re, (...args) => {
      total++;
      const groups = args.slice(0, -2);
      return r.to.replace(/\$(\d)/g, (_, i) => groups[+i] ?? '');
    });
  }
  if (text !== orig) { writeFileSync(file, text, 'utf8'); changed++; }
}
console.log(`files changed: ${changed}, rewrites: ${total}`);
