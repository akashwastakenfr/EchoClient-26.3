import { readFileSync, writeFileSync } from 'node:fs';
const s = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', 'utf8'));
const add = (fq, table) => { s.members[fq] = { ...(s.members[fq] || {}), ...table }; };

add('net.minecraft.world.phys.Vec3', { m: { ...(s.members['net.minecraft.world.phys.Vec3']?.m || {}), 'multiply(double)': 'scale', 'multiply(float)': 'scale' } });
add('net.minecraft.core.BlockPos', { m: { ...(s.members['net.minecraft.core.BlockPos']?.m || {}), 'offset(Direction)': 'relative' } });
add('net.minecraft.client.gui.components.ChatComponent', { m: { addMessage: 'addClientSystemMessage' } });
add('net.minecraft.client.renderer.texture.TextureAtlas', { m: {} });
add('net.minecraft.world.item.ItemStack', { m: { ...(s.members['net.minecraft.world.item.ItemStack']?.m || {}) } });

writeFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', JSON.stringify(s, null, 2));
console.log('manual v7 written');
