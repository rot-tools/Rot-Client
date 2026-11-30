package fi.rotclient.rebuild.illegal.mixin;
import fi.rotclient.rebuild.illegal.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.client.renderer.entity.EntityRenderer.class)
abstract class OptimizerEntityFireMixin {
 @com.llamalad7.mixinextras.injector.ModifyExpressionValue(method="extractRenderState",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/Entity;displayFireAnimation()Z"))
 private boolean hide(boolean original) { return original && !(RenderOptimizer.on() && IllegalEdition.renderOptions().entityFire); }
}
