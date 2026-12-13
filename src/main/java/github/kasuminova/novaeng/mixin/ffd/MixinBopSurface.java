package github.kasuminova.novaeng.mixin.ffd;

import biomesoplenty.api.biome.BOPBiomes;
import biomesoplenty.common.init.ModBiomes;
import biomesoplenty.common.util.biome.BiomeUtils;
import github.kasuminova.novaeng.common.performance.PrimerOreRule;
import github.kasuminova.novaeng.common.performance.SurfaceSample;
import net.minecraft.init.Biomes;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeProvider;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xy177.farmersfuturedelight.common.world.biome.FFDModernBiomeProvider;
import xy177.farmersfuturedelight.common.world.biome.FFDModernBiomeResolver;
import xy177.farmersfuturedelight.common.world.biome.FFDModernBiomeResolver.ModernBiome;
import xy177.farmersfuturedelight.common.world.biome.FFDModernBiomeResolver.Sample;
import xy177.farmersfuturedelight.common.world.biome.FFDModernBiomeResolver.TerrainRole;
import xy177.farmersfuturedelight.common.world.biome.FFDVerticalBiomeZoomer;

@Mixin(value = FFDModernBiomeProvider.class, remap = false)
public abstract class MixinBopSurface {
    @Shadow
    @Final
    private long zoomSeed;
    @Shadow
    @Final
    private FFDModernBiomeResolver resolver;
    @Shadow
    @Final
    private BiomeProvider legacyProvider;

    @Shadow
    private Biome fixedCandidate(Sample sample, int x, int z) {
        throw new AssertionError();
    }

    // World queries, structure checks and spawn selection must see the same surface biome.
    @Redirect(method = {"getBiomesForGeneration", "func_76937_a", "getBiomes", "func_76931_a", "spawnPosition", "resolve"},
        at = @At(value = "INVOKE", target = "Lxy177/farmersfuturedelight/common/world/biome/FFDModernBiomeResolver;resolveLegacy(Lxy177/farmersfuturedelight/common/world/biome/FFDModernBiomeResolver$Sample;Lnet/minecraft/world/biome/Biome;)Lnet/minecraft/world/biome/Biome;"),
        require = 4, allow = 4)
    private Biome nova$surface(FFDModernBiomeResolver source, Sample sample, Biome candidate) {
        var cache = (SurfaceSample) (Object) sample;
        Biome result = cache.nova$surface();
        if (result != null) return result;
        result = source.resolveLegacy(sample, candidate);
        if (!legacyProvider.isFixedBiome()) result = nova$specialize(sample, result);
        cache.nova$surface(result);
        return result;
    }

