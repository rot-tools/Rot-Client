package fi.rotclient.rebuild.illegal;

import fi.rotclient.rebuild.Category;
import fi.rotclient.rebuild.ClientEdition;
import fi.rotclient.rebuild.DashboardScreen;
import fi.rotclient.rebuild.ModuleCard;
import fi.rotclient.rebuild.ModuleCard.Action;
import fi.rotclient.rebuild.ModuleCard.Keybind;
import fi.rotclient.rebuild.ModuleCard.Toggle;
import fi.rotclient.rebuild.RebuildClient;
import fi.rotclient.rebuild.illegal.autocommands.AutoCommandsClient;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import org.lwjgl.glfw.GLFW;

public final class IllegalEdition implements ClientEdition {
    public static final int AUTO_ATTACK = 1;
    public static final int AUTO_USE = 2;
    public static final int AUTO_BREAK = 4;
    public static final int REPLACE_VANILLA_ATTACK = 8;
    public static final int REPLACE_VANILLA_USE = 16;
    private static IllegalSettings settings = new IllegalSettings();
    private static AutoLoadout autoLoadout;
    private static AutoClicker autoClicker;
    private static AutoHealing autoHealing;
    private static RewardClaim rewardClaim;
    private static AutoExperiments autoExperiments;
    private static AutoFishing autoFishing;
    private AutoConversation autoConversation;
    private final AutoHarp autoHarp = new AutoHarp();
    private RebuildClient.HudOverlay inventoryScreen;
    private boolean sprintWasDown;
    private boolean dashboardWasDown;

