package fi.rotclient.rebuild.illegal;

import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Binds the old Plus sequence solvers to the currently open experiment. */
final class AutoExperiments {
    private static final int BOARD_SIZE = 54;
    private final IllegalSettings settings;
    private final SuperpairsMemory<ItemStack> memory = new SuperpairsMemory<>(ItemStack::copy);
    private AbstractContainerScreen<?> bound;
    private AutoExperimentsPolicy.Handler handler;
    private boolean superpairs;
    private long nextClickNanos;

    AutoExperiments(IllegalSettings settings) {
        this.settings = settings;
    }

    private boolean bind(Minecraft client) {
        var current = client.gui.screen();
        if (!settings.autoExperiments || client.player == null || client.level == null
                || !(current instanceof AbstractContainerScreen<?> screen)
                || screen.getMenu() != client.player.containerMenu
                || screen.getMenu().slots.size() < BOARD_SIZE
                || screen.getMenu().slots.get(BOARD_SIZE - 1).container == client.player.getInventory()) {
            clear();
            return false;
        }
        if (screen == bound) return handler != null || superpairs;
        clear();
        bound = screen;
        String title = screen.getTitle().getString();
        if (!title.endsWith(")")) return false;
        handler = AutoExperimentsPolicy.handlerFor(AutoExperimentsPolicy.forTitle(title));
        superpairs = settings.experimentSuperpairs && title.startsWith("Superpairs (");
        if (handler == null && !superpairs) return false;
        observe(-1);
        return true;
    }

    void clear() {
        if (bound == null) return;
        bound = null;
        handler = null;
        superpairs = false;
        memory.clear();
        nextClickNanos = 0;
    }

    void onPacket(int containerId, int slot) {
        Minecraft client = Minecraft.getInstance();
        if (!client.isSameThread() || containerId < 0 || slot < -1
                || !bind(client) || bound.getMenu().containerId != containerId
                || slot >= BOARD_SIZE) return;
        observe(slot);
    }

    private void observe(int changedSlot) {
        var slots = bound.getMenu().slots;
        if (superpairs) {
            if (changedSlot == -1) {
                for (int i = 0; i < BOARD_SIZE; i++) observeCard(i, slots.get(i).getItem());
            } else if (changedSlot >= 0 && changedSlot < BOARD_SIZE) {
                observeCard(changedSlot, slots.get(changedSlot).getItem());
            }
            return;
        }
        var snapshot = new ArrayList<AutoExperimentsPolicy.SlotView>(BOARD_SIZE);
        for (int i = 0; i < BOARD_SIZE; i++) {
            ItemStack stack = slots.get(i).getItem();
            snapshot.add(new AutoExperimentsPolicy.SlotView(i,
                    stack.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE) != null || stack.hasFoil(),
                    itemPath(stack), stack.getHoverName().getString(), stack.getCount()));
        }
        handler.onSlotUpdate(snapshot, options());
    }

    private void observeCard(int slot, ItemStack stack) {
        boolean cover = isCover(stack);
        // Empty transient slots may arrive between a cover and the revealed item.
        if (stack.isEmpty()) return;
        boolean status = stack.is(Items.CLOCK) || stack.is(Items.CAULDRON) || stack.is(Items.BOOKSHELF)
                || stack.is(Items.BARRIER)
                || (stack.is(Items.GLOWSTONE) && !stack.getHoverName().getString().equals("Enchanted Book"));
        memory.observe(slot, cover, cover || status ? null : stack);
    }

    void tick(Minecraft client) {
        if (!bind(client) || handler == null || client.gameMode == null) return;
        var menu = bound.getMenu();
        long now = System.nanoTime();
        if (menu.getSlot(AutoExperimentsPolicy.CENTER_SLOT).getItem().is(Items.CLOCK)
                && (nextClickNanos == 0 || now - nextClickNanos >= 0)) {
            var next = handler.nextClick();
            if (next.isPresent()) {
                long delay = AutoExperimentsPolicy.delay(settings.experimentDelayMs,
                        settings.experimentDelayVarietyMs, ThreadLocalRandom.current());
                nextClickNanos = now + delay * 1_000_000L;
                client.gameMode.handleContainerInput(menu.containerId, next.getAsInt(), 0,
                        ContainerInput.CLONE, client.player);
            }
        }
        if (handler.shouldClose(settings.experimentAutoClose, options())) {
            client.player.closeContainer();
            clear();
        }
    }

    boolean blocksManualClick(AbstractContainerScreen<?> screen, int slot) {
        if (!settings.autoExperiments || screen != bound || handler == null || slot < 9 || slot >= 45) return false;
        ItemStack phase = screen.getMenu().getSlot(AutoExperimentsPolicy.CENTER_SLOT).getItem();
        return phase.is(Items.CLOCK) || phase.is(Items.GLOWSTONE);
    }

    boolean drawRememberedCard(AbstractContainerScreen<?> screen, GuiGraphicsExtractor graphics, Slot slot) {
        ItemStack remembered = rememberedCard(screen, slot);
        if (remembered == null) return false;
        int x = slot.x, y = slot.y;
        graphics.fill(x, y, x + 16, y + 16, 0x90452C58);
        graphics.item(remembered, x, y);
        graphics.itemDecorations(Minecraft.getInstance().font, remembered, x, y);
        graphics.fill(x, y + 15, x + 16, y + 16, 0xFFD9A5FF);
        return true;
    }

    boolean drawRememberedTooltip(AbstractContainerScreen<?> screen, GuiGraphicsExtractor graphics,
                                  Slot slot, int mouseX, int mouseY) {
        ItemStack remembered = rememberedCard(screen, slot);
        if (remembered == null || !screen.getMenu().getCarried().isEmpty()) return false;
        graphics.setTooltipForNextFrame(Minecraft.getInstance().font, remembered, mouseX, mouseY);
        return true;
    }

    private ItemStack rememberedCard(AbstractContainerScreen<?> screen, Slot slot) {
        if (!settings.autoExperiments || !superpairs || screen != bound
                || slot == null || slot.index < 0 || slot.index >= BOARD_SIZE) return null;
        return memory.preview(slot.index, isCover(slot.getItem()));
    }

    private AutoExperimentsPolicy.Options options() {
        return new AutoExperimentsPolicy.Options(settings.experimentMaxXp, settings.experimentSerums);
    }

    private static boolean isCover(ItemStack stack) {
        String path = itemPath(stack);
        return path.endsWith("stained_glass_pane") || path.endsWith("stained_glass");
    }

    private static String itemPath(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
    }
}
