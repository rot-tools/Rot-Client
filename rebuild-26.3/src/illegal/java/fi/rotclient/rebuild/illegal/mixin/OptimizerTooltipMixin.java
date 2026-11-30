package fi.rotclient.rebuild.illegal.mixin;
import fi.rotclient.rebuild.illegal.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen.class)
abstract class OptimizerTooltipMixin {
 @Shadow protected net.minecraft.world.inventory.Slot hoveredSlot;
 @Inject(method="extractTooltip",at=@At("HEAD"),cancellable=true)
 private void hide(CallbackInfo ci) {
 if(RenderOptimizer.on() && IllegalEdition.renderOptions().emptyTooltips && hoveredSlot != null
 && !((net.minecraft.client.gui.screens.Screen)(Object)this).getTitle().getString().startsWith("Ultrasequencer (")
 && hoveredSlot.getItem().getHoverName().getString().trim().isEmpty()) ci.cancel();
 }
}
