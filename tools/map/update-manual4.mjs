import { readFileSync, writeFileSync } from 'node:fs';
const s = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', 'utf8'));
const add = (fq, table) => { s.members[fq] = { ...(s.members[fq] || {}), ...table }; };

add('net.minecraft.network.chat.FormattedText', { m: { 'styled(String,Style)': 'of', 'styled': 'of' } });
add('net.minecraft.util.FormattedCharSequence', { m: { 'styledForwardsVisitedString(String,Style)': 'forward', styledForwardsVisitedString: 'forward' } });
add('net.minecraft.world.item.component.ResolvableProfile', { m: { 'ofDynamic(String)': 'createUnresolved', ofDynamic: 'createUnresolved' } });
add('net.minecraft.client.Minecraft', { m: { ...(s.members['net.minecraft.client.Minecraft']?.m || {}), send: 'execute' } });
add('net.minecraft.client.multiplayer.MultiPlayerGameMode', { m: { ...(s.members['net.minecraft.client.multiplayer.MultiPlayerGameMode']?.m || {}), handleInventoryMouseClick: 'handleContainerInput' } });
add('net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen', { m: { getScreenHandler: 'getMenu' } });
add('net.minecraft.client.gui.screens.inventory.AbstractContainerScreen', { m: { getScreenHandler: 'getMenu' } });
add('net.minecraft.world.phys.Vec3', { m: { ...(s.members['net.minecraft.world.phys.Vec3']?.m || {}), ofCenter: 'atCenterOf' } });
add('net.minecraft.core.BlockPos', { m: { 'getSquaredDistance(Vec3)': 'distToCenterSqr', 'getSquaredDistance(Position)': 'distToCenterSqr', 'getSquaredDistance(Vec3i)': 'distSqr', 'getSquaredDistance(BlockPos)': 'distSqr' } });
add('net.minecraft.client.multiplayer.ClientLevel', { m: { ...(s.members['net.minecraft.client.multiplayer.ClientLevel']?.m || {}), getEnabledFeatures: 'enabledFeatures' } });

writeFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', JSON.stringify(s, null, 2));
console.log('manual v4 written');
