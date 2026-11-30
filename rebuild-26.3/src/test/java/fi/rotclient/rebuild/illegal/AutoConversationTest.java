package fi.rotclient.rebuild.illegal;

import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AutoConversationTest {
    private static final ClickEvent.Custom FIRST = action("first");
    private static final ClickEvent.Custom SECOND = action("second");

    @Test
    void choosesFirstEligibleActionAndRespectsMultiOptionToggle() {
        var message = Component.literal("Select an option: ")
                .append(option(FIRST, ChatFormatting.RED))
                .append(option(SECOND, ChatFormatting.GREEN));
        assertEquals(SECOND, AutoConversation.select(message, false, true));
        assertEquals(FIRST, AutoConversation.select(message, true, false));
        assertNull(AutoConversation.select(message, false, false));
    }

    @Test
    void recognizesGreenStyledLabelAndIgnoresOtherMessagesAndClickTypes() {
        var choice = Component.literal("[").withStyle(style -> style.withClickEvent(FIRST))
                .append(Component.literal("Continue").withStyle(ChatFormatting.GREEN))
                .append("]");
        assertEquals(FIRST, AutoConversation.select(Component.literal("[NPC] Guide: ").append(choice), true, true));
        assertNull(AutoConversation.select(Component.literal("Player: ").append(choice), true, true));
        var command = Component.literal("[NPC] Continue").withStyle(style ->
                style.withColor(ChatFormatting.GREEN).withClickEvent(new ClickEvent.RunCommand("/help")));
        assertNull(AutoConversation.select(command, true, true));
    }

    private static Component option(ClickEvent.Custom action, ChatFormatting color) {
        return Component.literal("[Choice]").withStyle(style -> style.withColor(color).withClickEvent(action));
    }

    private static ClickEvent.Custom action(String path) {
        return new ClickEvent.Custom(Identifier.fromNamespaceAndPath("rot_test", path), Optional.empty());
    }
}
