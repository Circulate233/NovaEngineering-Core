package github.kasuminova.novaeng.mixin.ffd;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import techguns.util.BlockUtils;
import xy177.farmersfuturedelight.core.FFDHeightHooks;

@Mixin(value = BlockUtils.class, remap = false)
public abstract class MixinTechgunsSurface {
    @ModifyConstant(method = "getValidSpawnYArea", constant = @Constant(intValue = 255), require = 1)
    private static int nova$minimumStart(int original, @Local(argsOnly = true) World world) {
        return FFDHeightHooks.maxYExclusive(world) - 1;
    }
}
