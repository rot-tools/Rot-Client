package fi.rotclient.rebuild.illegal.mixin;

import fi.rotclient.rebuild.illegal.IllegalEdition;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
abstract class AutoFishingPacketMixin {
    @Inject(method = "handleSetEntityData", at = @At("TAIL"))
    private void rotclient$fishingBite(ClientboundSetEntityDataPacket packet, CallbackInfo ci) {
        IllegalEdition.observeFishingMarker(packet.id());
    }
}
