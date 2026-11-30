package fi.rotclient.rebuild.illegal;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

final class IllegalSettings {
    private static final Logger LOGGER = LoggerFactory.getLogger("rotclient-illegal-options");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path DIRECTORY = FabricLoader.getInstance().getConfigDir().resolve("rotclientillegal");
    private static final Path FILE = DIRECTORY.resolve("modules.json");

    SlayerModuleSettings slayerModules = new SlayerModuleSettings();
    boolean animationFix;
    boolean animationFixSkyblockOnly;
    boolean fullbright;
    boolean alwaysNight;
    boolean forceBoth;
    boolean autoCommands;
    boolean autoSprint;
    boolean clickGui;
    volatile boolean rewardClaim;
    boolean legacyTextures;
    boolean autoExperiments;
    boolean experimentSuperpairs = true;
    boolean experimentAutoClose = true;
    boolean experimentMaxXp;
    int experimentDelayMs = 200;
    int experimentDelayVarietyMs = 50;
    int experimentSerums;
    volatile BlackGlassSettings blackGlass = BlackGlassSettings.OFF;
    int autoSprintKey = GLFW.GLFW_KEY_UNKNOWN;
    int clickGuiKey = GLFW.GLFW_KEY_UNKNOWN;
    AutoLoadoutSettings autoLoadout = new AutoLoadoutSettings();
    AutoClickerSettings autoClicker = new AutoClickerSettings();
    AutoHealingSettings autoHealing = new AutoHealingSettings();
    AutoFishingSettings autoFishing = new AutoFishingSettings();
    boolean autoConversation;
    boolean autoHarp;
    TrajectorySettings trajectories = new TrajectorySettings();
    CameraTweaksSettings cameraTweaks = new CameraTweaksSettings();
    ViewmodelSettings viewmodel = new ViewmodelSettings();
    RenderOptimizerSettings renderOptimizer = new RenderOptimizerSettings();
    boolean conversationMulti = true;
    boolean conversationGreen = true;
    int conversationDelay = 4;

    static IllegalSettings load() {
        if (Files.isRegularFile(FILE)) {
            try (var input = Files.newBufferedReader(FILE)) {
                IllegalSettings restored = GSON.fromJson(input, IllegalSettings.class);
                if (restored != null) {
                    if (restored.autoLoadout == null) restored.autoLoadout = new AutoLoadoutSettings();
                    restored.autoLoadout.normalize();
                    if (restored.autoClicker == null) restored.autoClicker = new AutoClickerSettings();
                    restored.autoClicker.normalize();
                    if (restored.autoHealing == null) restored.autoHealing = new AutoHealingSettings();
                    restored.autoHealing.normalize();
                    if (restored.autoFishing == null) restored.autoFishing = new AutoFishingSettings();
                    restored.autoFishing.normalize();
                    restored.conversationDelay = Math.clamp(restored.conversationDelay, 0, 40);
                    if (restored.trajectories == null) restored.trajectories = new TrajectorySettings();
                    restored.trajectories.normalize();
                    if (restored.cameraTweaks == null) restored.cameraTweaks = new CameraTweaksSettings();
                    restored.cameraTweaks.normalize();
                    if (restored.viewmodel == null) restored.viewmodel = new ViewmodelSettings();
                    restored.viewmodel.normalize();
                    if(restored.slayerModules==null) restored.slayerModules=new SlayerModuleSettings();
                    restored.slayerModules.normalize();
                    if (restored.renderOptimizer == null) restored.renderOptimizer = new RenderOptimizerSettings();
                    if (restored.renderOptimizer.vignetteMode == null) restored.renderOptimizer.vignetteMode = RenderOptimizerSettings.VignetteMode.NONE;
                    if (restored.blackGlass == null) restored.blackGlass = BlackGlassSettings.OFF;
                    restored.experimentDelayMs = AutoExperimentsPolicy.clampClickDelay(restored.experimentDelayMs);
                    restored.experimentDelayVarietyMs = AutoExperimentsPolicy.clampDelayVariety(restored.experimentDelayVarietyMs);
                    restored.experimentSerums = AutoExperimentsPolicy.clampSerumCount(restored.experimentSerums);
                    return restored;
                }
            } catch (IOException | RuntimeException error) {
                LOGGER.warn("Could not read {}", FILE, error);
            }
        }
        return new IllegalSettings();
    }

    void save() {
        try {
            Files.createDirectories(DIRECTORY);
            Path temporary = Files.createTempFile(DIRECTORY, "modules-", ".tmp");
            try {
                Files.writeString(temporary, GSON.toJson(this) + System.lineSeparator());
                try {
                    Files.move(temporary, FILE, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException unsupported) {
                    Files.move(temporary, FILE, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temporary);
            }
        } catch (IOException error) {
            LOGGER.warn("Could not save {}", FILE, error);
        }
    }
}
