package fi.rotclient.rebuild.illegal.mixin;
import fi.rotclient.rebuild.illegal.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.client.renderer.extract.LevelExtractor.class)
abstract class OptimizerEntityMixin {
 @Inject(method="isEntityVisible",at=@At("HEAD"),cancellable=true)
 private void hide(net.minecraft.world.entity.Entity entity, net.minecraft.client.renderer.culling.Frustum f,double x,double y,double z, float partialTick, long time, CallbackInfoReturnable<Boolean> ci) {
 if(RenderOptimizer.hideEntity(entity)) ci.setReturnValue(false);
 }
}
