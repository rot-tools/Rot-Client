package fi.rotclient.rebuild.illegal;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AutoHarpPolicyTest {
    private final AutoHarpPolicy policy = new AutoHarpPolicy();
    private final int[] items = new int[54];

    @Test
    void notesUsePlayableRowAndUnchangedBoardDoesNotRepeat() {
        Arrays.fill(items, 1);
        items[31] = 2;
        assertEquals(-1, observe());
        items[42] = 2;
        items[38] = 2;
        assertEquals(38, observe());
        assertEquals(-1, observe());
        items[44] = 2;
        assertEquals(-1, observe());
    }

    @Test
    void repeatedNoteInSameLaneWorksWhenApproachRowChanges() {
        Arrays.fill(items, 1);
        items[40] = 2;
        assertEquals(40, observe());
        items[31] = 2;
        assertEquals(40, observe());
        assertEquals(-1, observe());
        policy.reset();
        assertEquals(40, observe());
    }

    @Test
    void rejectsSetupMenuAndUnrelatedTitles() {
        assertTrue(AutoHarpPolicy.isHarpTitle("Harp - La Vie en Rose"));
        assertFalse(AutoHarpPolicy.isHarpTitle("Harp"));
        assertFalse(AutoHarpPolicy.isHarpTitle("Personal Harp"));
    }

    private int observe() {
        return policy.observe(slot -> items[slot], slot -> items[slot] == 2);
    }
}
