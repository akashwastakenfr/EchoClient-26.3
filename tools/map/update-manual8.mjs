import { readFileSync, writeFileSync } from 'node:fs';
const s = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', 'utf8'));

// TextureFormat does not exist in 26.3 — replaced by renderpearl GpuFormat enum
s.classes['com.mojang.blaze3d.textures.TextureFormat'] = 'com.mojang.renderpearl.api.GpuFormat';
s.members['com.mojang.blaze3d.textures.TextureFormat'] = {
  f: {
    RED8: 'R8_UNORM',
    RGBA8: 'RGBA8_UNORM',
    RGBA8Unorm: 'RGBA8_UNORM',
    BGRA8Unorm: 'RGBA8_UNORM', // 26.3 GpuFormat has no BGRA; channel order may need a runtime check
    DEPTH32: 'D32_FLOAT',
    Depth24UnormStencil8: 'D24_UNORM_S8_UINT',
    Depth24UnormX8: 'D24_UNORM',
    Depth32Float: 'D32_FLOAT',
    Depth32FloatStencil8: 'D32_FLOAT_S8_UINT',
    RGBA16Uint: 'RGBA16_UINT',
    RGBA32Float: 'RGBA32_FLOAT',
  },
};

writeFileSync('C:/Users/akash/EchoClient-26.3/tools/map/manual.json', JSON.stringify(s, null, 2));
console.log('manual v8 written');
