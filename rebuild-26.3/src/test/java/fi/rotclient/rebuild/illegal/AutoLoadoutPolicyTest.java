package fi.rotclient.rebuild.illegal;

import com.mojang.blaze3d.platform.InputConstants;

import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class AutoLoadoutPolicyTest {
    @Test
    void recognizesTheMenuAndMapsAllTwelveSlots() {
        assertEquals(12, AutoLoadoutPolicy.menuCapacity("(4/12) Loadouts"));
        assertEquals(12, AutoLoadoutPolicy.menuCapacity("(12/12) Loadouts"));
        assertEquals(0, AutoLoadoutPolicy.menuCapacity("(4/12) Wardrobe"));
        assertEquals(0, AutoLoadoutPolicy.menuCapacity("(13/12) Loadouts"));
        assertArrayEquals(new int[]{14, 15, 16, 23, 24, 25, 32, 33, 34, 41, 42, 43},
                IntStream.range(0, 12).map(AutoLoadoutPolicy::containerSlot).toArray());
    }

    @Test
    void respectsEmptyAndAlreadySelectedEntries() {
        assertTrue(AutoLoadoutPolicy.equipped(List.of("A loadout", "", "Right-click to edit!")));
        assertFalse(AutoLoadoutPolicy.equipped(List.of("A loadout", "Left-click to equip!", "Right-click to edit!")));
        assertFalse(AutoLoadoutPolicy.equipped(List.of("Left-click to equip!", "", "Right-click to edit!")));
        assertTrue(AutoLoadoutPolicy.unavailable("Empty Loadout", List.of()));
        assertFalse(AutoLoadoutPolicy.unavailable("Mining", List.of("Left-click to equip!")));
    }

    @Test
    void closesRefreshedMenusOnceAndWaitsForEmptyCursor() {
        var window = new AutoLoadoutPolicy.CloseWindow(10);
        Object original = new Object();
        Object refreshed = new Object();
        assertFalse(window.shouldClose(9, original, true));
        assertFalse(window.shouldClose(10, original, false));
        assertFalse(window.shouldClose(11, null, true));
        assertTrue(window.shouldClose(12, original, true));
        assertFalse(window.shouldClose(13, original, true));
        assertTrue(window.shouldClose(15, refreshed, true));
        assertFalse(window.shouldClose(27, new Object(), true));
    }

    @Test
    void clampsTimingAndRemovesInvalidOrRepeatedBinds() {
        var settings = new AutoLoadoutSettings();
        settings.equipDelay = -1;
        settings.closeDelay = 12;
        settings.variety = 9;
        settings.keys = new int[]{InputConstants.KEY_G, InputConstants.KEY_G, InputConstants.KEY_RSHIFT};
        settings.normalize();
        assertFalse(settings.enabled);
        assertEquals(1, settings.equipDelay);
        assertEquals(8, settings.closeDelay);
        assertEquals(5, settings.variety);
        assertEquals(12, settings.keys.length);
        assertEquals(0, settings.slotForKey(InputConstants.KEY_G));
        assertEquals(-1, settings.keys[1]);
        assertEquals(-1, settings.slotForKey(InputConstants.KEY_RSHIFT));
    }
}
