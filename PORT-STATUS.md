# EchoClient 1.21.11 -> 26.3 port status

Repo: https://github.com/akashwastakenfr/EchoClient-26.3
Local: C:\Users\akash\EchoClient-26.3
Original source: C:\Users\akash\Downloads\EchoClientSrc\EchoClientSrc (untouched)

## DONE (compiles from ~2200 errors down to ~300)

### Toolchain
- Gradle 9.9.0, Loom 1.20.2 (`net.fabricmc.fabric-loom`, standard loom — 26.x is unobfuscated, NO yarn/mappings needed), Java 25 (options.release=25)
- gradle.properties: minecraft_version=26.3, loader_version=0.20.1, fabric_version=0.170.0+26.3
- fabric.mod.json: minecraft >=26.3, fabricloader >=0.20.1, fabric-api >=0.170.0+26.3, java >=25
- Mixin configs: compatibilityLevel JAVA_25 (sponge-mixin 0.17.5)
- library versions bumped to what 26.3 ships (gson 2.14.0, guava 33.6.0, authlib 10.0.77, brigadier 1.3.11, DFU 10.0.21, netty 4.2.16, joml 1.10.9, log4j 2.26.0, commons-lang3 3.20.0)
- gradle/verification-metadata.xml removed (blocked new downloads)

