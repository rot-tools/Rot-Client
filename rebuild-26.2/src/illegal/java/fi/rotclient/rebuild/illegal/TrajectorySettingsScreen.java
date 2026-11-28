package fi.rotclient.rebuild.illegal;

import fi.rotclient.rebuild.RotChrome;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class TrajectorySettingsScreen extends Screen {
    private static final int PANEL_HEIGHT = 233;
    private static final int FIRST_ROW = 51;
    private static final int ROW_STEP = 21;
    private final Screen parent;
    private final IllegalSettings config;
    private final TrajectorySettings options;
    private final List<String> labels = new ArrayList<>();
    private boolean visuals;
    private int x, y, panelWidth;

    TrajectorySettingsScreen(Screen parent, IllegalSettings config) {
        super(Component.literal("Trajectory settings"));
        this.parent = parent;
        this.config = config;
        options = config.trajectories;
    }

    @Override protected void init() {
        panelWidth = Math.min(390, width - 14);
        x = (width - panelWidth) / 2;
        y = (height - PANEL_HEIGHT) / 2;
        layout();
    }

    private void layout() {
        clearWidgets();
        labels.clear();
        int tabWidth = (panelWidth - 27) / 2;
        addTab("Compute configuration", x + 12, tabWidth, false);
        addTab("Visual customisation", x + 15 + tabWidth, tabWidth, true);
        if (visuals) {
            toggle("Show lines", () -> options.lines, value -> options.lines = value);
            toggle("Show boxes", () -> options.boxes, value -> options.boxes = value);
            toggle("Show entities", () -> options.entities, value -> options.entities = value);
            slider("Simulation range", 20, 120, options.range, " ticks", value -> options.range = value);
            slider("Line width", 1, 5, options.width, "", value -> options.width = value);
            int colorY = row("Color (hex)");
            EditBox hex = new EditBox(font, controlsX() + 24, colorY, controlsWidth() - 24, 18,
                    Component.literal("Trajectory color"));
            hex.setMaxLength(7);
            hex.setValue(String.format(Locale.ROOT, "#%06X", options.color));
            hex.setResponder(value -> {
                String digits = value.startsWith("#") ? value.substring(1) : value;
                if (digits.matches("[0-9a-fA-F]{6}")) options.color = Integer.parseInt(digits, 16);
            });
            addRenderableWidget(hex);
            toggle("Depth check", () -> options.depth, value -> options.depth = value);
        } else {
            toggle("Bow trajectory", () -> options.bows, value -> options.bows = value);
            toggle("Pearl trajectory", () -> options.pearls, value -> options.pearls = value);
        }
        addRenderableWidget(RotChrome.button(font, Component.literal("Done"), x + panelWidth - 76, y + 205,
                64, 20, true, button -> onClose()));
    }

    private void addTab(String title, int left, int width, boolean showVisuals) {
        addRenderableWidget(RotChrome.button(font, Component.literal(title), left, y + 26, width, 19,
                visuals == showVisuals, button -> {
                    visuals = showVisuals;
                    layout();
                }));
    }

    private int row(String title) {
        labels.add(title);
        return y + FIRST_ROW + (labels.size() - 1) * ROW_STEP;
    }

    private int controlsX() { return x + panelWidth / 2; }
    private int controlsWidth() { return panelWidth / 2 - 12; }

    private void toggle(String title, BooleanSupplier read, Consumer<Boolean> write) {
        addRenderableWidget(RotChrome.button(font, state(read.getAsBoolean()),
                controlsX(), row(title), controlsWidth(), 18, false, button -> {
                    write.accept(!read.getAsBoolean());
                    button.setMessage(state(read.getAsBoolean()));
                }));
    }

    private static Component state(boolean enabled) { return Component.literal(enabled ? "On" : "Off"); }

    private void slider(String title, int min, int max, int value, String suffix, IntConsumer write) {
        addRenderableWidget(new Range(controlsX(), row(title), controlsWidth(), min, max, value, suffix, write));
    }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int mx, int my, float delta) {
        RotChrome.panel(graphics, x, y, panelWidth, PANEL_HEIGHT);
        RotChrome.text(graphics, font, "Trajectories", x + 12, y + 10, panelWidth - 24, RotChrome.TEXT);
        for (int i = 0; i < labels.size(); i++) {
            RotChrome.text(graphics, font, labels.get(i), x + 12, y + FIRST_ROW + 5 + i * ROW_STEP,
                    panelWidth / 2 - 17, RotChrome.TEXT);
        }
        if (visuals) {
            int top = y + FIRST_ROW + 5 * ROW_STEP;
            graphics.fill(controlsX(), top, controlsX() + 20, top + 18, 0xFF000000 | options.color);
        }
        super.extractRenderState(graphics, mx, my, delta);
    }

    @Override public void removed() { config.save(); }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }

    private final class Range extends AbstractSliderButton {
        private final int min, span;
        private final String suffix;
        private final IntConsumer write;

        Range(int x, int y, int width, int min, int max, int current, String suffix, IntConsumer write) {
            super(x, y, width, 18, Component.empty(), (current - min) / (double) (max - min));
            this.min = min;
            this.span = max - min;
            this.suffix = suffix;
            this.write = write;
            updateMessage();
        }
        private int selection() { return min + (int) Math.round(value * span); }
        @Override protected void updateMessage() { setMessage(Component.literal(selection() + suffix)); }
        @Override protected void applyValue() { write.accept(selection()); }
        @Override public void extractWidgetRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
            RotChrome.slider(g, font, getMessage().getString(), getX(), getY(), getWidth(), getHeight(),
                    value, isHoveredOrFocused());
            handleCursor(g);
        }
    }
}
