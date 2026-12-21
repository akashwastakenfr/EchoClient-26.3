import { readFileSync, writeFileSync } from 'node:fs';
const s = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', 'utf8'));

// InteractionResult$SwingSource enum rename
s.members['net.minecraft.world.InteractionResult$SwingSource'] = {
  f: { CLIENT: 'PREDICTED', SERVER: 'SERVER_ONLY' },
};
// yarn Axis.HORIZONTAL (Iterable<Direction>) -> mojmap Direction$Plane.HORIZONTAL
s.members['net.minecraft.core.Direction'] = s.members['net.minecraft.core.Direction'] || { f: {} };
// Level.getTopY -> getHeight
const lvl = (s.members['net.minecraft.world.level.Level'] = s.members['net.minecraft.world.level.Level'] || { m: {} });
lvl.m['getTopY(Types,int,int)'] = 'getHeight';
lvl.m['getTopY(Heightmap.Types,int,int)'] = 'getHeight';
lvl.m['getTopY'] = 'getHeight';

writeFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', JSON.stringify(s, null, 2));
console.log('manual updated');
