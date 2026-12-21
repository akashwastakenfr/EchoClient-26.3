import { readFileSync, writeFileSync } from 'node:fs';
const s = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', 'utf8'));
s.classes['com.mojang.blaze3d.vertex.VertexFormat'] = 'com.mojang.renderpearl.api.vertex.VertexFormat';
s.classes['com.mojang.blaze3d.systems.GpuDevice'] = 'com.mojang.renderpearl.api.device.GpuDevice';
s.classes['net.minecraft.client.renderer.CachedOrthoProjectionMatrixBuffer'] = 'net.minecraft.client.renderer.ProjectionMatrixBuffer';
s.classes['com.mojang.blaze3d.textures.GpuTexture'] = 'com.mojang.renderpearl.api.textures.GpuTexture';
writeFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', JSON.stringify(s, null, 2));
console.log('classes added');
