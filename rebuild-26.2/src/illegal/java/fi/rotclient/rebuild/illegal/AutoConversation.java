package fi.rotclient.rebuild.illegal;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket;

/** Behaviour port of Starred's Ionic 0.0.3 AutoConversation.kt. */
final class AutoConversation {
    private static final TextColor GREEN = TextColor.fromLegacyFormat(ChatFormatting.GREEN);
    private final IllegalSettings settings;
    private Pending pending;
    private long ticks;

    AutoConversation(IllegalSettings settings) {
        this.settings = settings;
    }

    void register() {
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay && settings.autoConversation) onMessage(message);
        });
    }

    private void onMessage(Component message) {
        Minecraft client = Minecraft.getInstance();
        var connection = client.getConnection();
        if (connection == null || client.level == null || client.player == null) return;
        var action = select(message, settings.conversationMulti, settings.conversationGreen);
        if (action == null) return;
        pending = null;
        if (settings.conversationDelay == 0) {
            send(connection, action);
        } else {
            int delay = settings.conversationDelay + ThreadLocalRandom.current().nextInt(4);
            pending = new Pending(connection, client.level, action, ticks + delay);
        }
    }

    void tick(Minecraft client) {
        ticks++;
        if (pending == null) return;
        if (!settings.autoConversation || pending.connection() != client.getConnection()
                || pending.level() != client.level || client.player == null) {
            pending = null;
            return;
        }
        if (ticks < pending.due()) return;
        Pending next = pending;
        pending = null;
        send(next.connection(), next.action());
    }

    void clear() {
        pending = null;
    }

    private static void send(ClientPacketListener connection, ClickEvent.Custom action) {
        connection.send(new ServerboundCustomClickActionPacket(action.id(), action.payload()));
    }

    static ClickEvent.Custom select(Component message, boolean multi, boolean green) {
        String text = AutoExperimentsPolicy.stripControlCodes(message.getString());
        if (!text.startsWith("[NPC]") && !text.startsWith("Select an option:")) return null;
        ClickEvent.Custom first = candidate(message, green);
        for (Component sibling : message.getSiblings()) {
            ClickEvent.Custom next = candidate(sibling, green);
            if (next == null) continue;
            if (first == null) first = next;
            else if (!multi) return null;
            else break;
        }
        return first;
    }

    private static ClickEvent.Custom candidate(Component component, boolean green) {
        if (!(component.getStyle().getClickEvent() instanceof ClickEvent.Custom action)) return null;
        if (!green || GREEN.equals(component.getStyle().getColor())) return action;
        String text = component.getString();
        int bracket = text.lastIndexOf('[');
        if (text.startsWith("\u00a7a", bracket + 1)) return action;
        if (bracket < 0 || bracket + 1 == text.length()) return null;
        int[] offset = {0};
        boolean greenLabel = component.visit((style, segment) -> {
            offset[0] += segment.length();
            return offset[0] > bracket + 1 ? Optional.of(GREEN.equals(style.getColor())) : Optional.empty();
        }, Style.EMPTY).orElse(false);
        return greenLabel ? action : null;
    }

    private record Pending(ClientPacketListener connection, ClientLevel level, ClickEvent.Custom action, long due) {}
}
