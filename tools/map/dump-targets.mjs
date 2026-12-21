import { readFileSync, writeFileSync } from 'node:fs';

const M = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/members-26.3.json', 'utf8'));

const CLASSES = [
  'net.minecraft.client.Minecraft',
  'net.minecraft.client.player.LocalPlayer',
  'net.minecraft.client.multiplayer.MultiPlayerGameMode',
  'net.minecraft.client.multiplayer.ClientLevel',
  'net.minecraft.client.renderer.GameRenderer',
  'net.minecraft.util.profiling.ProfilerFiller',
  'net.minecraft.client.renderer.LevelRenderer',
  'net.minecraft.client.gui.render.GuiRenderer',
  'net.minecraft.client.renderer.state.gui.GuiRenderState',
  'net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer',
  'net.minecraft.client.gui.Gui',
  'net.minecraft.client.renderer.ScreenEffectRenderer',
  'net.minecraft.client.MouseHandler',
  'net.minecraft.client.KeyMapping',
  'net.minecraft.client.player.KeyboardInput',
  'net.minecraft.client.renderer.Lightmap',
  'net.minecraft.world.entity.LivingEntity',
  'net.minecraft.world.entity.player.Player',
  'net.minecraft.world.entity.projectile.ProjectileUtil',
  'net.minecraft.client.DeltaTracker$Timer',
  'net.minecraft.client.renderer.SkyRenderer',
  'net.minecraft.client.gui.Font',
  'com.mojang.blaze3d.platform.Window',
  'net.minecraft.network.FriendlyByteBuf',
  'net.minecraft.client.renderer.entity.player.AvatarRenderer',
  'net.minecraft.client.multiplayer.PlayerInfo',
  'net.minecraft.client.renderer.SubmitNodeStorage',
  'net.minecraft.world.entity.projectile.FireworkRocketEntity',
  'net.minecraft.client.renderer.GameRenderer$VulkanPoolAllocator',
  'net.minecraft.client.gui.GuiGraphicsExtractor',
  'net.minecraft.client.player.ClientInput',
  'net.minecraft.world.entity.Entity',
  'net.minecraft.client.Options',
  'net.minecraft.client.KeyboardHandler',
  'net.minecraft.client.Camera',
  'net.minecraft.client.renderer.fog.FogRenderer',
  'net.minecraft.client.renderer.SectionOcclusionGraph',
  'net.minecraft.network.Connection',
  'net.minecraft.client.renderer.entity.EntityRenderer',
  'net.minecraft.client.renderer.entity.LivingEntityRenderer',
  'net.minecraft.client.renderer.entity.EndCrystalRenderer',
  'net.minecraft.client.renderer.chunk.VisGraph',
  'net.minecraft.client.renderer.SectionRenderDispatcher',
  'net.minecraft.world.level.block.state.BlockBehaviour$BlockStateBase',
  'net.minecraft.client.renderer.entity.state.LivingEntityRenderState',
  'net.minecraft.client.renderer.state.GameRenderState',
  'net.minecraft.client.multiplayer.ClientPacketListener',
  'net.minecraft.client.renderer.ShaderManager',
  'net.minecraft.client.sounds.SoundEngine',
  'net.minecraft.client.GameNarrator',
  'net.minecraft.client.main.GameConfig',
  'com.mojang.blaze3d.buffers.GpuBuffer'
];

const out = [];
for (const c of CLASSES) {
  const e = M[c];
  out.push('===== ' + c);
  if (!e) { out.push('  (NOT FOUND)'); continue; }
  for (const f of e.fields) out.push('  F ' + f[0] + ' :: ' + f[1]);
  for (const m of e.methods) out.push('  M ' + m[0] + '(' + m[1] + ') -> ' + m[2]);
}
writeFileSync('C:/Users/akash/EchoClient-26.3/targets-dump.txt', out.join('\n'));
console.log('done, lines:', out.length);
