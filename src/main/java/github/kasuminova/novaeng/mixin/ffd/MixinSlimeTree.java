package github.kasuminova.novaeng.mixin.ffd;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import slimeknights.tconstruct.world.worldgen.SlimeTreeGenerator;
import xy177.farmersfuturedelight.core.FFDHeightHooks;

@Mixin(value = SlimeTreeGenerator.class, remap = false)
public abstract class MixinSlimeTree {
    @ModifyConstant(method = "generateTree", constant = @Constant(intValue = 256), require = 1)
    private int nova$treeLimit(int original, @Local(argsOnly = true) World world) {
        return FFDHeightHooks.maxYExclusive(world);
    }
}
