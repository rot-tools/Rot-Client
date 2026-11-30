package fi.rotclient.rebuild.illegal.autocommands;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PopupStateTest {
    @Test
    void fadeInKeepsNoticeButExpiryDropsIt() {
        var popup = new PopupState();
        var notice = new CommandShortcut.Notice("Warp", "Arrived");
        long start = 10_000L;
        popup.show(notice, start);
        assertEquals(0f, popup.opacity(start, 2));
        assertEquals(notice, popup.notice());
        assertEquals(1f, popup.opacity(start + 1_000_000_000L, 2));
        assertEquals(0f, popup.opacity(start + 2_000_000_000L, 2));
        assertNull(popup.notice());
    }
}
