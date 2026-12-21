# EchoClient 1.21.11 -> 26.3 port status

Repo: https://github.com/akashwastakenfr/EchoClient-26.3
Local: C:\Users\akash\EchoClient-26.3
Original source: C:\Users\akash\Downloads\EchoClientSrc\EchoClientSrc (untouched)

## STATUS: PORT COMPLETE — compiles, builds, boots with mod loaded

- `gradlew compileJava` — 0 errors
- `gradlew build -x verifyPatchedLibrary` — jar at `build/libs/EchoClientSrcByLorex.jar`
- `gradlew runClient` — game boots with EchoClient loaded, all mixins apply cleanly
  (validated iteratively: every stale mixin target found by real boot crashes was
  re-anchored against `javap` dumps of `client-26.3.jar`)

## Runtime validation log (runClient boots)
1. Boot 1 — `PlayerRotationMixin` failed (`tickMovement`/`knockbackTarget` gone) ->
   `aiStep` / `causeExtraKnockback` / `doSweepAttack`
2. Boot 2 — `WindowMixin` failed (GLFW removed in 26.3; SDL backend) ->
   borderless hook now via `useBorderlessFullscreenWindow` ModifyReturnValue
3. Boot 3 — `ChunkRenderingDataPreparerMixin` failed (`updateSectionOcclusionGraph` gone) ->
   ModifyExpressionValue on `CameraRenderState.smartCull` reads inside
   `SectionOcclusionGraph.runPartialUpdate` + `lambda$scheduleFullUpdate$0`
4. Boot 4 — mod loaded fully; only failure was mod-internal: 26.3 enforces lowercase
   resource paths -> renamed `Public.svg`/`Private.svg` + reference
5. Boot 5 — final validation

## Key 26.3 migrations (beyond compile fixes)
- Input: `Minecraft.handleKeybinds` (keybind `consumeClick` ordinals remapped to the
  26.3 layout: hotbar=3, swap=6, drop=7, attack=8, use=9, pick=10);
  `sendPacket`->`send`; `render`->`renderFrame`; `setScreen`->`setScreenAndShow`;
  `joinWorld`->`setLevel`; `hasOutline`->`shouldEntityAppearGlowing`
- Movement: `sendMovementPackets`->`sendPosition`, `applyMovementSpeedFactors`->`modifyInput`,
  swing hook moved `LocalPlayer`->`LivingEntity.swing(InteractionHand,SwingAnimation,boolean)`
  (LocalPlayer no longer declares swing); swing duration via `getModifiedSwingDuration`
- HUD: `InGameHudMixin` retargeted `Gui`->`net.minecraft.client.gui.Hud`
- GUI state: `GuiRenderState.clear`->`reset`, `rootLayers`->`strata`, `blurLayer`->`firstStratumAfterBlur`
- Frame pipeline: `GameRenderer.renderLevel()V` (no args), bob hooks
  `bobHurt/bobView(CameraRenderState,PoseStack)`, outline blit anchor
  `LevelRenderer.blitEntityOutline`, `ShaderManager.getPostChain`
- Render queues: `SubmitNodeStorage.submitModel/submitItem` new descriptors;
  model-part hook retargeted to `OrderedSubmitNodeCollector.submitModelPart` default method
- Entity states: `WorldRendererEntityStateMixin` -> `LevelExtractor.extractVisibleEntities`,
  state creation via `EntityRenderDispatcher.extractEntity`
- Framebuffer: `entityOutlineTarget` field, `currentFrameRendersEntityOutline` field
- Fog: Ambience hook via `@ModifyReturnValue setupFog` mutating `FogData`
- Removed (dead in 26.3): tinyfd legacy-dialog mixins, GLFW window-region redirect,
  `FriendlyByteBuf.writeBlockHitResult` mixin (protocol no longer carries hit data)

## Known limitations
- Legacy native dialog bridge disabled (26.3 replaced tinyfd with `MessageBox`)
- SVG assets must be lowercase (26.3 strict `Identifier` path validation)
- Full `gradlew build` without `-x verifyPatchedLibrary` may need python3 on PATH

## Tooling (tools/map/)
- `members-26.3-p.json` — full member DB of client-26.3.jar **including private members**
  (gen-members-p.mjs: `javap -p`; the original members-26.3.json missed all private members)
- `audit-mixins.mjs` / `resolve-mixins.mjs` — static mixin target audit + rename suggestions
- `apply-renames*.mjs` — scripted rename waves used during migration
- `smartcull-scan.mjs`, `dump-targets*.mjs` — javap dump helpers
