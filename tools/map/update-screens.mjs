import { readFileSync, writeFileSync } from 'node:fs';
const base = 'C:/Users/akash/EchoClient-26.3/src/main/java/dev/dov/hack/echo/client/gui/';
for (const name of ['DashboardScreen.java', 'CategoryPanelScreen.java', 'HudEditorScreen.java']) {
  let t = readFileSync(base + name, 'utf8');
  t = t.replace('import net.minecraft.client.gui.GuiGraphics;', 'import net.minecraft.client.gui.GuiGraphicsExtractor;');
  t = t.replace('public void render(GuiGraphics context, int mouseX, int mouseY, float tickDelta)', 'public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float tickDelta)');
  t = t.replace(/GuiGraphics/g, 'GuiGraphicsExtractor');
  writeFileSync(base + name, t);
  console.log('updated', name);
}
