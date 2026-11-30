package fi.rotclient.rebuild.illegal;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

/** One board's observed covers and revealed cards. Never changes a menu slot. */
final class SuperpairsMemory<T> {
    private final Set<Integer> covered = new HashSet<>();
    private final Map<Integer, T> remembered = new HashMap<>();
    private final UnaryOperator<T> copy;

    SuperpairsMemory(UnaryOperator<T> copy) {
        this.copy = copy;
    }

    void observe(int slot, boolean cover, T revealed) {
        if (cover) {
            covered.add(slot);
        } else if (covered.remove(slot) && revealed != null) {
            remembered.put(slot, copy.apply(revealed));
        }
    }

    T preview(int slot, boolean cover) {
        return cover ? remembered.get(slot) : null;
    }

    void clear() {
        covered.clear();
        remembered.clear();
    }
}
