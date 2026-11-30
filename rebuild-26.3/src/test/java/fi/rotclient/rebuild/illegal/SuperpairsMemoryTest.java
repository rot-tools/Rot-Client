package fi.rotclient.rebuild.illegal;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SuperpairsMemoryTest {
    @Test
    void keepsIndependentSnapshotsForRevealedCardsAfterTheyAreCoveredAgain() {
        var memory = new SuperpairsMemory<List<String>>(ArrayList::new);
        var first = new ArrayList<>(List.of("Enchanted Book"));
        memory.observe(10, true, null);
        memory.observe(11, true, null);
        memory.observe(10, false, first);
        memory.observe(11, false, List.of("Experience Bottle"));
        first.set(0, "Mutated");
        assertNull(memory.preview(10, false));
        memory.observe(10, true, null);
        memory.observe(11, true, null);
        assertEquals(List.of("Enchanted Book"), memory.preview(10, true));
        assertEquals(List.of("Experience Bottle"), memory.preview(11, true));
        memory.clear();
        assertNull(memory.preview(10, true));
        assertNull(memory.preview(11, true));
    }

    @Test
    void ignoresItemsThatNeverReplacedACover() {
        var memory = new SuperpairsMemory<String>(item -> item);
        memory.observe(12, false, "Menu button");
        memory.observe(12, true, null);
        assertNull(memory.preview(12, true));
    }
}
