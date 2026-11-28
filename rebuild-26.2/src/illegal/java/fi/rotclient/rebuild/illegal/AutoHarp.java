package fi.rotclient.rebuild.illegal;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Items;

/** Rot Client bridge for Starred's Ionic AutoHarp.kt behavior. */
final class AutoHarp {
    private final AutoHarpPolicy notes = new AutoHarpPolicy();
    private AbstractContainerScreen<?> activeScreen;

    void tick(Minecraft client, boolean enabled) {
        if (!enabled || client.player == null || client.gameMode == null || client.level == null
                || !(client.gui.screen() instanceof AbstractContainerScreen<?> screen)
                || !(screen.getMenu() instanceof ChestMenu menu)
                || menu != client.player.containerMenu || menu.getType() != MenuType.GENERIC_9x6
                || menu.slots.size() <= AutoHarpPolicy.LAST_NOTE_SLOT) {
            clear();
            return;
        }
        if (screen != activeScreen) {
            clear();
            if (!AutoHarpPolicy.isHarpTitle(AutoExperimentsPolicy.stripControlCodes(screen.getTitle().getString()))) return;
            activeScreen = screen;
        }
        int slot = notes.observe(index -> menu.getSlot(index).getItem().getItem().hashCode(),
                index -> menu.getSlot(index).getItem().is(Items.QUARTZ_BLOCK));
        if (slot != AutoHarpPolicy.NO_NOTE) {
            client.gameMode.handleContainerInput(menu.containerId, slot, 0, ContainerInput.CLONE, client.player);
        }
    }

    void clear() {
        if (activeScreen == null) return;
        activeScreen = null;
        notes.reset();
    }
}
