import { readFileSync, writeFileSync } from 'node:fs';

const M = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/members-26.3-p.json', 'utf8'));

const CLASSES = [
  'net.minecraft.client.player.LocalPlayer',
  'net.minecraft.world.entity.LivingEntity',
  'net.minecraft.world.entity.player.Player',
  'net.minecraft.world.entity.Entity',
  'net.minecraft.client.multiplayer.ClientLevel',
  'net.minecraft.client.renderer.LevelRenderer',
  'net.minecraft.client.renderer.GameRenderer',
  'net.minecraft.client.renderer.state.gui.GuiRenderState',
  'net.minecraft.client.gui.Hud',
  'net.minecraft.client.gui.Gui',
  'net.minecraft.client.renderer.SectionOcclusionGraph',
  'net.minecraft.client.renderer.SectionRenderDispatcher',
  'net.minecraft.network.Connection',
  'net.minecraft.network.FriendlyByteBuf',
  'net.minecraft.client.renderer.SubmitNodeStorage',
  'net.minecraft.client.gui.render.pip.PictureInPictureRenderer',
  'net.minecraft.client.gui.GuiGraphicsExtractor',
  'com.mojang.blaze3d.platform.Window',
  'net.minecraft.util.profiling.ProfilerFiller',
  'net.minecraft.world.entity.projectile.ProjectileUtil',
  'net.minecraft.client.MouseHandler',
  'net.minecraft.client.KeyMapping',
  'net.minecraft.client.player.ClientInput',
  'net.minecraft.client.player.Input',
  'net.minecraft.client.multiplayer.ClientPacketListener',
  'net.minecraft.client.renderer.SkyRenderer',
  'net.minecraft.client.gui.Font',
  'net.minecraft.client.Options',
  'net.minecraft.client.Camera',
  'net.minecraft.client.renderer.fog.FogRenderer',
  'net.minecraft.client.renderer.entity.player.AvatarRenderer',
  'net.minecraft.client.multiplayer.PlayerInfo',
  'net.minecraft.client.Minecraft',
  'net.minecraft.client.multiplayer.MultiPlayerGameMode',
  'net.minecraft.client.renderer.chunk.VisGraph',
  'net.minecraft.client.sounds.SoundEngine',
  'net.minecraft.client.GameNarrator',
  'net.minecraft.client.KeyboardHandler',
  'net.minecraft.client.DeltaTracker$Timer',
  'net.minecraft.client.renderer.Lightmap',
  'net.minecraft.client.renderer.ScreenEffectRenderer',
  'net.minecraft.world.item.Item',
  'net.minecraft.world.item.ItemStack',
  'net.minecraft.client.gui.screens.inventory.AbstractContainerScreen',
  'net.minecraft.client.renderer.ShaderManager',
  'net.minecraft.client.renderer.entity.EndCrystalRenderer',
  'net.minecraft.client.renderer.entity.LivingEntityRenderer',
  'net.minecraft.client.renderer.entity.EntityRenderer',
  'net.minecraft.world.level.block.state.BlockBehaviour$BlockStateBase',
  'net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer'
];

const out = [];
for (const c of CLASSES) {
  const e = M[c];
  out.push('===== ' + c);
  if (!e) { out.push('  (NOT FOUND)'); continue; }
  for (const f of e.fields) out.push('  F ' + f[0] + ' :: ' + f[1]);
  for (const m of e.methods) out.push('  M ' + m[0] + '(' + m[1] + ') -> ' + m[2]);
}
writeFileSync('C:/Users/akash/EchoClient-26.3/targets-dump2.txt', out.join('\n'));
console.log('done', out.length);
