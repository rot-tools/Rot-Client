package fi.rotclient.rebuild.illegal;

import fi.rotclient.rebuild.RotChrome;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import static fi.rotclient.rebuild.illegal.ViewmodelPolicy.*;

final class ViewmodelScreen extends Screen {
    private static final List<String> TABS = List.of("Animation", "Position", "Rotation", "Swing");
    private static final int PANEL_HEIGHT = 218;
    private final Screen parent;
    private final IllegalSettings config;
    private final ViewmodelSettings options;
    private final List<String> labels = new ArrayList<>();
    private int tab, x, y, panelWidth;

    ViewmodelScreen(Screen parent, IllegalSettings config) {
        super(Component.literal("View Model"));
        this.parent = parent;
        this.config = config;
        options = config.viewmodel;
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
        int tabWidth = (panelWidth - 21) / TABS.size();
        for (int i = 0; i < TABS.size(); i++) {
            int next = i;
            addRenderableWidget(RotChrome.button(font, Component.literal(TABS.get(i)), x + 12 + i * tabWidth, y + 26,
                    tabWidth - 3, 19, i == tab, button -> {
                        tab = next;
                        layout();
                    }));
        }
        switch (tab) {
            case 0 -> {
                toggle("No Haste", () -> options.noHaste, value -> options.noHaste = value);
                toggle("No Equip Animation", () -> options.noEquip, value -> options.noEquip = value);
                toggle("No Bow Swing", () -> options.noBowSwing, value -> options.noBowSwing = value);
                toggle("No Swing Reset", () -> options.noSwingReset, value -> options.noSwingReset = value);
                toggle("Apply To Hand", () -> options.applyToHand, value -> options.applyToHand = value);
                slider("Swing Speed", SPEED_MIN, SPEED_MAX, 1, options.swingSpeed, value -> options.swingSpeed = (int) value);
            }
            case 1 -> {
                slider("Offset X", OFFSET_MIN, OFFSET_MAX, .01, options.offsetX, value -> options.offsetX = value);
                slider("Offset Y", OFFSET_MIN, OFFSET_MAX, .01, options.offsetY, value -> options.offsetY = value);
                slider("Offset Z", OFFSET_MIN, OFFSET_MAX, .01, options.offsetZ, value -> options.offsetZ = value);
                slider("Scale X", SCALE_MIN, SCALE_MAX, .01, options.scaleX, value -> options.scaleX = value);
                slider("Scale Y", SCALE_MIN, SCALE_MAX, .01, options.scaleY, value -> options.scaleY = value);
                slider("Scale Z", SCALE_MIN, SCALE_MAX, .01, options.scaleZ, value -> options.scaleZ = value);
            }
            case 2 -> {
                slider("Rotation X", ROT_MIN, ROT_MAX, .5, options.rotX, value -> options.rotX = value);
                slider("Rotation Y", ROT_MIN, ROT_MAX, .5, options.rotY, value -> options.rotY = value);
                slider("Rotation Z", ROT_MIN, ROT_MAX, .5, options.rotZ, value -> options.rotZ = value);
            }
            default -> {
                slider("Swing X", SWING_MIN, SWING_MAX, .01, options.swingX, value -> options.swingX = value);
                slider("Swing Y", SWING_MIN, SWING_MAX, .01, options.swingY, value -> options.swingY = value);
                slider("Swing Z", SWING_MIN, SWING_MAX, .01, options.swingZ, value -> options.swingZ = value);
            }
        }
        addRenderableWidget(RotChrome.button(font, Component.literal("Done"), x + panelWidth - 76, y + 190,
                64, 20, true, button -> onClose()));
    }

    private void toggle(String title, BooleanSupplier read, Consumer<Boolean> write) {
        addRenderableWidget(RotChrome.button(font, state(read.getAsBoolean()), controlX(), row(title),
                controlWidth(), 18, false, button -> {
                    write.accept(!read.getAsBoolean());
                    button.setMessage(state(read.getAsBoolean()));
                }));
    }

    private static Component state(boolean enabled) { return Component.literal(enabled ? "On" : "Off"); }

    private void slider(String title, double min, double max, double step, double current, DoubleConsumer write) {
        addRenderableWidget(new Range(controlX(), row(title), controlWidth(), min, max, step, current, write));
    }

    private int row(String title) {
        labels.add(title);
        return y + 51 + (labels.size() - 1) * 21;
    }

    private int controlX() { return x + panelWidth / 2; }
    private int controlWidth() { return panelWidth / 2 - 12; }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int mx, int my, float delta) {
        RotChrome.panel(graphics, x, y, panelWidth, PANEL_HEIGHT);
        RotChrome.text(graphics, font, "View Model", x + 12, y + 10, panelWidth - 24, RotChrome.TEXT);
        for (int i = 0; i < labels.size(); i++) {
            RotChrome.text(graphics, font, labels.get(i), x + 12, y + 56 + i * 21,
                    panelWidth / 2 - 17, RotChrome.TEXT);
        }
        super.extractRenderState(graphics, mx, my, delta);
    }

    @Override public void removed() { config.save(); }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }

    private final class Range extends AbstractSliderButton {
        private final double min, step;
        private final int steps;
        private final DoubleConsumer write;

        Range(int x, int y, int width, double min, double max, double step, double current, DoubleConsumer write) {
            super(x, y, width, 18, Component.empty(), (current - min) / (max - min));
            this.min = min;
            this.step = step;
            steps = (int) Math.round((max - min) / step);
            this.write = write;
            updateMessage();
        }

        private double selection() { return min + Math.round(value * steps) * step; }
        @Override protected void updateMessage() {
            setMessage(Component.literal(String.format(Locale.ROOT, step == 1 ? "%.0f" : "%.2f", selection())));
        }
        @Override protected void applyValue() { write.accept(selection()); }
        @Override public void extractWidgetRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
            RotChrome.slider(g, font, getMessage().getString(), getX(), getY(), getWidth(), getHeight(),
                    value, isHoveredOrFocused());
            handleCursor(g);
        }
    }
}
