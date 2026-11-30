package fi.rotclient.rebuild.illegal.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fi.rotclient.rebuild.illegal.IllegalEdition;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Keeps the local player's predicted pose from being replayed by server metadata.
 * Behavior verified against NoFrills 0.4.17 AnimationFix and the existing Rot Client+ hook.
 * A filtered copy preserves the received packet for other listeners.
 */
@Mixin(ClientPacketListener.class)
abstract class AnimationFixPacketMixin {
    @WrapOperation(method = "handleSetEntityData", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/network/syncher/SynchedEntityData;assignValues(Ljava/util/List;)V"))
    private void rotclient$filterLocalPose(SynchedEntityData tracker,
            List<SynchedEntityData.DataValue<?>> entries, Operation<Void> original,
            ClientboundSetEntityDataPacket packet) {
        var player = Minecraft.getInstance().player;
        if (player == null || packet.id() != player.getId() || !IllegalEdition.animationFixActive()) {
            original.call(tracker, entries);
            return;
        }
        List<SynchedEntityData.DataValue<?>> filtered = null;
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).serializer() == EntityDataSerializers.POSE) {
                filtered = new ArrayList<>(entries);
                filtered.remove(i);
                break;
            }
        }
        original.call(tracker, filtered == null ? entries : filtered);
    }
}
