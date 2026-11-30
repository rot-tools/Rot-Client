package fi.rotclient.rebuild.illegal.mixin;
import fi.rotclient.rebuild.illegal.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.client.renderer.fog.FogRenderer.class)
abstract class OptimizerFogMixin {
 @Shadow @Final private static java.util.List<net.minecraft.client.renderer.fog.environment.FogEnvironment> FOG_ENVIRONMENTS;
 @Unique private boolean rot$ambient;
 @Inject(method="setupFog",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/fog/environment/FogEnvironment;setupFog(Lnet/minecraft/client/renderer/fog/FogData;Lnet/minecraft/client/Camera;Lnet/minecraft/client/multiplayer/ClientLevel;FLnet/minecraft/client/DeltaTracker;)V"))
 private void environment(CallbackInfoReturnable<net.minecraft.client.renderer.fog.FogData> ci,
 @com.llamalad7.mixinextras.sugar.Local net.minecraft.client.renderer.fog.environment.FogEnvironment environment) {
 rot$ambient = environment == FOG_ENVIRONMENTS.getLast();
 }
 @Inject(method="setupFog",at=@At("RETURN"))
 private void clear(CallbackInfoReturnable<net.minecraft.client.renderer.fog.FogData> ci) {
 if(RenderOptimizer.on() && IllegalEdition.renderOptions().fog && rot$ambient) {
 var d=ci.getReturnValue(); d.renderDistanceStart=Float.MAX_VALUE; d.renderDistanceEnd=Float.MAX_VALUE;
 d.environmentalStart=Float.MAX_VALUE; d.environmentalEnd=Float.MAX_VALUE;
 }
 }
 @com.llamalad7.mixinextras.injector.ModifyExpressionValue(method="getBuffer",at=@At(value="FIELD",target="Lnet/minecraft/client/renderer/fog/FogRenderer;fogEnabled:Z"))
 private boolean enabled(boolean value) { return value && !(RenderOptimizer.on() && IllegalEdition.renderOptions().fog && rot$ambient); }
}
