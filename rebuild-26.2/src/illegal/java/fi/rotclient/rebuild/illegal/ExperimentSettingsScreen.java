package fi.rotclient.rebuild.illegal;

import fi.rotclient.rebuild.RotChrome;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class ExperimentSettingsScreen extends Screen {
    private static final int PANEL_HEIGHT = 191;
    private final Screen parent;
    private final IllegalSettings settings;
    private int x, y, panelWidth;

    ExperimentSettingsScreen(Screen parent, IllegalSettings settings) {
        super(Component.literal("Experiment settings"));
        this.parent = parent;
        this.settings = settings;
    }

    @Override protected void init() {
        panelWidth = Math.min(390, width - 16);
        x = (width - panelWidth) / 2;
        y = (height - PANEL_HEIGHT) / 2;
        int left = x + panelWidth / 2, controlWidth = panelWidth / 2 - 12;
        addRenderableWidget(new Range(left, y + 30, controlWidth, 100, 1000, settings.experimentDelayMs,
                " ms", value -> settings.experimentDelayMs = value));
        addRenderableWidget(new Range(left, y + 55, controlWidth, 0, 1000, settings.experimentDelayVarietyMs,
                " ms", value -> settings.experimentDelayVarietyMs = value));
        addRenderableWidget(new Range(left, y + 80, controlWidth, 0, 3, settings.experimentSerums,
                "", value -> settings.experimentSerums = value));
        addRenderableWidget(RotChrome.button(font, state(settings.experimentAutoClose), left, y + 105,
                controlWidth, 20, false, button -> {
                    settings.experimentAutoClose = !settings.experimentAutoClose;
                    button.setMessage(state(settings.experimentAutoClose));
                }));
        addRenderableWidget(RotChrome.button(font, state(settings.experimentMaxXp), left, y + 130,
                controlWidth, 20, false, button -> {
                    settings.experimentMaxXp = !settings.experimentMaxXp;
                    button.setMessage(state(settings.experimentMaxXp));
                }));
        addRenderableWidget(RotChrome.button(font, Component.literal("Done"), x + panelWidth - 76, y + 159,
                64, 20, true, button -> onClose()));
    }

    private static Component state(boolean enabled) {
        return Component.literal(enabled ? "On" : "Off");
    }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int mx, int my, float delta) {
        RotChrome.panel(graphics, x, y, panelWidth, PANEL_HEIGHT);
        graphics.fill(x + 12, y + 1, x + 77, y + 3, RotChrome.accent());
        label(graphics, "Experiment settings", 10);
        label(graphics, "Click delay", 36);
        label(graphics, "Max delay variety", 61);
        label(graphics, "Serum count", 86);
        label(graphics, "Auto close", 111);
        label(graphics, "Aim for maximum XP", 136);
        super.extractRenderState(graphics, mx, my, delta);
    }

    private void label(GuiGraphicsExtractor graphics, String label, int offset) {
        RotChrome.text(graphics, font, label, x + 12, y + offset, panelWidth / 2 - 17, RotChrome.TEXT);
    }

    @Override public void removed() { settings.save(); }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }

    private final class Range extends AbstractSliderButton {
        private final int min, span;
        private final String suffix;
        private final IntConsumer setter;

        Range(int x, int y, int width, int min, int max, int current, String suffix, IntConsumer setter) {
            super(x, y, width, 20, Component.empty(), (current - min) / (double) (max - min));
            this.min = min;
            this.span = max - min;
            this.suffix = suffix;
            this.setter = setter;
            updateMessage();
        }

        private int selection() { return min + (int) Math.round(value * span); }
        @Override protected void updateMessage() { setMessage(Component.literal(selection() + suffix)); }
        @Override protected void applyValue() { setter.accept(selection()); }
        @Override public void extractWidgetRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
            RotChrome.slider(g, font, getMessage().getString(), getX(), getY(), getWidth(), getHeight(), value, isHoveredOrFocused());
            handleCursor(g);
        }
    }
}
