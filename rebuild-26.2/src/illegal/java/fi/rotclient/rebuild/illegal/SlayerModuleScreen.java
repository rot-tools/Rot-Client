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

final class SlayerModuleScreen extends Screen {
    private static final int PANEL_HEIGHT = 233;
    private static final int FIRST_ROW = 51;
    private static final int ROW_STEP = 21;
    private final Screen parent;
    private final IllegalSettings config;
    private final SlayerModuleSettings options;
    private final int kind;
    private final List<String> labels = new ArrayList<>();
    private int x, y, panelWidth;

    SlayerModuleScreen(Screen parent, IllegalSettings config, int kind) {
        super(Component.literal(kind==0?"Auto Soulcry":kind==1?"Boss ESP":"Miniboss ESP"));
        this.parent = parent;
        this.config = config;
        options = config.slayerModules;
        this.kind=kind;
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
        if(kind==0) {
            toggle("Check boss hitbox", () -> options.hitbox, v -> options.hitbox=v);
            toggle("Tick based", () -> options.tickBased, v -> options.tickBased=v);
            toggle("Attack based", () -> options.attackBased, v -> options.attackBased=v);
            toggle("Other bosses (attack)", () -> options.otherBosses, v -> options.otherBosses=v);
            slider("Min delay",0,5,options.minDelay," ticks",v -> options.minDelay=v);
            slider("Max delay",0,5,options.maxDelay," ticks",v -> options.maxDelay=v);
        } else {
            var esp=kind==1?options.boss:options.mini;
            toggle("Depth check", () -> esp.depth, v -> esp.depth=v);
            toggle("Show tracer", () -> esp.tracer, v -> esp.tracer=v);
            slider("Highlight width",1,10,esp.width,"",v -> esp.width=v);
            color(kind==1?"Highlight color":"Normal boss color",esp.color,v->esp.color=v);
            if(kind==2)color("Special boss color",esp.specialColor,v->esp.specialColor=v);
        }
        addRenderableWidget(RotChrome.button(font, Component.literal("Done"), x + panelWidth - 76, y + 205,
                64, 20, true, button -> onClose()));
    }

    private void color(String title,int value,IntConsumer write) {
        EditBox hex=new EditBox(font,controlsX(),row(title),controlsWidth(),18,Component.literal(title));
        hex.setMaxLength(7);hex.setValue(String.format(Locale.ROOT,"#%06X",value & 0xffffff));
        hex.setResponder(text -> {
            String digits=text.startsWith("#")?text.substring(1):text;
            if(digits.matches("[0-9a-fA-F]{6}"))write.accept(Integer.parseInt(digits,16));
        });
        addRenderableWidget(hex);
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
        RotChrome.text(graphics, font, kind==0?"Auto Soulcry":kind==1?"Boss ESP":"Miniboss ESP", x + 12, y + 10, panelWidth - 24, RotChrome.TEXT);
        for (int i = 0; i < labels.size(); i++) {
            RotChrome.text(graphics, font, labels.get(i), x + 12, y + FIRST_ROW + 5 + i * ROW_STEP,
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
