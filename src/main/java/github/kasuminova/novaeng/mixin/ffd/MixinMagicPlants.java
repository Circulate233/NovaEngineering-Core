package github.kasuminova.novaeng.mixin.ffd;

import com.llamalad7.mixinextras.sugar.Local;
import com.windanesz.ancientspellcraft.worldgen.WorldGenSageFlax;
import electroblob.wizardry.worldgen.WorldGenCrystalFlower;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xy177.farmersfuturedelight.core.FFDHeightHooks;

import java.util.Random;

@Mixin(value = {WorldGenCrystalFlower.class, WorldGenSageFlax.class}, remap = false)
public abstract class MixinMagicPlants {
    @Redirect(method = "generatePlant", at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I", ordinal = 1), require = 1)
    private int nova$plantHeight(Random random, int bound, @Local(argsOnly = true) World world) {
        if (!FFDHeightHooks.isExtended(world)) return random.nextInt(bound);
        return random.nextInt(FFDHeightHooks.maxYExclusive(world) - FFDHeightHooks.minY(world)) + FFDHeightHooks.minY(world);
    }
}
