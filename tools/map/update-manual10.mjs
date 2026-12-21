import { readFileSync, writeFileSync } from 'node:fs';
const s = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', 'utf8'));
s.classes['net.minecraft.network.protocol.game.ServerboundMovePlayerPacket$PositionAndOnGround'] =
  'net.minecraft.network.protocol.game.ServerboundMovePlayerPacket$Pos';
writeFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', JSON.stringify(s, null, 2));
console.log('Pos class added');
