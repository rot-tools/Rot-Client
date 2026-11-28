package fi.rotclient.rebuild.illegal.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fi.rotclient.rebuild.illegal.IllegalEdition;
import net.minecraft.client.Camera;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Camera distance and collision hooks follow Ionic 0.0.3 CameraMixin. */
@Mixin(Camera.class)
abstract class CameraTweaksCameraMixin {
    @WrapOperation(method = "alignWithEntity", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getAttributeValue(Lnet/minecraft/core/Holder;)D"),
            require = 2)
    private double rotclient$distance(LivingEntity entity, Holder<Attribute> attribute, Operation<Double> original) {
        float distance = IllegalEdition.customCameraDistance();
        return distance > 0 && attribute.equals(Attributes.CAMERA_DISTANCE) ? distance : original.call(entity, attribute);
    }

    @Inject(method = "getMaxZoom", at = @At("HEAD"), cancellable = true)
    private void rotclient$cameraClip(float distance, CallbackInfoReturnable<Float> ci) {
        if (IllegalEdition.cameraClipEnabled()) ci.setReturnValue(distance);
    }
}
