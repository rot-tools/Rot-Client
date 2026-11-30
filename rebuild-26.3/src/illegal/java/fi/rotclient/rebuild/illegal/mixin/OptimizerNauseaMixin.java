package fi.rotclient.rebuild.illegal.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import fi.rotclient.rebuild.illegal.RenderOptimizer;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GameRenderer.class)
abstract class OptimizerNauseaMixin {
    @ModifyExpressionValue(method = "renderLevel", at = {
            @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/state/level/PlayerRenderState;portalEffectIntensity:F"),
            @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/state/level/PlayerRenderState;nauseaEffectIntensity:F")
    })
    private float rot$hideDistortion(float original) {
        return RenderOptimizer.shouldHideNausea() ? 0.0F : original;
    }
}