    @Unique
    private Biome nova$specialize(Sample sample, Biome base) {
        int x = sample.sampleX;
        int z = sample.sampleZ;
        if (sample.biome == ModernBiome.BEACH) {
            for (int distance = 8; distance <= 32; distance *= 2) {
                Biome beach = nova$beach(x - distance, z);
                if (beach == null) beach = nova$beach(x + distance, z);
                if (beach == null) beach = nova$beach(x, z - distance);
                if (beach == null) beach = nova$beach(x, z + distance);
                if (beach != null) return beach;
            }
            return base;
        }
        if (sample.role != TerrainRole.LAND && sample.role != TerrainRole.OCEAN) return base;
        if (sample.role == TerrainRole.LAND) {
            Biome island = nova$island(x, z);
            if (island != null) return island;
            Biome edge = base == BOPBiomes.mountain.orNull() ? BOPBiomes.mountain_foothills.orNull()
                : base == BOPBiomes.alps.orNull() ? BOPBiomes.alps_foothills.orNull()
                : base == BOPBiomes.redwood_forest.orNull() ? BOPBiomes.redwood_forest_edge.orNull()
                : base == BOPBiomes.wasteland.orNull() ? Biomes.DESERT : null;
            if (edge != null && nova$neighbors(x, z, base) < 4) return edge;
            if (base != Biomes.DESERT && base != Biomes.ICE_PLAINS
                && base != BOPBiomes.prairie.orNull() && base != BOPBiomes.tundra.orNull()) return base;
        } else if (sample.biome == ModernBiome.FROZEN_OCEAN) return base;

        // Use the BOP common sub-biome roll on fuzzy patches, not on individual blocks.
        long roll = PrimerOreRule.mix(zoomSeed ^ FFDVerticalBiomeZoomer.nearestQuartXZ(zoomSeed, x >> 4, 63, z >> 4));
        if (Long.remainderUnsigned(roll, 3) != 0) return base;
        Biome parent = sample.role == TerrainRole.OCEAN ? Biomes.OCEAN : base;
        var choices = ModBiomes.subBiomesMap.get(Biome.getIdForBiome(parent));
        if (choices == null || choices.isEmpty()) return base;
        Biome child = Biome.getBiome(choices.get((int) Long.remainderUnsigned(roll >>> 8, choices.size())));
        if (!"biomesoplenty".equals(child.getRegistryName().getNamespace())) return base;
        boolean warm = sample.biome == ModernBiome.WARM_OCEAN || sample.biome == ModernBiome.LUKEWARM_OCEAN;
        if (child == BOPBiomes.coral_reef.orNull() && !warm || child == BOPBiomes.kelp_forest.orNull() && warm)
            return base;
        return nova$neighbors(x, z, base) >= 3 ? child : base;
    }

    @Unique
    private Biome nova$beach(int x, int z) {
        Sample sample = resolver.sample(x, z);
        if (sample.role != TerrainRole.LAND) return null;
        Biome island = nova$island(x, z);
        var extended = BOPBiomes.REG_INSTANCE.getExtendedBiome(island != null ? island : nova$base(sample));
        return extended == null ? null : BiomeUtils.getBiomeForLoc(extended.getBeachLocation());
    }

    @Unique
    private Biome nova$island(int x, int z) {
        if (ModBiomes.totalIslandBiomesWeight == 0) return null;
        long cell = FFDVerticalBiomeZoomer.nearestQuartXZ(zoomSeed, x >> 5, 63, z >> 5);
        long roll = PrimerOreRule.mix(cell ^ zoomSeed);
        if (Long.remainderUnsigned(roll, 12) != 0) return null;
        // FFD owns the coastline. Never turn submerged ocean floors into terrestrial islands.
        int cx = (int) (cell >> 32) << 7;
        int cz = (int) cell << 7;
        if (!nova$ocean(cx - 128, cz) || !nova$ocean(cx + 128, cz)
            || !nova$ocean(cx, cz - 128) || !nova$ocean(cx, cz + 128)) return null;
        int weight = (int) Long.remainderUnsigned(roll >>> 8, ModBiomes.totalIslandBiomesWeight);
        for (var entry : ModBiomes.islandBiomesMap.entrySet()) {
            if ((weight -= entry.getValue()) < 0) return Biome.getBiome(entry.getKey());
        }
        return null;
    }

    @Unique
    private boolean nova$ocean(int x, int z) {
        var role = resolver.sample(x, z).role;
        return role == TerrainRole.OCEAN || role == TerrainRole.DEEP_OCEAN;
    }

    @Unique
    private int nova$neighbors(int x, int z, Biome base) {
        int count = 0;
        if (nova$base(resolver.sample(x - 16, z)) == base) count++;
        if (nova$base(resolver.sample(x + 16, z)) == base) count++;
        if (nova$base(resolver.sample(x, z - 16)) == base) count++;
        if (nova$base(resolver.sample(x, z + 16)) == base) count++;
        return count;
    }

    @Unique
    private Biome nova$base(Sample sample) {
        return resolver.resolveLegacy(sample, fixedCandidate(sample, sample.sampleX, sample.sampleZ));
    }
}
