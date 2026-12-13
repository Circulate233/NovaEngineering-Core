package github.kasuminova.novaeng.mixin.ffd;

import github.kasuminova.novaeng.common.performance.SurfaceSample;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import xy177.farmersfuturedelight.common.world.biome.FFDModernBiomeResolver;

@Mixin(value = FFDModernBiomeResolver.Sample.class, remap = false)
public abstract class AccessorSurfaceSample implements SurfaceSample {
    @Unique
    private volatile Biome nova$surface;

    @Override
    public Biome nova$surface() {
        return nova$surface;
    }

    @Override
    public void nova$surface(Biome biome) {
        nova$surface = biome;
    }
}
