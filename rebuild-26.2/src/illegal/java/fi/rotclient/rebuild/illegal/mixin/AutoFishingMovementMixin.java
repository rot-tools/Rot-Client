package fi.rotclient.rebuild.illegal.mixin;

import fi.rotclient.rebuild.illegal.IllegalEdition;
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(KeyboardInput.class)
abstract class AutoFishingMovementMixin {
    @ModifyArg(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Input;<init>(ZZZZZZZ)V"), index = 2)
    private boolean rotclient$fishingLeft(boolean held) {
        return held || IllegalEdition.fishingMovement() < 0;
    }

    @ModifyArg(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Input;<init>(ZZZZZZZ)V"), index = 3)
    private boolean rotclient$fishingRight(boolean held) {
        return held || IllegalEdition.fishingMovement() > 0;
    }
}
