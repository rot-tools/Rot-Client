package fi.rotclient.rebuild.illegal.mixin;
import fi.rotclient.rebuild.illegal.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.client.multiplayer.ClientPacketListener.class)
abstract class OptimizerParticleMixin {
 @Inject(method="handleParticleEvent",at=@At(value="INVOKE",target="Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V",shift=At.Shift.AFTER),cancellable=true)
 private void hide(net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket packet,CallbackInfo ci) { if(RenderOptimizer.hideParticle(packet)) ci.cancel(); }
}
