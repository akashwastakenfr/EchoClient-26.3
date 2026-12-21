import { readFileSync, writeFileSync } from 'node:fs';

const path = 'C:/Users/akash/EchoClient-26.3/src/main/java/dev/dov/hack/echo/client/mixin/MinecraftClientMixin.java';
let t = readFileSync(path, 'utf8');

const pairs = [
  ['method = "render"', 'method = "renderFrame"'],              // 3x
  ['method = "doAttack"', 'method = "startAttack"'],
  ['method = "handleBlockBreaking"', 'method = "continueAttack"'],
  [/method = "handleInputEvents"/g, 'method = "handleKeybinds"'],
  ['Lnet/minecraft/client/Minecraft;handleInputEvents()V', 'Lnet/minecraft/client/Minecraft;handleKeybinds()V'],
  [/method = "doItemUse"/g, 'method = "startUseItem"'],
  ['method = "setScreen"', 'method = "setScreenAndShow"'],
  ['method = "joinWorld"', 'method = "setLevel"'],
  ['method = "hasOutline"', 'method = "shouldEntityAppearGlowing"'],
  [/Lnet\/minecraft\/client\/KeyMapping;wasPressed\(\)Z/g, 'Lnet/minecraft/client/KeyMapping;consumeClick()Z'],
  ['Lnet/minecraft/client/multiplayer/ClientPacketListener;sendPacket(Lnet/minecraft/network/protocol/Packet;)V', 'Lnet/minecraft/client/multiplayer/ClientPacketListener;send(Lnet/minecraft/network/protocol/Packet;)V'],
];

for (const [o, n] of pairs) {
  const cnt = t.split(o).length - 1;
  if (cnt === 0) console.log('MISS', JSON.stringify(o));
  t = t.split(o).join(n);
  console.log('OK', cnt, JSON.stringify(o));
}

// shadow fields with usage updates (word-boundary)
for (const [o, n] of [['\\bworld\\b', 'level'], ['\\bcrosshairTarget\\b', 'hitResult'], ['\\binteractionManager\\b', 'gameMode']]) {
  const re = new RegExp(o, 'g');
  const cnt = (t.match(re) || []).length;
  t = t.replace(re, n);
  console.log('OK', cnt, o);
}

writeFileSync(path, t);
console.log('saved');
