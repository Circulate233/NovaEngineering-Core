package github.kasuminova.novaeng.mixin.ffd;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.world.worldgen.SlimeIslandGenerator;
import xy177.farmersfuturedelight.core.FFDHeightHooks;

@Mixin(value = SlimeIslandGenerator.class, remap = false)
public abstract class MixinSlimeIsland {
    @Inject(method = "generateIsland", at = @At("HEAD"), cancellable = true, require = 1)
    private void nova$checkCanopy(CallbackInfo ci, @Local(argsOnly = true) World world,
                                  @Local(argsOnly = true, ordinal = 2) int surface) {
        // The tallest island tree starts one above the surface and grows up to eight blocks.
        if (FFDHeightHooks.isExtended(world) && surface + 9 >= FFDHeightHooks.maxYExclusive(world)) ci.cancel();
    }
}
