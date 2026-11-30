package fi.rotclient.rebuild.illegal;

import fi.rotclient.rebuild.RotChrome;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class RenderOptimizerScreen extends Screen {
    private static final List<String> TABS = List.of("Interface", "World", "Dungeons", "Effects");
    private final Screen parent;
    private final IllegalSettings config;
    private final RenderOptimizerSettings s;
    private final List<String> labels = new ArrayList<>();
    private int tab, x, y, panelWidth;

    RenderOptimizerScreen(Screen parent, IllegalSettings config) {
        super(Component.literal("Render Optimizer"));
        this.parent = parent;
        this.config = config;
        this.s = config.renderOptimizer;
    }

    @Override protected void init() {
        panelWidth = Math.min(420, width - 16);
        x = (width - panelWidth) / 2;
        y = Math.max(8, (height - 260) / 2);
        layout();
    }

    private void layout() {
        clearWidgets(); labels.clear();
        int tw = (panelWidth - 20) / TABS.size();
        for (int i = 0; i < TABS.size(); i++) {
            final int selected = i;
            addRenderableWidget(RotChrome.button(font, Component.literal(TABS.get(i)), x + 10 + i * tw, y + 30,
                    tw - 2, 19, tab == i, b -> { tab = selected; layout(); }));
        }
        toggle("Render Optimizer", () -> s.enabled, v -> s.enabled = v);
        switch (tab) {
            case 0 -> {
                cycle("Vignette", () -> s.vignetteMode.name(), v -> s.vignetteMode = RenderOptimizerSettings.VignetteMode.valueOf(v), RenderOptimizerSettings.VignetteMode.values());
                toggle("Hide recipe book button", () -> s.recipeBook, v -> s.recipeBook = v);
            }
            case 1 -> { toggle("Hide environmental fog", () -> s.fog, v -> s.fog = v); toggle("Hide lightning", () -> s.lightning, v -> s.lightning = v);
                toggle("Hide XP orbs", () -> s.expOrbs, v -> s.expOrbs = v);
                toggle("Hide falling blocks", () -> s.fallingBlocks, v -> s.fallingBlocks = v);
                toggle("Hide tree debris", () -> s.treeBits, v -> s.treeBits = v);
                toggle("Hide dead entities", () -> s.deadEntities, v -> s.deadEntities = v);
                toggle("Hide entity fire", () -> s.entityFire, v -> s.entityFire = v);
                toggle("Hide first-person fire", () -> s.fireOverlay, v -> s.fireOverlay = v); }
            case 2 -> { toggle("Hide Soulweaver skulls", () -> s.soulweaverSkulls, v -> s.soulweaverSkulls = v);
                toggle("Hide guided sheep", () -> s.guidedSheep, v -> s.guidedSheep = v);
                toggle("Hide bone plating", () -> s.bonePlating, v -> s.bonePlating = v);
                toggle("Hide healer fairy", () -> s.healerFairy, v -> s.healerFairy = v);
                toggle("Hide Tarantula cocoon", () -> s.cocoonAnimation, v -> s.cocoonAnimation = v);
                toggle("Hide mage beam", () -> s.mageBeam, v -> s.mageBeam = v); }
            default -> { toggle("Hide explosion particles", () -> s.explosions, v -> s.explosions = v);
                toggle("Hide block break particles", () -> s.breakParticles, v -> s.breakParticles = v);
                toggle("Hide death poof", () -> s.deadPoof, v -> s.deadPoof = v);
                toggle("Hide ice spray", () -> s.iceSpray, v -> s.iceSpray = v);
                toggle("Hide powder coating", () -> s.powderCoating, v -> s.powderCoating = v);
                toggle("Hide nausea effects", () -> s.nausea, v -> s.nausea = v);
                toggle("Hide stuck arrows", () -> s.stuckArrows, v -> s.stuckArrows = v);
                toggle("Hide empty tooltips", () -> s.emptyTooltips, v -> s.emptyTooltips = v); }
        }
        addRenderableWidget(RotChrome.button(font, Component.literal("Done"), x + panelWidth - 78, y + 234, 66, 19, true, b -> onClose()));
    }

    private void toggle(String label, BooleanSupplier get, Consumer<Boolean> set) {
        int row = row(label);
        addRenderableWidget(RotChrome.button(font, Component.literal(get.getAsBoolean() ? "On" : "Off"),
                x + panelWidth - 98, row, 84, 18, false, b -> { set.accept(!get.getAsBoolean()); config.save(); b.setMessage(Component.literal(get.getAsBoolean() ? "On" : "Off")); }));
    }
    private void cycle(String label, java.util.function.Supplier<String> get, Consumer<String> set, Enum<?>[] values) {
        int row = row(label);
        addRenderableWidget(RotChrome.button(font, Component.literal(get.get()), x + panelWidth - 160, row, 146, 18, false, b -> {
            int i = 0; while (i < values.length && !values[i].name().equals(get.get())) i++;
            set.accept(values[(i + 1) % values.length].name()); config.save(); b.setMessage(Component.literal(get.get()));
        }));
    }
    private int row(String label) { labels.add(label); return y + 58 + (labels.size() - 1) * 19; }
    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        RotChrome.panel(g, x, y, panelWidth, 260);
        RotChrome.text(g, font, "Render Optimizer", x + 12, y + 11, panelWidth - 24, RotChrome.TEXT);
        for (int i = 0; i < labels.size(); i++) RotChrome.text(g, font, labels.get(i), x + 12, y + 63 + i * 19, panelWidth - 180, RotChrome.TEXT);
        super.extractRenderState(g, mx, my, delta);
    }
    @Override public void removed() { config.save(); }
    @Override public void onClose() { Minecraft.getInstance().gui.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}
