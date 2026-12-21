package dev.dov.hack.echo.client.gui;

import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.event.EventBus;
import dev.dov.hack.echo.client.gui.dashboard.DashboardController;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public final class DashboardScreen extends ClientScreen {
    
    private static boolean sharedControlState;

    static {
        setSharedControlState(true);
    }

    private static final String SCREEN_TITLE = "Echo";
    private static final String AUTOSAVE_PROFILE = "_autosave";

    
    public static void setSharedControlState(boolean state) {
        sharedControlState = state;
    }

    
    public static boolean getSharedControlState() {
        return sharedControlState;
    }

    
    public static boolean isSharedControlStateClear() {
        boolean state = getSharedControlState();
        if (!state) return true;
        return false;
    }

    
    public DashboardScreen() {
        super(Component.literal(SCREEN_TITLE));
    }

    
    @Override
    protected void init() {
        super.init();
        EventBus.register(this);
        DashboardController.INSTANCE.onScreenOpened();
    }

    
    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float tickDelta) {
        DashboardController.INSTANCE.mouseMoved(toUiX(mouseX), toUiY(mouseY));
    }

    
    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        return DashboardController.INSTANCE.mouseClicked(
                toUiX((float) click.x()), toUiY((float) click.y()), click.button())
                || super.mouseClicked(click, doubled);
    }

    
    @Override
    public boolean mouseDragged(MouseButtonEvent click, double deltaX, double deltaY) {
        return DashboardController.INSTANCE.mouseDragged(
                toUiX((float) click.x()), toUiY((float) click.y()), click.button())
                || super.mouseDragged(click, deltaX, deltaY);
    }

    
    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        return DashboardController.INSTANCE.mouseReleased(
                toUiX((float) click.x()), toUiY((float) click.y()), click.button())
                || super.mouseReleased(click);
    }

    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        return DashboardController.INSTANCE.mouseScrolled(
                toUiX((float) mouseX), toUiY((float) mouseY), vertical)
                || super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
    }

    
    @Override
    public boolean keyPressed(KeyEvent input) {
        return DashboardController.INSTANCE.keyPressed(input.key(), input.shortcutKey(), 0 /* modifiers unavailable on 26.3 CharacterEvent */)
                || super.keyPressed(input);
    }

    
    @Override
    public boolean charTyped(CharacterEvent input) {
        return DashboardController.INSTANCE.charTyped(input.codepoint()) || super.charTyped(input);
    }

    
    @Override
    public void removed() {
        super.removed();
        EventBus.unregister(this);
        if (EchoClient.ModuleConfig != null) {
            EchoClient.ModuleConfig.saveAsync(AUTOSAVE_PROFILE);
        }
    }

    
    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
