package fi.rotclient.rebuild.illegal.mixin;
import fi.rotclient.rebuild.illegal.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.client.renderer.GameRenderer.class)
abstract class OptimizerNauseaMixin {
 @com.llamalad7.mixinextras.injector.ModifyExpressionValue(method="renderLevel",at={
 @At(value="FIELD",target="Lnet/minecraft/client/player/LocalPlayer;oPortalEffectIntensity:F"),
 @At(value="FIELD",target="Lnet/minecraft/client/player/LocalPlayer;portalEffectIntensity:F"),
 @At(value="INVOKE",target="Lnet/minecraft/client/player/LocalPlayer;getEffectBlendFactor(Lnet/minecraft/core/Holder;F)F")})
 private float hide(float value) { return RenderOptimizer.shouldHideNausea() ? 0 : value; }
}
