package fi.rotclient.rebuild.illegal.mixin;

import fi.rotclient.rebuild.illegal.IllegalEdition;
import net.minecraft.client.CameraType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Perspective cycling follows Ionic 0.0.3 CameraTypeMixin. */
@Mixin(CameraType.class)
abstract class CameraTweaksTypeMixin {
    @Inject(method = "cycle", at = @At("HEAD"), cancellable = true)
    private void rotclient$skipFront(CallbackInfoReturnable<CameraType> ci) {
        if (IllegalEdition.skipFrontCamera()) {
            ci.setReturnValue((Object) this == CameraType.FIRST_PERSON
                    ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON);
        }
    }
}
