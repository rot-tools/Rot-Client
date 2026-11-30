package fi.rotclient.rebuild.illegal.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fi.rotclient.rebuild.illegal.ViewmodelRuntime;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
abstract class ViewmodelSwingMixin {
    @ModifyExpressionValue(
            method = "getModifiedSwingDuration",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/effect/MobEffectUtil;hasDigSpeed(Lnet/minecraft/world/entity/LivingEntity;)Z"))
    private boolean rotclient$ignoreHaste(boolean original) {
        return ViewmodelRuntime.ignoreSwingEffects((LivingEntity) (Object) this) ? false : original;
    }

    @ModifyExpressionValue(
            method = "getModifiedSwingDuration",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/core/Holder;)Z"))
    private boolean rotclient$ignoreMiningFatigue(boolean original) {
        return ViewmodelRuntime.ignoreSwingEffects((LivingEntity) (Object) this) ? false : original;
    }

    @ModifyReturnValue(method = "getModifiedSwingDuration", at = @At("RETURN"))
    private int rotclient$swingDuration(int original) {
        return ViewmodelRuntime.swingDuration((LivingEntity) (Object) this, original);
    }
    @org.spongepowered.asm.mixin.injection.Inject(
            method = "swing", at = @At("HEAD"), cancellable = true)
    private void rot$keepSwing(net.minecraft.world.InteractionHand hand,
            net.minecraft.world.item.component.SwingAnimation animation, boolean sendToSelf,
            org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> ci) {
        if (ViewmodelRuntime.preventSwingRestart((LivingEntity) (Object) this)) ci.setReturnValue(false);
    }
}
