package fi.rotclient.rebuild.illegal.mixin;

import fi.rotclient.rebuild.illegal.IllegalEdition;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
abstract class ExperimentScreenMixin {
    @Shadow protected Slot hoveredSlot;

    @Inject(method = "extractSlot", at = @At("HEAD"), cancellable = true)
    private void rotclient$rememberedCard(GuiGraphicsExtractor graphics, Slot slot, int mx, int my, CallbackInfo ci) {
        if (IllegalEdition.drawExperimentCard((AbstractContainerScreen<?>) (Object) this, graphics, slot)) ci.cancel();
    }

    @Inject(method = "extractTooltip", at = @At("HEAD"), cancellable = true)
    private void rotclient$rememberedTooltip(GuiGraphicsExtractor graphics, int mx, int my, CallbackInfo ci) {
        if (IllegalEdition.drawExperimentTooltip((AbstractContainerScreen<?>) (Object) this,
                graphics, hoveredSlot, mx, my)) ci.cancel();
    }

    // Both mouse and keyboard slot actions reach the packed-button overload.
    @Inject(method = "slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ContainerInput;)V",
            at = @At("HEAD"), cancellable = true)
    private void rotclient$sequenceClick(Slot slot, int slotId, int button, ContainerInput input, CallbackInfo ci) {
        if (IllegalEdition.blockExperimentClick((AbstractContainerScreen<?>) (Object) this, slotId)) ci.cancel();
    }
}
