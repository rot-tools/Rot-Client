package fi.rotclient.rebuild.illegal.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import fi.rotclient.rebuild.illegal.RenderOptimizer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
abstract class OptimizerHudMixin {
    @Inject(method = "extractConfusionOverlay", at = @At("HEAD"), cancellable = true)
    private void rotclient$hideNausea(GuiGraphicsExtractor graphics, float strength, CallbackInfo ci) {
        if (RenderOptimizer.shouldHideNausea()) {
            ci.cancel();
        }
    }

    @Inject(
            method = "extractVignette",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIII)V"),
            cancellable = true)
    private void rotclient$hideVignette(
            GuiGraphicsExtractor graphics,
            Entity entity,
            CallbackInfo ci,
            @Local(ordinal = 0) float borderWarningStrength) {
        if (RenderOptimizer.shouldHideVignette(borderWarningStrength > 0.0F)) {
            ci.cancel();
        }
    }
}
