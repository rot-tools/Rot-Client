package fi.rotclient.rebuild.illegal.mixin;

import fi.rotclient.rebuild.illegal.IllegalEdition;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
abstract class ExperimentPacketMixin {
    @Inject(method = "handleContainerSetSlot", at = @At("TAIL"))
    private void rotclient$experimentSlot(ClientboundContainerSetSlotPacket packet, CallbackInfo ci) {
        IllegalEdition.observeExperimentPacket(packet.getContainerId(), packet.getSlot());
    }

    @Inject(method = "handleContainerContent", at = @At("TAIL"))
    private void rotclient$experimentBoard(ClientboundContainerSetContentPacket packet, CallbackInfo ci) {
        IllegalEdition.observeExperimentPacket(packet.containerId(), -1);
    }
}
