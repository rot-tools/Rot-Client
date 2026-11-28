package fi.rotclient.rebuild.illegal;

import fi.rotclient.rebuild.RotChrome;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class ConversationSettingsScreen extends Screen {
    private final Screen parent;
    private final IllegalSettings settings;
    private int x, y, panelWidth;

    ConversationSettingsScreen(Screen parent, IllegalSettings settings) {
        super(Component.literal("Conversation settings"));
        this.parent = parent;
        this.settings = settings;
    }

    @Override protected void init() {
        panelWidth = Math.min(350, width - 16);
        x = (width - panelWidth) / 2;
        y = (height - 92) / 2;
        addRenderableWidget(new DelaySlider());
        addRenderableWidget(RotChrome.button(font, Component.literal("Done"), x + panelWidth - 76, y + 59,
                64, 20, true, button -> onClose()));
    }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int mx, int my, float delta) {
        RotChrome.panel(graphics, x, y, panelWidth, 92);
        RotChrome.text(graphics, font, "Conversation settings", x + 12, y + 10, panelWidth - 24, RotChrome.TEXT);
        RotChrome.text(graphics, font, "Click delay", x + 12, y + 37, panelWidth / 2 - 16, RotChrome.TEXT);
        super.extractRenderState(graphics, mx, my, delta);
    }

    @Override public void removed() { settings.save(); }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }

    private final class DelaySlider extends AbstractSliderButton {
        DelaySlider() {
            super(x + panelWidth / 2, y + 30, panelWidth / 2 - 12, 20,
                    Component.empty(), settings.conversationDelay / 40d);
            updateMessage();
        }

        private int selection() { return (int) Math.round(value * 40); }
        @Override protected void applyValue() { settings.conversationDelay = selection(); }
        @Override protected void updateMessage() { setMessage(Component.literal(selection() + " ticks")); }
        @Override public void extractWidgetRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
            RotChrome.slider(g, font, getMessage().getString(), getX(), getY(), getWidth(), getHeight(),
                    value, isHoveredOrFocused());
            handleCursor(g);
        }
    }
}
