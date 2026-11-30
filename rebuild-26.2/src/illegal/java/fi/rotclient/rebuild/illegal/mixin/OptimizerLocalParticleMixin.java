package fi.rotclient.rebuild.illegal.mixin;
import fi.rotclient.rebuild.illegal.*;
import net.minecraft.core.particles.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(net.minecraft.client.particle.ParticleEngine.class)
abstract class OptimizerLocalParticleMixin {
 @Inject(method="createParticle",at=@At("HEAD"),cancellable=true)
 private void hide(ParticleOptions options,double x,double y,double z,double dx,double dy,double dz,CallbackInfoReturnable<net.minecraft.client.particle.Particle> ci) {
 if (!RenderOptimizer.on() || !IllegalEdition.renderOptions().explosions) return;
 var type=options.getType();
 if(type==ParticleTypes.EXPLOSION || type==ParticleTypes.EXPLOSION_EMITTER || type==ParticleTypes.GUST || type==ParticleTypes.GUST_EMITTER_LARGE) ci.setReturnValue(null);
 }
}
