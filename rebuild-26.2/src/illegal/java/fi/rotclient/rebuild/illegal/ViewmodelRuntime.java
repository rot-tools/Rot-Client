package fi.rotclient.rebuild.illegal;

import com.mojang.blaze3d.vertex.PoseStack;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * First-person viewmodel transforms (bounded offset, scale, and rotation).
 */
public final class ViewmodelRuntime {
    private ViewmodelRuntime() {
    }

    public static boolean skipEquipAnimation() {
        ViewmodelSettings extras = IllegalEdition.viewmodelSettings();
        return extras.enabled && extras.noEquip;
    }

    public static void applyArmOffset(PoseStack matrices, InteractionHand hand, ItemStack item) {
        ViewmodelSettings extras = IllegalEdition.viewmodelSettings();
        if (!extras.enabled || matrices == null) {
            return;
        }
        if (item == null || item.isEmpty()) {
            return;
        }
        double x = extras.offsetX;
        if (hand == InteractionHand.OFF_HAND) {
            x = -x;
        }
        matrices.translate(x, extras.offsetY, extras.offsetZ);
    }

    public static void applyItemPose(PoseStack matrices) {
        ViewmodelSettings extras = IllegalEdition.viewmodelSettings();
        if (!extras.enabled || matrices == null) {
            return;
        }
        if (extras.rotX != 0) matrices.mulPose(Axis.XP.rotationDegrees((float) extras.rotX));
        if (extras.rotY != 0) matrices.mulPose(Axis.YP.rotationDegrees((float) extras.rotY));
        if (extras.rotZ != 0) matrices.mulPose(Axis.ZP.rotationDegrees((float) extras.rotZ));
        if (extras.scaleX != 1 || extras.scaleY != 1 || extras.scaleZ != 1) {
            matrices.scale((float) extras.scaleX, (float) extras.scaleY, (float) extras.scaleZ);
        }
    }

    /**
     * Rotation and scale for the bare first-person arm, only applied when
     * "apply to hand" is on.
     */
    public static void applyHandPose(PoseStack matrices) {
        ViewmodelSettings extras = IllegalEdition.viewmodelSettings();
        if (!extras.enabled || !extras.applyToHand) {
            return;
        }
        applyItemPose(matrices);
    }

    public static void applyHandOffset(PoseStack matrices, HumanoidArm arm) {
        ViewmodelSettings extras = IllegalEdition.viewmodelSettings();
        if (!extras.enabled || !extras.applyToHand || matrices == null) {
            return;
        }
        double x = extras.offsetX;
        if (arm == HumanoidArm.LEFT) {
            x = -x;
        }
        matrices.translate(x, extras.offsetY, extras.offsetZ);
    }

    public static void applySwingTranslate(PoseStack matrices, float x, float y, float z, Operation<Void> original) {
        ViewmodelSettings extras = IllegalEdition.viewmodelSettings();
        if (extras.enabled) {
            original.call(matrices,
                    x * (float) extras.swingX,
                    y * (float) extras.swingY,
                    z * (float) extras.swingZ);
            return;
        }
        original.call(matrices, x, y, z);
    }

    /**
     * True when the local player's swing duration must ignore Haste and Mining Fatigue.
     */
    public static boolean ignoreSwingEffects(LivingEntity entity) {
        ViewmodelSettings extras = IllegalEdition.viewmodelSettings();
        return extras.enabled && extras.noHaste && isLocalPlayer(entity);
    }

    public static int swingDuration(LivingEntity entity, int vanilla) {
        ViewmodelSettings extras = IllegalEdition.viewmodelSettings();
        if (!extras.enabled || !isLocalPlayer(entity)) {
            return vanilla;
        }
        return ViewmodelPolicy.swingDuration(
                vanilla,
                extras.noBowSwing,
                entity.isHolding(Items.BOW),
                extras.swingSpeed);
    }

    public static int swingRestartThresholdInput(LivingEntity entity, int vanillaDuration) {
        ViewmodelSettings settings = IllegalEdition.viewmodelSettings();
        return settings.enabled && settings.noSwingReset && isLocalPlayer(entity)
                ? vanillaDuration * 2 : vanillaDuration;
    }

    private static boolean isLocalPlayer(LivingEntity entity) {
        Minecraft client = Minecraft.getInstance();
        return entity != null
                && client != null
                && client.player != null
                && entity == client.player;
    }
}
