package fi.rotclient.rebuild.illegal;

import fi.rotclient.rebuild.RebuildClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Read-only view of the 27 storage slots and nine hotbar slots. */
final class InventoryScreenHud {
    private static final int COLUMNS = 9;
    private static final int ROWS = 4;
    private static final int SLOT_SIZE = 18;
    private static final int PADDING = 4;
    private static final int HOTBAR_GAP = 3;
    private static final int WIDTH = PADDING * 2 + COLUMNS * SLOT_SIZE;
    private static final int HEIGHT = PADDING * 2 + ROWS * SLOT_SIZE + HOTBAR_GAP;

    private InventoryScreenHud() {}

    static RebuildClient.HudOverlay register() {
        return RebuildClient.registerHudOverlay("inventory_screen", "Inventory Screen", WIDTH, HEIGHT,
                (graphics, delta) -> draw(graphics));
    }

    private static void draw(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        var inventory = client.player.getInventory();
        graphics.fill(0, 0, WIDTH, HEIGHT, 0xD918141C);
        graphics.fill(0, 0, WIDTH, 1, 0xFFE11D48);

        for (int row = 0; row < ROWS; row++) {
            boolean hotbar = row == ROWS - 1;
            int y = PADDING + row * SLOT_SIZE + (hotbar ? HOTBAR_GAP : 0);
            for (int column = 0; column < COLUMNS; column++) {
                int x = PADDING + column * SLOT_SIZE;
                int slot = hotbar ? column : (row + 1) * COLUMNS + column;
                graphics.fill(x, y, x + 17, y + 17, 0xFF342638);
                graphics.fill(x + 1, y + 1, x + 16, y + 16, 0xFF201925);
                var stack = inventory.getItem(slot);
                if (!stack.isEmpty()) {
                    graphics.item(stack, x, y);
                    graphics.itemDecorations(client.font, stack, x, y);
                }
            }
        }
    }
}
