package fi.rotclient.rebuild.illegal.mixin;
import fi.rotclient.rebuild.illegal.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.client.renderer.ScreenEffectRenderer.class)
abstract class OptimizerFireMixin {
 @Inject(method="submitFire",at=@At("HEAD"),cancellable=true)
 private static void hide(CallbackInfo ci) { if(RenderOptimizer.on() && IllegalEdition.renderOptions().fireOverlay) ci.cancel(); }
}
