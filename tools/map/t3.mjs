import { readFileSync } from 'node:fs';
const MAP = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/yarn-to-mojmap.json', 'utf8'));
const MANUAL = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', 'utf8'));
const HIERraw = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/hierarchy.json', 'utf8'));
console.log('HIER has InputConstants$Key:', !!HIERraw['com.mojang.blaze3d.platform.InputConstants$Key']);
const MAPK = 'net.minecraft.client.util.InputUtil$Key';
console.log('yarn InputUtil$Key in classes:', MAP.classes[MAPK]);
console.log('yarn InputUtil$Key in members:', !!MAP.members[MAPK]);
console.log('manual InputConstants$Key:', JSON.stringify(MANUAL.members['com.mojang.blaze3d.platform.InputConstants$Key']));
// find what yarn classes map to a moj class with simple name Key
console.log('moj classes ending InputConstants$Key:', Object.entries(MAP.classes).filter(([k, v]) => v.endsWith('InputConstants$Key')).map(([k, v]) => k + ' -> ' + v));
