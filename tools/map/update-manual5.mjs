import { readFileSync, writeFileSync } from 'node:fs';
const s = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', 'utf8'));
const add = (fq, table) => { s.members[fq] = { ...(s.members[fq] || {}), ...table }; };

// environment attributes: 26.3 renamed the constant and the reader method
add('net.minecraft.world.attribute.EnvironmentAttributes', { f: { RESPAWN_ANCHOR_WORKS_GAMEPLAY: 'RESPAWN_ANCHOR_WORKS' } });
add('net.minecraft.world.attribute.EnvironmentAttributeReader', { m: { getAttributeValue: 'getValue' } });
add('net.minecraft.world.level.levelgen.EnvironmentAttributes', { f: { RESPAWN_ANCHOR_WORKS_GAMEPLAY: 'RESPAWN_ANCHOR_WORKS' } });

// serverbound use item packet record accessors
add('net.minecraft.network.protocol.game.ServerboundUseItemPacket', {
  m: { getYRot: 'yRot', getXRot: 'xRot', getHand: 'hand' },
});

writeFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', JSON.stringify(s, null, 2));
console.log('manual v5 written');
