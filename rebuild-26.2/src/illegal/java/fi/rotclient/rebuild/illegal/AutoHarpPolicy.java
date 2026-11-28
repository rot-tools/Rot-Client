package fi.rotclient.rebuild.illegal;

import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;

/** Ionic 0.0.3 AutoHarp board fingerprint, with the note row used by the old Plus solver. */
final class AutoHarpPolicy {
    static final int FIRST_BOARD_SLOT = 28;
    static final int FIRST_NOTE_SLOT = 37;
    static final int LAST_NOTE_SLOT = 43;
    static final int NO_NOTE = -1;

    private int previousFingerprint;

    int observe(IntUnaryOperator itemFingerprint, IntPredicate isQuartz) {
        int fingerprint = 0;
        int note = NO_NOTE;
        for (int slot = FIRST_BOARD_SLOT; slot <= LAST_NOTE_SLOT; slot++) {
            fingerprint = 31 * fingerprint + itemFingerprint.applyAsInt(slot);
            if (note == NO_NOTE && slot >= FIRST_NOTE_SLOT && isQuartz.test(slot)) {
                note = slot;
            }
        }
        if (fingerprint == previousFingerprint) return NO_NOTE;
        previousFingerprint = fingerprint;
        return note;
    }

    void reset() {
        previousFingerprint = 0;
    }

    static boolean isHarpTitle(String title) {
        return title.startsWith("Harp - ");
    }
}
