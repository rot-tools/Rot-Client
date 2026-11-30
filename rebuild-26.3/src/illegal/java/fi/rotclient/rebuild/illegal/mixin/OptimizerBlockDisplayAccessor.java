package fi.rotclient.rebuild.illegal.mixin;
import fi.rotclient.rebuild.illegal.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(net.minecraft.world.entity.Display.BlockDisplay.class)
public interface OptimizerBlockDisplayAccessor {
 @org.spongepowered.asm.mixin.gen.Invoker("getBlockState")
 net.minecraft.world.level.block.state.BlockState rot$getBlockState();
}
