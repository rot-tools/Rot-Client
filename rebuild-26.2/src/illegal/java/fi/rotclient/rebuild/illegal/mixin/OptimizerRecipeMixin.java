package fi.rotclient.rebuild.illegal.mixin;
import fi.rotclient.rebuild.illegal.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen.class)
abstract class OptimizerRecipeMixin {
 @Inject(method="initButton",at=@At("HEAD"),cancellable=true)
 private void hide(CallbackInfo ci) { if(RenderOptimizer.on() && IllegalEdition.renderOptions().recipeBook) ci.cancel(); }
}
