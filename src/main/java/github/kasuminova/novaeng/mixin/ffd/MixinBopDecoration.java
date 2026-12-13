package github.kasuminova.novaeng.mixin.ffd;

import biomesoplenty.api.generation.GeneratorStage;
import biomesoplenty.common.handler.decoration.DecorateBiomeEventHandler;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import xy177.farmersfuturedelight.core.FFDHeightHooks;

import java.util.Random;

@Mixin(value = DecorateBiomeEventHandler.class, remap = false)
public abstract class MixinBopDecoration {
    @WrapMethod(method = "runGeneratorStage", require = 1)
    private static boolean nova$decorate(World world, Random random, BlockPos pos, GeneratorStage stage, Operation<Boolean> original) {
        try (var scope = FFDHeightHooks.isExtended(world) ? FFDHeightHooks.enterExtendedWorldgenHeight() : null) {
            return original.call(world, random, pos, stage);
        }
    }
}
