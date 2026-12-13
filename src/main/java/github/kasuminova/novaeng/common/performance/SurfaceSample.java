package github.kasuminova.novaeng.common.performance;

import net.minecraft.world.biome.Biome;

/**
 * Attached to the provider's existing four-block climate sample, with the same cache lifetime.
 */
public interface SurfaceSample {
    Biome nova$surface();

    void nova$surface(Biome biome);
}