### Mapping infrastructure (tools/map/)
- `yarn-to-mojmap.json` — Yarn(1.21.11+build.6) -> Mojang-official(1.21.11) map, joined on obfuscated names, descriptor-aware (gen-map.mjs)
- `drift.json` — 1.21.11-mojmap -> 26.3 drift (gen-drift.mjs): class moves (blaze3d GPU -> com.mojang.renderpearl.api.*, ResourceLocation -> Identifier, EntityTypes/BlockEntityTypes constants split), sig-verified method renames only
- `manual.json` — ~150 hand-curated renames verified via javap against the 26.3 client jar
- `hierarchy.json` (26.3 jar) + `our-hierarchy.json` (our classes) — BFS member resolution walks superclasses
- `parse-errors.mjs` — parses javac logs, resolves missing members by (owner hierarchy + yarn md sig table + drift + manual), applies file:line:col-surgical renames. Usage: `node tools/map/parse-errors.mjs build-log-N.txt [--apply]`
- `rewrite*.mjs` — structural call rewrites (mc.screen -> mc.gui.screen(), mc.getMainRenderTarget() -> mc.gameRenderer.mainRenderTarget(), isOf( -> getItem() ==, contains(DataComponents. -> .has(, Vec3::getX -> v -> v.x(), etc.)
- `probe*.mjs` — javap-based research helpers against %TEMP%\opencode\maps\client-26.3.jar

## REMAINING (the ~300 errors concentrate in these areas)

1. **GUI paradigm (biggest)** — 26.3 replaced imperative `GuiGraphics` with extraction-based rendering (`Screen.extractRenderState(GuiGraphicsExtractor,...)`, `GuiGraphicsExtractor`, `GuiItemRenderState`/`GuiTextRenderState`). Files: CategoryPanelScreen, DashboardScreen, HudEditorScreen, ClientScreen, ScreenMixin, InGameHudMixin, DrawContextAdapter, GuiRendererMixin (line ~151 `new GuiGraphics(client, state, mouseX, mouseY)`).
   NOTE: the mod's screens draw through their OWN GL engine (UiRenderer) and ignore the GuiGraphics param — so the cleanest port is: change overrides from render(GuiGraphics,...) to extractRenderState(GuiGraphicsExtractor,...), call super, keep own draw calls; item/text draws in DrawContextAdapter need GuiItemRenderState/GuiTextRenderState or the extractor API.

2. **GuiRenderer restructure** — 26.3 GuiRenderer.render() takes NO args (was render(GpuBufferSlice)) and has no prepare(). All `@Inject(method = "render(Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;)V"...)` targets in GuiRendererMixin must be re-aimed at the new flow (render()V, endFrame()V — check bytecode with javap -c for good injection points). The @Shadow `state` field still exists.

3. **Item preview / atlas rendering (MinecraftItemAtlasSurface, EntityPreviewRenderer)** — uses removed APIs: RenderSystem.outputColorTextureOverride/outputDepthTextureOverride (gone), CachedOrthoProjectionMatrixBuffer (gone; replaced by net.minecraft.client.renderer.ProjectionMatrixBuffer + RenderSystem.setProjectionMatrix(GpuBufferSlice, ProjectionType)), RenderBuffers.bufferSource()/outlineBufferSource() (gone — submit-based pipeline now), gameRenderer.getSubmitNodeStorage() (gone), Lighting.Type.ITEMS_3D/ITEMS_FLAT (now CardinalLighting.Type.DEFAULT/NETHER via gameRenderer.lighting().updateLevel(...)), RenderTarget.drawBlit -> blitAndBlendToTexture(view, view) (verify arg order via javap -c on a vanilla caller).

4. **Mixins with runtime-only targets** — method strings reference 1.21.11 signatures; javac won't catch mismatches. Audit all @Inject/@WrapOperation/@At target strings against 26.3 bytecode (javap -c) or at runtime with mixinaudit. Key ones: GameRendererMixin (renderWorld(DeltaTracker)V — 26.3 GameRenderer has update(DeltaTracker)/extract(DeltaTracker,boolean)/render()/renderLevel()), InGameHudMixin (InGameHud render methods -> extraction), KeyboardInputMixin, ClientWorldMixin, FireworkRocketEntityMixin (getRotationVector now returns Vec2).

5. **Stragglers found by `node tools/map/parse-errors.mjs build-log-16.txt`**:
   - getOptionalEntry @ RegistryAccess -> `registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.EFFICIENCY)` (Registry.get(ResourceKey) -> Optional<Holder>; import net.minecraft.core.registries.Registries)
   - Backtrack getXa/getYa/getZa -> packet.getPositionDelta() -> VecDelta; VecDelta$Linear.xa()/ya()/za() (instanceof cast) or redesign via PositionPath
   - ClientboundEntityPositionSyncPacket values() -> position().endPosition()
   - BlockPos.findClosest(...) -> check 26.3 BlockPos statics (findClosestMatch?)
   - entityAttackRange() @ LivingEntity -> getAttackRangeWith(stack) (AttackRange.defaultFor(entity) also exists)
   - isSingleplayer->hasSingleplayerServer, getMainCamera->mainCamera, allChanged->resetLevelRenderData, getTime @ Level->? (check 26.3 Level time API), isClient->isClientSide, clickType->containerInput, getTextures @ PlayerSkinRenderCache.RenderInfo, writeEnumConstant->writeEnum, applyAttributeModifiers->forEachModifier
   - RenderSystem.getModelViewMatrix() -> getModelViewMatrixCopy()
   - move-effects: Entity.MoveEffect gone — check how 26.3 Entity handles move effects; SimulationPlayerBase.getMoveEffect() override may need removal
   - GuiRendererMixin fog buffer: FogRenderer.FogType -> 26.3 fog env classes (net.minecraft.client.renderer.fog.environment.*)

## Workflow to continue
1. `cd C:\Users\akash\EchoClient-26.3`
2. `cmd /c "gradlew.bat compileJava --console=plain > build-log-N.txt 2>&1"`
3. `node tools/map/parse-errors.mjs build-log-N.txt` (dry: shows tally) then `--apply`
4. For anything unresolved: `node tools/map/probe.mjs <name> <MoClass>` or javap the 26.3 jar at %TEMP%\opencode\maps\client-26.3.jar, add entries to tools/map/manual.json, re-apply.
5. After compileJava is clean: `gradlew build` (libs verify task needs python3 OR use -x verifyPatchedLibrary), then mixin runtime pass, then in-game test.
