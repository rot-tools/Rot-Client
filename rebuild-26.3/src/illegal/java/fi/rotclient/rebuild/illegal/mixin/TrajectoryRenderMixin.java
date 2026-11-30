package fi.rotclient.rebuild.illegal.mixin;

import fi.rotclient.rebuild.illegal.IllegalEdition;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.gizmos.Gizmos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelRenderer.class)
abstract class TrajectoryRenderMixin {
    @Inject(method = "collectPerFrameRenderThreadGizmos", at = @At("RETURN"))
    private void rotclient$trajectories(CallbackInfoReturnable<Gizmos.TemporaryCollection> cir) {
        IllegalEdition.drawTrajectories();
        IllegalEdition.drawSlayerModules();
    }
}
