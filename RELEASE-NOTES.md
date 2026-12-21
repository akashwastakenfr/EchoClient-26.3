# EchoClient 26.3 — Port Release

EchoClient ported from Minecraft 1.21.11 (Yarn) to **Minecraft 26.3** (unobfuscated, Fabric).

## What changed in the port
- Toolchain: Fabric Loom 1.20.2, Gradle 9.9, Fabric Loader 0.20.1, Fabric API 0.170.0+26.3, Java 25.
- No mappings pipeline (26.3 ships unobfuscated); all Yarn names translated to official mojmap names.
- Mixins migrated to the 26.3 internals: extraction-based GUI (`Gui`/`Hud`/`GuiGraphicsExtractor`), render-state pipeline (`GameRenderer.renderLevel`, `LevelRenderer.render`, `extractRenderState`), input restructure (`Minecraft.handleKeybinds`, `Gui.handleKeybinds`, `MouseHandler.onButton/onMove/onScroll/handleAccumulatedMovement`), SDL window backend (no GLFW), and the new `SubmitNodeStorage`/`OrderedSubmitNodeCollector` render queues.
- Dead 1.21.11 hooks removed: tinyfd legacy dialogs, GLFW window region hack, `FriendlyByteBuf.writeBlockHitResult` (protocol no longer carries hit data).

## Known limitations
- Legacy native dialog bridge (crash/error dialogs) disabled — 26.3 replaced tinyfd with `MessageBox`.
- Hand-chams outline color override no longer applies to model-part submissions that bypass `SubmitNodeStorage.submitModel`.

## Build
```
gradlew build -x verifyPatchedLibrary
```
Jar: `build/libs/EchoClientSrcByLorex.jar`