    @Override
    public void initialize() {
        settings = IllegalSettings.load();
        autoLoadout = new AutoLoadout(settings.autoLoadout);
        autoClicker = new AutoClicker(settings.autoClicker);
        autoHealing = new AutoHealing(settings.autoHealing);
        autoHealing.register();
        new AutoCommandsClient().register();
        rewardClaim = new RewardClaim(settings);
        rewardClaim.register();
        SkyBlockResourcePacks.register();
        inventoryScreen = InventoryScreenHud.register();
        autoExperiments = new AutoExperiments(settings);
        autoFishing = new AutoFishing(settings.autoFishing);
        autoFishing.register();
        autoConversation = new AutoConversation(settings);
        autoConversation.register();
        ClientTickEvents.START_CLIENT_TICK.register(autoClicker::tick);
        ClientTickEvents.START_CLIENT_TICK.register(client -> autoHarp.tick(client, settings.autoHarp));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    @Override
    public List<ModuleCard> modules() {
        return List.of(
                new ModuleCard("camera_tweaks", "Camera Tweaks",
                        "Customize third-person perspective, collision and distance.", Category.RENDER,
                        List.of(new Toggle("Camera Tweaks", () -> settings.cameraTweaks.enabled, value -> {
                            settings.cameraTweaks.enabled = value;
                            settings.save();
                        }), new Action("Camera settings", parent -> Minecraft.getInstance().gui.setScreen(
                                new CameraTweaksScreen(parent, settings))))),
                new ModuleCard("trajectories", "Trajectories",
                        "Preview bow and pearl paths and predicted impacts.", Category.RENDER,
                        List.of(new Toggle("Trajectories", () -> settings.trajectories.enabled, value -> {
                            settings.trajectories.enabled = value;
                            settings.save();
                        }), new Action("Trajectory settings", parent -> Minecraft.getInstance().gui.setScreen(
                                new TrajectorySettingsScreen(parent, settings))))),
                new ModuleCard("auto_harp", "Auto Harp",
                        "Play Melody's Harp by pressing the notes as they reach the play row.", Category.UTILITIES,
                        List.of(new Toggle("Auto Harp", () -> settings.autoHarp, value -> {
                            settings.autoHarp = value;
                            autoHarp.clear();
                            settings.save();
                        }))),
                new ModuleCard("auto_conversation", "Auto Conversation",
                        "Continue NPC dialogue using the options offered in chat.", Category.UTILITIES,
                        List.of(new Toggle("Auto Conversation", () -> settings.autoConversation, value -> {
                            settings.autoConversation = value;
                            autoConversation.clear();
                            settings.save();
                        }), new Toggle("Multi-option dialogues", () -> settings.conversationMulti, value -> {
                            settings.conversationMulti = value;
                            autoConversation.clear();
                            settings.save();
                        }), new Toggle("Check green color", () -> settings.conversationGreen, value -> {
                            settings.conversationGreen = value;
                            autoConversation.clear();
                            settings.save();
                        }), new Action("Conversation settings", parent -> Minecraft.getInstance().gui.setScreen(
                                new ConversationSettingsScreen(parent, settings))))),
                new ModuleCard("auto_fishing", "Auto Fishing",
                        "Reel in fishing bites, recast and optionally use a catch ability.", Category.FISHING,
                        List.of(new Toggle("Auto Fishing", () -> settings.autoFishing.enabled, enabled -> {
                            settings.autoFishing.enabled = enabled;
                            settings.save();
                        }), new Action("Fishing settings", parent -> Minecraft.getInstance().gui.setScreen(
                                new AutoFishingScreen(parent, settings))))),
                new ModuleCard("auto_experiments", "Auto Experimentation Table",
                        "Replay Chronomatron and Ultrasequencer and preview remembered Superpairs cards.", Category.UTILITIES,
                        List.of(new Toggle("Auto Experimentation Table", () -> settings.autoExperiments, enabled -> {
                            settings.autoExperiments = enabled;
                            autoExperiments.clear();
                            settings.save();
                        }), new Toggle("Remember Superpairs cards", () -> settings.experimentSuperpairs, enabled -> {
                            settings.experimentSuperpairs = enabled;
                            autoExperiments.clear();
                            settings.save();
                        }), new Action("Experiment settings", parent -> Minecraft.getInstance().gui.setScreen(
                                new ExperimentSettingsScreen(parent, settings))))),
                new ModuleCard("inventory_screen", "Inventory Screen",
                        "Show your carried items and hotbar in a movable HUD.", Category.HUD_DISPLAY,
                        List.of(new Toggle("Inventory Screen", inventoryScreen::enabled, inventoryScreen::setEnabled),
                                new Action("Edit HUD layout", inventoryScreen::editLayout))),
                new ModuleCard("click_gui", "Click GUI",
                        "Open or close the dashboard with an additional keyboard shortcut.", Category.INTERFACE,
                        List.of(new Toggle("Use custom shortcut", () -> settings.clickGui, value -> {
                            settings.clickGui = value;
                            settings.save();
                        }), new Keybind("Dashboard key", () -> settings.clickGuiKey, value -> {
                            settings.clickGuiKey = configurableKey(value);
                            dashboardWasDown = true;
                            settings.save();
                        }))),
                new ModuleCard("fullbright_night", "Fullbright and Night",
                        "Change the client lightmap or sky for the current world.", Category.RENDER,
                        List.of(
                                new Toggle("Use Fullbright", IllegalEdition::fullbrightEnabled,
                                        value -> setLighting(FullbrightNightPolicy.setFullbright(lighting(), value))),
                                new Toggle("Always Night", IllegalEdition::alwaysNightEnabled,
                                        value -> setLighting(FullbrightNightPolicy.setAlwaysNight(lighting(), value))),
                                new Toggle("Allow both", () -> settings.forceBoth,
                                        value -> setLighting(FullbrightNightPolicy.setForceBoth(lighting(), value))))),
                new ModuleCard("auto_sprint", "Auto Sprint",
                        "Sustain vanilla sprint input while enabled on the test server.", Category.UTILITIES,
                        List.of(new Toggle("Auto Sprint", IllegalEdition::autoSprintEnabled, this::setAutoSprint),
                                new Keybind("Toggle key", () -> settings.autoSprintKey, value -> {
                                    settings.autoSprintKey = configurableKey(value);
                                    settings.save();
                                }))),
                new ModuleCard("autocommands", "AutoCommands",
                        "Send saved commands with one keypress and show optional warp feedback.", Category.UTILITIES,
                        List.of(new Toggle("AutoCommands", IllegalEdition::autoCommandsEnabled, value -> {
                            settings.autoCommands = value;
                            settings.save();
                        }), new Action("Edit shortcuts and popup style", parent -> {
                            Minecraft client = Minecraft.getInstance();
                            var screen = AutoCommandsClient.settingsScreen(parent);
                            if (screen != parent) client.gui.setScreen(screen);
                        }))),
                new ModuleCard("auto_loadout", "Auto Loadout",
                        "Equip a saved loadout with a hotkey on the designated test server.", Category.UTILITIES,
                        List.of(new Toggle("Auto Loadout", () -> settings.autoLoadout.enabled, enabled -> {
                            settings.autoLoadout.enabled = enabled;
                            settings.save();
                        }), new Action("Edit timing and keybinds", parent ->
                                Minecraft.getInstance().gui.setScreen(new AutoLoadoutScreen(parent, settings))))),
                new ModuleCard("reward_claim", "Daily Reward Claim",
                        "Open Hypixel daily rewards with item icons and streak details.", Category.INTERFACE,
                        List.of(new Toggle("Daily Reward Claim", () -> settings.rewardClaim, value -> {
                            settings.rewardClaim = value;
                            settings.save();
                        }))),
                new ModuleCard("legacy_textures", "Legacy SkyBlock Textures",
                        "Restore classic item models and select compatible resource packs.", Category.RENDER,
                        List.of(new Toggle("Replace SkyBlock item models", IllegalEdition::legacyTexturesEnabled, value -> {
                            settings.legacyTextures = value;
                            settings.save();
                        }), new Action("Manage resource packs", SkyBlockResourcePacks::openSelection),
                                new Action("MSC Black Glass settings", parent -> Minecraft.getInstance().gui.setScreen(
                                        new BlackGlassScreen(parent, settings))))),
                new ModuleCard("auto_healing", "Auto Healing",
                        "Use a selected hotbar healing item below a SkyBlock health threshold.", Category.COMBAT,
                        List.of(new Toggle("Auto Healing", () -> settings.autoHealing.enabled, value -> {
                            autoHealing.updateEnabled(value);
                            settings.save();
                        }), new Action("Healing settings", parent -> Minecraft.getInstance().gui.setScreen(
                                new AutoHealingScreen(parent, settings))))),
                new ModuleCard("auto_clicker", "Auto Clicker",
                        "Repeat attack or use while holding an input in a test world.", Category.COMBAT,
                        List.of(new Toggle("Auto Clicker", () -> settings.autoClicker.enabled, value -> {
                                    settings.autoClicker.enabled = value;
                                    settings.save();
                                }),
                                new Action("Clicker settings", parent ->
                                        Minecraft.getInstance().gui.setScreen(new AutoClickerScreen(parent, settings))))));
    }

    public static int autoClickerActions(Minecraft client) {
        return autoClicker == null ? 0 : autoClicker.takeActions(client);
    }

    public static void observeExperimentPacket(int containerId, int slot) {
        if (settings.autoExperiments && autoExperiments != null) autoExperiments.onPacket(containerId, slot);
    }

    public static void observeFishingMarker(int entityId) {
        if (settings.autoFishing.enabled && autoFishing != null) autoFishing.observeMarker(entityId);
    }

    public static int fishingMovement() {
        return settings.autoFishing.enabled && autoFishing != null ? autoFishing.movement() : 0;
    }

    public static void drawTrajectories() {
        Trajectories.render(settings.trajectories);
    }

    public static boolean skipFrontCamera() {
        var camera = settings.cameraTweaks;
        return camera.enabled && camera.noFront;
    }

    public static boolean cameraClipEnabled() {
        var camera = settings.cameraTweaks;
        return camera.enabled && camera.clip;
    }

    public static float customCameraDistance() {
        var camera = settings.cameraTweaks;
        return camera.enabled && camera.customDistance ? camera.distance : 0;
    }

    public static boolean blockExperimentClick(AbstractContainerScreen<?> screen, int slot) {
        return autoExperiments != null && autoExperiments.blocksManualClick(screen, slot);
    }

    public static boolean drawExperimentCard(AbstractContainerScreen<?> screen, GuiGraphicsExtractor graphics, Slot slot) {
        return autoExperiments != null && autoExperiments.drawRememberedCard(screen, graphics, slot);
    }

    public static boolean drawExperimentTooltip(AbstractContainerScreen<?> screen, GuiGraphicsExtractor graphics,
                                               Slot slot, int mouseX, int mouseY) {
        return autoExperiments != null && autoExperiments.drawRememberedTooltip(screen, graphics, slot, mouseX, mouseY);
    }

    public static void autoClickerMouseReleased(Minecraft client, int button) {
        if (autoClicker != null) autoClicker.mouseReleased(client, button);
    }

    public static void observeHealingActionBar(Component component) {
        if (autoHealing != null) autoHealing.observeActionBar(component);
    }

    public static void healingSlotChanged(net.minecraft.world.entity.player.Inventory inventory, int slot) {
        if (autoHealing != null) autoHealing.selectedSlotChanged(inventory, slot);
    }

    public static boolean healingSequenceActive() {
        return autoHealing != null && autoHealing.active();
    }

    public static void afterInputAutoHealing(Minecraft client) {
        if (autoHealing != null) autoHealing.afterInput(client);
    }

    public static boolean openRewardBook(BookViewScreen book, BookViewScreen.BookAccess access) {
        return rewardClaim != null && rewardClaim.openBook(book, access);
    }

    public static boolean legacyTexturesEnabled() {
        return settings.legacyTextures;
    }

    static BlackGlassSettings blackGlassSettings() {
        return settings.blackGlass;
    }

    public static boolean autoClickerKeyAssigned(int binding) {
        return settings.autoClicker.hasBinding(binding);
    }

    public static boolean autoCommandsEnabled() {
        return settings.autoCommands;
    }

    public static boolean handleAutoLoadoutKey(long window, int action, KeyEvent event) {
        return autoLoadout != null && autoLoadout.onKey(window, action, event);
    }

    public static boolean loadoutKeyAssigned(int key) {
        return settings.autoLoadout.slotForKey(key) >= 0;
    }

    public static boolean autoSprintEnabled() {
        return settings.autoSprint;
    }

    public static boolean fullbrightEnabled() {
        return settings.fullbright;
    }

    public static boolean alwaysNightEnabled() {
        return settings.alwaysNight;
    }

    private void setAutoSprint(boolean enabled) {
        settings.autoSprint = enabled;
        settings.save();
    }

    private static FullbrightNightPolicy.LightingState lighting() {
        return new FullbrightNightPolicy.LightingState(settings.fullbright, settings.alwaysNight, settings.forceBoth);
    }

    private static void setLighting(FullbrightNightPolicy.LightingState next) {
        boolean wasNight = settings.alwaysNight;
        settings.fullbright = next.fullbright();
        settings.alwaysNight = next.alwaysNight();
        settings.forceBoth = next.forceBoth();
        settings.save();
        if (wasNight != next.alwaysNight()) {
            FullbrightNightRuntime.onAlwaysNightChanged(wasNight, next.alwaysNight(), Minecraft.getInstance().level != null);
        }
    }

    private void tick(Minecraft client) {
        autoLoadout.tick(client);
        if (settings.autoExperiments) autoExperiments.tick(client);
        autoFishing.tick(client);
        autoConversation.tick(client);
        long handle = client.getWindow().handle();
        boolean sprintDown = keyDown(handle, settings.autoSprintKey);
        boolean dashboardDown = settings.clickGui && keyDown(handle, settings.clickGuiKey);
        boolean sprintPressed = sprintDown && !sprintWasDown;
        boolean dashboardPressed = dashboardDown && !dashboardWasDown;
        sprintWasDown = sprintDown;
        dashboardWasDown = dashboardDown;
        if (!client.isWindowActive() || client.gui.overlay() != null) return;
        var screen = client.gui.screen();
        if (dashboardPressed) {
            if (screen == null) {
                if (client.player != null) RebuildClient.openDashboard(null);
                return;
            }
            if (screen instanceof DashboardScreen dashboard && !dashboard.isEditing()) {
                screen.onClose();
                return;
            }
        }
        if (sprintPressed && client.player != null && screen == null) {
            setAutoSprint(!settings.autoSprint);
        }
    }

    private static boolean keyDown(long handle, int key) {
        return key >= GLFW.GLFW_KEY_SPACE && key <= GLFW.GLFW_KEY_LAST
                && GLFW.glfwGetKey(handle, key) == GLFW.GLFW_PRESS;
    }

    private static int configurableKey(int key) {
        return loadoutKeyAssigned(key) || autoClickerKeyAssigned(key)
                ? GLFW.GLFW_KEY_UNKNOWN : key;
    }
}
