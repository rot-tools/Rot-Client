package fi.rotclient.rebuild.illegal;

import fi.rotclient.rebuild.RotChrome;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class AutoFishingScreen extends Screen {
    private static final List<String> TABS = List.of("Auto pull", "Auto recast", "Auto ability", "Auto FB");
    private static final int PANEL_HEIGHT = 205;
    private final Screen parent;
    private final IllegalSettings config;
    private final AutoFishingSettings options;
    private final List<String> labels = new ArrayList<>();
    private int tab, x, y, panelWidth;

    AutoFishingScreen(Screen parent, IllegalSettings config) {
        super(Component.literal("Auto Fishing"));
        this.parent = parent;
        this.config = config;
        options = config.autoFishing;
    }

    @Override protected void init() {
        panelWidth = Math.min(414, width - 12);
        x = (width - panelWidth) / 2;
        y = (height - PANEL_HEIGHT) / 2;
        layout();
    }

    private void layout() {
        clearWidgets();
        labels.clear();
        int tabWidth = (panelWidth - 24) / TABS.size();
        for (int i = 0; i < TABS.size(); i++) {
            int next = i;
            addRenderableWidget(RotChrome.button(font, Component.literal(TABS.get(i)), x + 12 + i * tabWidth, y + 27,
                    tabWidth - 3, 20, i == tab, button -> {
                        tab = next;
                        layout();
                    }));
        }
        switch (tab) {
            case 0 -> {
                toggle("Enable auto pull", () -> options.pull, value -> options.pull = value);
                slider("Delay", 0, 5, options.pullDelay, " ticks", value -> options.pullDelay = value);
                slider("Delay variance", 0, 3, options.pullVariance, " ticks", value -> options.pullVariance = value);
            }
            case 1 -> {
                toggle("Enable auto recast", () -> options.recast, value -> options.recast = value);
                toggle("Recast check", () -> options.recastCheck, value -> options.recastCheck = value);
                slider("Recast delay", 0, 10, options.recastDelay, " ticks", value -> options.recastDelay = value);
                slider("Delay variance", 0, 5, options.recastVariance, " ticks", value -> options.recastVariance = value);
            }
            case 2 -> {
                toggle("Enable auto ability", () -> options.useAbility, value -> options.useAbility = value);
                int row = row("Selected ability");
                addRenderableWidget(RotChrome.button(font, ability(), controlX(), row, controlWidth(), 20, false,
                        button -> {
                            var abilities = AutoFishingSettings.Ability.values();
                            options.ability = abilities[(options.ability.ordinal() + 1) % abilities.length];
                            button.setMessage(ability());
                        }));
                slider("Number of clicks", 1, 5, options.abilityClicks, "", value -> options.abilityClicks = value);
                slider("Look back variation", 0, 10, options.lookVariation, " degrees", value -> options.lookVariation = value);
                slider("Recast delay", 0, 20, options.abilityRecastDelay, " ticks", value -> options.abilityRecastDelay = value);
            }
            default -> {
                toggle("Enable auto FB", () -> options.frozenBlaze, value -> options.frozenBlaze = value);
                slider("Move every", 5, 40, options.moveEverySeconds, " s", value -> options.moveEverySeconds = value);
            }
        }
        addRenderableWidget(RotChrome.button(font, Component.literal("Done"), x + panelWidth - 76, y + 175,
                64, 20, true, button -> onClose()));
    }

    private Component ability() {
        return Component.literal(switch (options.ability) {
            case HYPERION -> "Hyperion";
            case FIRE_VEIL -> "Fire Veil";
            case SOUL_WHIP -> "Soul Whip";
            case FLAMING_FLAY -> "Flaming Flay";
        });
    }

    private void toggle(String title, BooleanSupplier read, Consumer<Boolean> write) {
        addRenderableWidget(RotChrome.button(font, toggleLabel(read.getAsBoolean()), controlX(), row(title),
                controlWidth(), 20, false, button -> {
                    write.accept(!read.getAsBoolean());
                    button.setMessage(toggleLabel(read.getAsBoolean()));
                }));
    }

    private static Component toggleLabel(boolean enabled) { return Component.literal(enabled ? "On" : "Off"); }

    private void slider(String title, int min, int max, int value, String suffix, IntConsumer write) {
        addRenderableWidget(new Range(controlX(), row(title), controlWidth(), min, max, value, suffix, write));
    }

    private int row(String title) {
        labels.add(title);
        return y + 53 + (labels.size() - 1) * 23;
    }

    private int controlX() { return x + panelWidth / 2; }
    private int controlWidth() { return panelWidth / 2 - 12; }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int mx, int my, float delta) {
        RotChrome.panel(graphics, x, y, panelWidth, PANEL_HEIGHT);
        graphics.fill(x + 12, y + 1, x + 77, y + 3, RotChrome.accent());
        RotChrome.text(graphics, font, "Auto Fishing", x + 12, y + 10, panelWidth - 24, RotChrome.TEXT);
        for (int i = 0; i < labels.size(); i++) {
            RotChrome.text(graphics, font, labels.get(i), x + 12, y + 59 + i * 23,
                    panelWidth / 2 - 17, RotChrome.TEXT);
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
            super(x, y, width, 20, Component.empty(), (current - min) / (double) (max - min));
            this.min = min;
            span = max - min;
            this.suffix = suffix;
            this.write = write;
            updateMessage();
        }

        private int selection() { return min + (int) Math.round(value * span); }
        @Override protected void updateMessage() { setMessage(Component.literal(selection() + suffix)); }
        @Override protected void applyValue() { write.accept(selection()); }
        @Override public void extractWidgetRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
            RotChrome.slider(g, font, getMessage().getString(), getX(), getY(), getWidth(), getHeight(), value, isHoveredOrFocused());
            handleCursor(g);
        }
    }
}
