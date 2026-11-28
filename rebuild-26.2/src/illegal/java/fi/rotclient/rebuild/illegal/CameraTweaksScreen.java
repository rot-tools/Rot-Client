package fi.rotclient.rebuild.illegal;

import fi.rotclient.rebuild.RotChrome;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class CameraTweaksScreen extends Screen {
    private static final int PANEL_HEIGHT = 167;
    private static final float MIN = CameraTweaksSettings.MIN_DISTANCE;
    private static final float SPAN = CameraTweaksSettings.MAX_DISTANCE - MIN;
    private final Screen parent;
    private final IllegalSettings config;
    private final CameraTweaksSettings options;
    private int x, y, panelWidth;

    CameraTweaksScreen(Screen parent, IllegalSettings config) {
        super(Component.literal("Camera Tweaks"));
        this.parent = parent;
        this.config = config;
        options = config.cameraTweaks;
    }

    @Override protected void init() {
        panelWidth = Math.min(350, width - 16);
        x = (width - panelWidth) / 2;
        y = (height - PANEL_HEIGHT) / 2;
        toggle(29, () -> options.noFront, value -> options.noFront = value);
        toggle(54, () -> options.clip, value -> options.clip = value);
        var distance = addRenderableWidget(new DistanceSlider());
        distance.active = options.customDistance;
        toggle(79, () -> options.customDistance, value -> {
            options.customDistance = value;
            distance.active = value;
        });
        addRenderableWidget(RotChrome.button(font, Component.literal("Done"), x + panelWidth - 76, y + 137,
                64, 20, true, button -> onClose()));
    }

    private void toggle(int row, BooleanSupplier read, Consumer<Boolean> write) {
        addRenderableWidget(RotChrome.button(font, state(read.getAsBoolean()), x + panelWidth / 2, y + row,
                panelWidth / 2 - 12, 20, false, button -> {
                    write.accept(!read.getAsBoolean());
                    button.setMessage(state(read.getAsBoolean()));
                }));
    }

    private static Component state(boolean enabled) { return Component.literal(enabled ? "On" : "Off"); }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int mx, int my, float delta) {
        RotChrome.panel(graphics, x, y, panelWidth, PANEL_HEIGHT);
        RotChrome.text(graphics, font, "Camera Tweaks", x + 12, y + 10, panelWidth - 24, RotChrome.TEXT);
        label(graphics, "No front camera", 35);
        label(graphics, "Camera clip", 60);
        label(graphics, "Custom distance", 85);
        label(graphics, "Distance", 110);
        super.extractRenderState(graphics, mx, my, delta);
    }

    private void label(GuiGraphicsExtractor graphics, String label, int offset) {
        RotChrome.text(graphics, font, label, x + 12, y + offset, panelWidth / 2 - 17, RotChrome.TEXT);
    }

    @Override public void removed() { config.save(); }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }

    private final class DistanceSlider extends AbstractSliderButton {
        DistanceSlider() {
            super(x + panelWidth / 2, y + 104, panelWidth / 2 - 12, 20,
                    Component.empty(), (options.distance - MIN) / SPAN);
            updateMessage();
        }

        private float distance() { return Math.round((MIN + value * SPAN) * 100) / 100f; }
        @Override protected void updateMessage() {
            setMessage(Component.literal(String.format(Locale.ROOT, "%.2f blocks", distance())));
        }
        @Override protected void applyValue() { options.distance = distance(); }
        @Override public void extractWidgetRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
            RotChrome.slider(g, font, getMessage().getString(), getX(), getY(), getWidth(), getHeight(),
                    value, active && isHoveredOrFocused());
            if (active) handleCursor(g);
        }
    }
}
