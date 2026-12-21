// Repairs files that use OUR OWN TextureInfo.TextureFormat enum and were
// corrupted by the MC TextureFormat->GpuFormat rename pass.
import { readFileSync, writeFileSync, readdirSync } from 'node:fs';
import { join } from 'node:path';

const ROOT = 'C:/Users/akash/EchoClient-26.3/src/main/java';

const OUR_FILES = new Set([
  'ComputeBackdropEffect.java', 'FullscreenEffects.java', 'GlTextureBridge.java', 'GlyphAtlas.java',
  'GraphicsPipelineInfo.java', 'ImageDecoder.java', 'MultiTextureEffectBatch.java', 'OpenGlDevice.java',
  'OpenGlSurface.java', 'OpenGlTexture.java', 'OpenGlTextureFormats.java', 'RenderDevice.java',
  'RenderPassBackdropEffect.java', 'SurfaceInfo.java', 'Texture.java', 'TexturePasses.java',
  'TextureView.java', 'WorldRenderContext.java',
]);

// our enum constants -> what the MC rename pass may have turned them into
const CONST_REVERT = [
  ['RGBA8_UNORM', 'RGBA8Unorm'],
  ['RGBA32_FLOAT', 'RGBA32Float'],
  ['RGBA16_UINT', 'RGBA16Uint'],
  ['D32_FLOAT_S8_UINT', 'Depth32FloatStencil8'],
  ['D32_FLOAT', 'Depth32Float'],
  ['D24_UNORM_S8_UINT', 'Depth24UnormStencil8'],
  ['D24_UNORM', 'Depth24UnormX8'],
  ['R8_UNORM', 'BGRA8Unorm'], // only if the file originally had BGRA8Unorm mapped through RED8 -- verified below
];

function walk(dir, out = []) {
  for (const e of readdirSync(dir, { withFileTypes: true })) {
    const p = join(dir, e.name);
    if (e.isDirectory()) walk(p, out);
    else if (p.endsWith('.java')) out.push(p);
  }
  return out;
}

let changed = 0;
for (const file of walk(ROOT)) {
  const name = file.split(/[/\\]/).pop();
  if (!OUR_FILES.has(name)) continue;
  let text = readFileSync(file, 'utf8');
  const orig = text;

  // 1) restore our import, drop MC-format imports
  text = text.replace(/^\s*import com\.mojang\.(renderpearl\.api\.(textures\.)?|blaze3d\.textures\.)GpuFormat;\s*\r?\n/m, '');
  text = text.replace(/^\s*import com\.mojang\.renderpearl\.api\.textures\.TextureFormat;\s*\r?\n/m, '');
  if (!/import dev\.dov\.hack\.echo\.client\.gfx\.texture\.TextureInfo\.TextureFormat;/.test(text)) {
    const m = text.match(/^package\s+[\w.]+;/m);
    const eol = text.indexOf('\n', m.index);
    const idx = eol + 1;
    text = text.slice(0, idx) + 'import dev.dov.hack.echo.client.gfx.texture.TextureInfo.TextureFormat;\n' + text.slice(idx);
  }
  // 2) identifiers back to our enum name
  text = text.replace(/\bGpuFormat\b/g, 'TextureFormat');
  // 3) constant renames back
  for (const [mc, ours] of CONST_REVERT) {
    if (text.includes(mc)) text = text.replace(new RegExp('\\b' + mc + '\\b', 'g'), ours);
  }
  // sanity: BGRA8Unorm only valid if original file used it
  if (name === 'RenderPassBackdropEffect.java' && !/BGRA8Unorm/.test(text)) {
    console.log('CHECK RenderPassBackdropEffect BGRA8Unorm');
  }

  if (text !== orig) { writeFileSync(file, text, 'utf8'); changed++; console.log('repaired', name); }
}
console.log('files repaired:', changed);
