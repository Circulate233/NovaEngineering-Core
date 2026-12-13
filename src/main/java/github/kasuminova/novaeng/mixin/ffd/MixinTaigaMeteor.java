package github.kasuminova.novaeng.mixin.ffd;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.sosnitzka.taiga.util.Generator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xy177.farmersfuturedelight.core.FFDHeightHooks;

@Mixin(value = Generator.class, remap = false)
public abstract class MixinTaigaMeteor {
    // The original downward search cannot reach terrain above the initial sampling range.
    @ModifyExpressionValue(method = "generateMeteor", at = @At(value = "NEW",
        target = "(III)Lnet/minecraft/util/math/BlockPos;", ordinal = 0), require = 1)
    private static BlockPos nova$meteorStart(BlockPos origin, @Local(argsOnly = true) World world,
                                             @Local(argsOnly = true, ordinal = 5) int maxY) {
        if (!FFDHeightHooks.isExtended(world)) return origin;
        int surface = world.getHeight(origin.getX(), origin.getZ());
        return surface > maxY ? new BlockPos(origin.getX(), surface, origin.getZ()) : origin;
    }
}
