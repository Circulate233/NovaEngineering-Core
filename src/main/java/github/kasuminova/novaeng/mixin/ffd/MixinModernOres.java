package github.kasuminova.novaeng.mixin.ffd;

import github.kasuminova.novaeng.common.performance.ModernOreGeneration;
import net.minecraft.block.state.IBlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import xy177.farmersfuturedelight.common.world.noise.FFDXoroshiroRandom;
import xy177.farmersfuturedelight.common.worldgen.FFDModernStoneProvider;
import xy177.farmersfuturedelight.common.worldgen.WorldGenModernOres;
import xy177.farmersfuturedelight.core.FFDHeightHooks;

@Mixin(value = WorldGenModernOres.class, remap = false)
public abstract class MixinModernOres {
    @Shadow
    @Final
    private FFDModernStoneProvider stones;

    /**
     * @author NovaEngineering
     * @reason Use the shared ore backend without building FFD's per-vein sphere array.
     */
    @Overwrite
    private void generateVein(int x, int y, int z, int size, WorldGenModernOres.Vein vein, float discard,
                              WorldGenModernOres.Access access, FFDXoroshiroRandom random, boolean iceCave) {
        ModernOreGeneration.generate((WorldGenModernOres) (Object) this, stones, access, random.nextLong(),
            x, y, z, size, vein, null, FFDHeightHooks.MIN_Y, FFDHeightHooks.MAX_Y_EXCLUSIVE - 1, discard, iceCave);
    }

    /**
     * @author NovaEngineering
     * @reason Use the same geometry and chunk clipping for registered deepslate ores.
     */
    @Overwrite
    private void generateCompatVein(int x, int y, int z, int size, IBlockState ore, int minY, int maxY, float discard,
                                    WorldGenModernOres.Access access, FFDXoroshiroRandom random) {
        ModernOreGeneration.generate((WorldGenModernOres) (Object) this, stones, access, random.nextLong(),
            x, y, z, size, null, ore, minY, maxY, discard, false);
    }
}
