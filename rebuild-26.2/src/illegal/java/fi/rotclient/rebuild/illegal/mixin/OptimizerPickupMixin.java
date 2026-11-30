package fi.rotclient.rebuild.illegal.mixin;
import fi.rotclient.rebuild.illegal.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.client.particle.*;
@Mixin(net.minecraft.client.multiplayer.ClientPacketListener.class)
abstract class OptimizerPickupMixin {
 @WrapOperation(method="handleTakeItemEntity",at=@At(value="INVOKE",target="Lnet/minecraft/client/particle/ParticleEngine;add(Lnet/minecraft/client/particle/Particle;)V"))
 private void hide(ParticleEngine engine,Particle particle,Operation<Void> original,@Local(ordinal=0) Entity entity) {
 if (!(RenderOptimizer.on() && IllegalEdition.renderOptions().expOrbs && entity instanceof ExperienceOrb)) original.call(engine,particle);
 }
}
