import { readFileSync, writeFileSync } from 'node:fs';
const ROOT = 'C:/Users/akash/EchoClient-26.3/src/main/java/dev/dov/hack/echo/client/mixin/';

const EDITS = [
  ['ClientPlayerInteractionManagerMixin.java', [
    ['{"clickSlot", "clickSlot"}', '"handleContainerInput"'],
    [/method = "interactItem"/g, 'method = "useItem"'],
    ['MultiPlayerGameMode;sendSequencedPacket(', 'MultiPlayerGameMode;startPrediction('],
    [/method = "interactBlockInternal"/g, 'method = "performUseItemOn"'],
    [/method = "attackEntity"/g, 'method = "attack"'],
    ['method = "updateBlockBreakingProgress"', 'method = "continueDestroyBlock"'],
  ]],
  ['EntityTargetingMixin.java', [
    ['method = "changeLookDirection"', 'method = "turn"'],
  ]],
  ['ItemMixin.java', [
    ['method = "raycast"', 'method = "getPlayerPOVHitResult"'],
    ['Lnet/minecraft/world/entity/player/Player;getYaw()F', 'Lnet/minecraft/world/entity/player/Player;getYRot()F'],
    ['Lnet/minecraft/world/entity/player/Player;getPitch()F', 'Lnet/minecraft/world/entity/player/Player;getXRot()F'],
  ]],
  ['ItemStackUsageMixin.java', [
    ['method = "usageTick"', 'method = "onUseTick"'],
  ]],
  ['KeyBindingMixin.java', [
    ['method = "isPressed"', 'method = "isDown"'],
    [/@Shadow .*?private int pressed;/g, '@Shadow private int isDown;'],
    [/\bpressed\b/g, 'isDown'],
  ]],
  ['KeyboardMixin.java', [
    ['method = "onKey"', 'method = "keyPress"'],
  ]],
  ['NarratorLegacyDialogMixin.java', [
    ['method = "checkNarratorLibrary(Z)V"', 'method = "checkStatus(Z)V"'],
  ]],
  ['PlayerListEntryMixin.java', [
    ['method = "getSkinTextures"', 'method = "getSkin"'],
  ]],
  ['LivingEntityRenderRotationMixin.java', [
    ['Lnet/minecraft/world/entity/LivingEntity;getLerpedPitch(F)F', 'Lnet/minecraft/world/entity/LivingEntity;getXRot(F)F'],
  ]],
  ['SkyRenderingStarsMixin.java', [
    ['method = "renderTopSky"', 'method = "renderSkyDisc"'],
    ['method = "renderGlowingSky"', 'method = "renderSunriseAndSunset"'],
    ['method = "renderCelestialBodies"', 'method = "renderSunMoonAndStars"'],
    ['method = "drawEndLightFlash"', 'method = "renderEndFlash"'],
  ]],
  ['GameRendererMixin.java', [
    ['method = "renderWorld', 'method = "renderLevel'],
    ['method = "onResized"', 'method = "resize"'],
    ['tiltViewWhenHurt', 'bobHurt'],
    [/Lnet\/minecraft\/util\/profiling\/ProfilerFiller;swap\(Ljava\/lang\/String;\)V/g, 'Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V'],
    ['Lnet/minecraft/client/renderer/LevelRenderer;drawEntityOutlinesFramebuffer()V', 'Lnet/minecraft/client/renderer/LevelRenderer;blitEntityOutline()V'],
  ]],
  ['TextRendererMixin.java', [
    [/method = \{"prepare\(Ljava\/lang\/String;FFIZI\)", "prepare\(Lnet\/minecraft\/util\/FormattedCharSequence;FFIZZI\)"\}/, '{"prepareText(Ljava/lang/String;FFIZI)V", "prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)V"}'],
    [/method = \{"getWidth\(Ljava\/lang\/String;\)I", "getWidth\(Lnet\/minecraft\/network\/chat\/FormattedText;\)I", "getWidth\(Lnet\/minecraft\/util\/FormattedCharSequence;\)I"\}\}/, '{"width(Ljava/lang/String;)I", "width(Lnet/minecraft/network/chat/FormattedText;)I", "width(Lnet/minecraft/util/FormattedCharSequence;)I"}}'],
  ]],
  ['InputMixin.java', [
    ['method = "hasForwardMovement"', 'method = "hasForwardImpulse"'],
    ['movementVector', 'moveVector'],
  ]],
  ['InputUtilMixin.java', [
    ['method = "isKeyPressed"', 'method = "isKeyDown"'],
  ]],
  ['EndCrystalEntityRendererMixin.java', [
    ['method = "render(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;', 'method = "submit(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;'],
  ]],
  ['EntityRendererMixin.java', [
    ['method = "updateRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V"', 'method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V"'],
  ]],
  ['LivingEntityRenderRotationMixin.java', [
    ['method = "updateRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V"', 'method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V"'],
  ]],
  ['FogRendererMixin.java', [
    ['method = "applyFog(Lnet/minecraft/client/Camera;ILnet/minecraft/client/DeltaTracker;FLnet/minecraft/client/multiplayer/ClientLevel;)Lorg/joml/Vector4f;"', 'method = "setupFog(Lnet/minecraft/client/Camera;ILnet/minecraft/client/DeltaTracker;FLnet/minecraft/client/multiplayer/ClientLevel;)Lnet/minecraft/client/renderer/fog/FogData;"'],
    ['Lnet/minecraft/client/renderer/fog/FogRenderer;applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V', 'Lnet/minecraft/client/renderer/fog/FogRenderer;updateBuffer(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V'],
  ]],
  ['ProjectileUtilMixin.java', [
    ['method = "raycast', 'method = "getHitResultOnViewVector'],
  ]],
];

for (const [file, pairs] of EDITS) {
  const path = ROOT + file;
  let text = readFileSync(path, 'utf8');
  for (const [oldS, newS] of pairs) {
    const before = text;
    text = typeof oldS === 'string' ? text.split(oldS).join(newS) : text.replace(oldS, newS);
    if (text === before) console.log('MISS', file, typeof oldS === 'string' ? oldS : oldS.source);
  }
  writeFileSync(path, text);
  console.log('OK', file);
}
