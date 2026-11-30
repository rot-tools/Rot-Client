package fi.rotclient.rebuild.illegal;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;

/** Behaviour port of Ionic 0.0.3 AutoFish. Source reference: AutoFish.kt and AutoFishSwapAction.kt. */
final class AutoFishing {
    private enum Stage { IDLE, PULL, RECAST, ABILITY, RESTORE }
    private static final int RECAST_CHECK_TICKS = 300;
    private static final int NO_SLOT = -1;
    private final AutoFishingSettings settings;
    private Set<String> catchMessages;
    private LocalPlayer owner;
    private FishingHook lastPulled;
    private FishingHook pendingHook;
    private Stage stage = Stage.IDLE;
    private long tick, due, nextCheck, nextMove, recastDeadline;
    private int rodSlot = NO_SLOT, abilitySlot = NO_SLOT, remaining, moveDirection, movePhase, moveDuration;
    private long moveDue;
    private long rotationStart;
    private float startYaw, startPitch, targetYaw, targetPitch, savedYaw, savedPitch;
    private boolean rotating;
    private AutoFishingSettings.Ability selectedAbility;

    AutoFishing(AutoFishingSettings settings) {
        this.settings = settings;
    }

    void register() {
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay && settings.enabled && settings.useAbility) onCatch(message.getString().strip());
        });
    }

    void observeMarker(int entityId) {
        Minecraft client = Minecraft.getInstance();
        if (!settings.enabled || !settings.pull || !client.isSameThread() || !ready(client)
                || owner != client.player || stage != Stage.IDLE || !isRod(client.player.getMainHandItem())) return;
        FishingHook hook = ownedHook(client.player);
        if (hook == null || hook == lastPulled || !(client.level.getEntity(entityId) instanceof ArmorStand stand)
                || stand.getCustomName() == null || !"!!!".equals(stand.getCustomName().getString().strip())
                || stand.distanceToSqr(hook) > 4) return;
        rodSlot = client.player.getInventory().getSelectedSlot();
        pendingHook = hook;
        schedule(Stage.PULL, settings.pullDelay + variety(settings.pullVariance));
    }

    void tick(Minecraft client) {
        if (!settings.enabled || !ready(client)) {
            if (owner != null) reset(client);
            return;
        }
        LocalPlayer player = client.player;
        if (owner != player) {
            reset(client);
            owner = player;
        }
        tick++;
        if (rotating) updateRotation(player);
        FishingHook hook = ownedHook(player);
        if (lastPulled != null && hook != lastPulled) lastPulled = null;
        var inventory = player.getInventory();
        int slot = inventory.getSelectedSlot();
        if (stage != Stage.IDLE && slot != (abilitySlot == NO_SLOT ? rodSlot : abilitySlot)) cancel(player, false);
        boolean actionDue = stage != Stage.IDLE && tick >= due;
        if (actionDue) {
            switch (stage) {
                case PULL -> {
                    if (!settings.pull || hook == null || hook != pendingHook || !isRod(player.getMainHandItem())) {
                        cancel(player, false);
                        break;
                    }
                    lastPulled = hook;
                    pendingHook = null;
                    use(client);
                    if (settings.recast) scheduleRecast(0);
                    else stage = Stage.IDLE;
                }
                case RECAST -> {
                    if (settings.recast && hook != null && hook == lastPulled && tick < recastDeadline) break;
                    stage = Stage.IDLE;
                    if (settings.recast && hook == null && isRod(player.getMainHandItem())) use(client);
                }
                case ABILITY -> {
                    if (!settings.useAbility || selectedAbility != settings.ability
                            || !selectedAbility.name().equals(itemId(player.getMainHandItem()))) {
                        cancel(player, true);
                        break;
                    }
                    use(client);
                    remaining--;
                    schedule(remaining > 0 ? Stage.ABILITY : Stage.RESTORE, random(2, 5));
                }
                case RESTORE -> {
                    inventory.setSelectedSlot(rodSlot);
                    abilitySlot = NO_SLOT;
                    if (selectedAbility == AutoFishingSettings.Ability.HYPERION) {
                        rotate(player, savedYaw + spread(), Math.clamp(savedPitch + spread(), -90f, 90f));
                    }
                    if (settings.recast) scheduleRecast(settings.abilityRecastDelay);
                    else stage = Stage.IDLE;
                }
                default -> { }
            }
        }
        if (tick >= nextCheck) {
            nextCheck = tick + RECAST_CHECK_TICKS;
            if (!actionDue && stage == Stage.IDLE && settings.recast && settings.recastCheck && hook == null
                    && isRod(player.getMainHandItem()) && seesFluid(player)) use(client);
        }
        updateMovement(player);
    }

    private void onCatch(String message) {
        Minecraft client = Minecraft.getInstance();
        if (!ready(client) || owner != client.player || abilitySlot != NO_SLOT
                || !isRod(client.player.getMainHandItem()) || !messages().contains(message)) return;
        var player = client.player;
        var inventory = player.getInventory();
        for (int slot = 0; slot < 9; slot++) {
            if (!settings.ability.name().equals(itemId(inventory.getItem(slot)))) continue;
            rodSlot = inventory.getSelectedSlot();
            abilitySlot = slot;
            selectedAbility = settings.ability;
            remaining = settings.abilityClicks;
            savedYaw = player.getYRot();
            savedPitch = player.getXRot();
            inventory.setSelectedSlot(slot);
            boolean rotate = selectedAbility == AutoFishingSettings.Ability.HYPERION;
            if (rotate) rotate(player, savedYaw, 90f);
            schedule(Stage.ABILITY, rotate ? 3 : random(2, 4));
            return;
        }
    }

    private void updateMovement(LocalPlayer player) {
        if (!settings.frozenBlaze || !isRod(player.getMainHandItem())
                || !"FROZEN_BLAZE_HELMET".equals(itemId(player.getItemBySlot(EquipmentSlot.HEAD)))) {
            moveDirection = movePhase = 0;
            nextMove = tick + settings.moveEverySeconds * 20L;
            return;
        }
        if (movePhase == 0 && tick >= nextMove) {
            moveDirection = ThreadLocalRandom.current().nextBoolean() ? -1 : 1;
            movePhase = 1;
            moveDue = tick + random(1, 3);
            moveDuration = random(1, 3);
            nextMove = tick + settings.moveEverySeconds * 20L;
        } else if (movePhase != 0 && tick >= moveDue) {
            movePhase++;
            if (movePhase == 4) moveDirection = movePhase = 0;
            else moveDue = tick + moveDuration;
        }
    }

    int movement() {
        if (!settings.enabled || !settings.frozenBlaze || !ready(Minecraft.getInstance())) return 0;
        return movePhase == 2 ? moveDirection : movePhase == 3 ? -moveDirection : 0;
    }

    private void rotate(LocalPlayer player, float yaw, float pitch) {
        startYaw = player.getYRot();
        startPitch = player.getXRot();
        targetYaw = yaw;
        targetPitch = pitch;
        rotationStart = tick;
        rotating = true;
    }

    private void updateRotation(LocalPlayer player) {
        float progress = Math.min(1f, (tick - rotationStart) / 3f);
        player.setYRot(startYaw + (targetYaw - startYaw) * progress);
        player.setXRot(startPitch + (targetPitch - startPitch) * progress);
        rotating = progress < 1;
    }

    private float spread() {
        return (ThreadLocalRandom.current().nextFloat() * 2 - 1) * settings.lookVariation;
    }

    private void schedule(Stage next, int delay) {
        stage = next;
        due = tick + delay;
    }

    private void scheduleRecast(int extraDelay) {
        schedule(Stage.RECAST, extraDelay + 2 + settings.recastDelay + variety(settings.recastVariance));
        recastDeadline = due + 20;
    }

    void reset(Minecraft client) {
        if (owner != null && owner == client.player) cancel(owner, true);
        owner = null;
        lastPulled = null;
        pendingHook = null;
        stage = Stage.IDLE;
        rotating = false;
        abilitySlot = rodSlot = NO_SLOT;
        moveDirection = movePhase = 0;
        nextMove = tick + settings.moveEverySeconds * 20L;
        nextCheck = tick + RECAST_CHECK_TICKS;
    }

    private void cancel(LocalPlayer player, boolean restore) {
        if (restore && abilitySlot != NO_SLOT && player.getInventory().getSelectedSlot() == abilitySlot) {
            player.getInventory().setSelectedSlot(rodSlot);
            if (selectedAbility == AutoFishingSettings.Ability.HYPERION) {
                player.setYRot(savedYaw);
                player.setXRot(savedPitch);
            }
        }
        rotating = false;
        abilitySlot = rodSlot = NO_SLOT;
        pendingHook = null;
        stage = Stage.IDLE;
    }

    private static boolean ready(Minecraft client) {
        return client.player != null && client.player.isAlive() && client.level != null && client.gameMode != null
                && client.gui.screen() == null && client.gui.overlay() == null && client.isWindowActive();
    }

    private static FishingHook ownedHook(LocalPlayer player) {
        FishingHook hook = player.fishing;
        return hook != null && hook.isAlive() && hook.getOwner() == player ? hook : null;
    }

    private static void use(Minecraft client) {
        var result = client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
        if (result instanceof net.minecraft.world.InteractionResult.Success success
                && success.swingSource() == net.minecraft.world.InteractionResult.SwingSource.PREDICTED) {
            client.player.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
        }
    }

    private static boolean seesFluid(LocalPlayer player) {
        if (player.isEyeInFluid(FluidTags.WATER) || player.isEyeInFluid(FluidTags.LAVA)) return true;
        var eye = player.getEyePosition();
        var level = player.level();
        var hit = level.clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(20)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, player));
        return hit.getType() == HitResult.Type.BLOCK && !level.getFluidState(hit.getBlockPos()).isEmpty();
    }

    private static boolean isRod(ItemStack stack) {
        if (!stack.is(Items.FISHING_ROD)) return false;
        String id = itemId(stack);
        return !id.isEmpty() && !"SOUL_WHIP".equals(id) && !"FLAMING_FLAY".equals(id);
    }

    private static String itemId(ItemStack stack) {
        var data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return "";
        var tag = data.copyTag();
        return tag.getString("id").filter(id -> !id.isBlank())
                .or(() -> tag.getCompound("ExtraAttributes").flatMap(extra -> extra.getString("id"))).orElse("");
    }

    private Set<String> messages() {
        if (catchMessages == null) {
            try (var input = AutoFishing.class.getResourceAsStream("/assets/rotclient_rebuild/data/ionic-fishing-messages.txt")) {
                catchMessages = input == null ? Set.of() : Set.copyOf(Arrays.asList(
                        new String(input.readAllBytes(), StandardCharsets.UTF_8).split("\\R")));
            } catch (IOException ignored) {
                catchMessages = Set.of();
            }
        }
        return catchMessages;
    }

    private static int variety(int max) { return random(0, max); }
    private static int random(int min, int max) { return ThreadLocalRandom.current().nextInt(min, max + 1); }
}
