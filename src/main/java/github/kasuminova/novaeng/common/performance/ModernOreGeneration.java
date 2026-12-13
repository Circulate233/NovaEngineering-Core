package github.kasuminova.novaeng.common.performance;

import net.minecraft.block.state.IBlockState;
import xy177.farmersfuturedelight.common.world.noise.FFDXoroshiroRandom;
import xy177.farmersfuturedelight.common.world.terrain.FFDModernWorldgenData;
import xy177.farmersfuturedelight.common.worldgen.FFDModernStoneProvider;
import xy177.farmersfuturedelight.common.worldgen.WorldGenModernOreVeins.VeinType;
import xy177.farmersfuturedelight.common.worldgen.WorldGenModernOres;

/**
 * One target per terrain worker. FFD supplies the biome, host and chunk access rules.
 */
public final class ModernOreGeneration implements OreVeinGenerator.Target {
    private static final ThreadLocal<ModernOreGeneration> TARGET = ThreadLocal.withInitial(ModernOreGeneration::new);
    private final OreVeinGenerator.Scratch scratch = new OreVeinGenerator.Scratch();
    private final OreGenerationRandom geometry = new OreGenerationRandom();
    private WorldGenModernOres generator;
    private WorldGenModernOres.Access access;
    private FFDModernStoneProvider stones;
    private WorldGenModernOres.Vein vein;
    private IBlockState ore;
    private long seed;
    private int minY;
    private int maxY;
    private float discard;

    private ModernOreGeneration() {
    }

    // Large iron and copper veins belong to the continuous density field, before individual clusters.
    public static IBlockState density(int x, int y, int z, double strength, VeinType vein,
                                      FFDModernWorldgenData.VeinDensityComponents noise,
                                      FFDXoroshiroRandom.PositionalFactory positions) {
        int edge = Math.min(y - vein.minY, vein.maxY - y);
        if (edge < 0 || vein.ore == null || strength + Math.min(0, edge * 0.01 - 0.2) < 0.4F) return null;
        var random = positions.at(x, y, z);
        if (random.nextFloat() > 0.7F) return null;
        double progress = Math.min(1.0, (strength - 0.4F) / (0.6 - 0.4));
        double richness = 0.1 + progress * 0.2;
        if (random.nextFloat() >= richness || noise.gap().sample(x, y, z) <= -0.3F) return vein.filler;
        return random.nextFloat() < 0.02F && vein.rawOreBlock != null ? vein.rawOreBlock : vein.ore;
    }

    public static void generate(WorldGenModernOres generator, FFDModernStoneProvider stones,
                                WorldGenModernOres.Access access, long seed, int x, int y, int z, int size,
                                WorldGenModernOres.Vein vein, IBlockState ore, int minY, int maxY, float discard) {
        // Draw the per-attempt seed before clipping. Neighbouring target chunks must replay the same origins.
        int reach = (size * 3 + 15) / 16 + 2;
        if (x + reach < access.targetMinX() || x - reach > access.targetMaxX()
            || z + reach < access.targetMinZ() || z - reach > access.targetMaxZ()
            || y + reach < minY || y - reach > maxY) return;
        var target = TARGET.get();
        target.generator = generator;
        target.access = access;
        target.stones = stones;
        target.vein = vein;
        target.ore = ore;
        target.minY = minY;
        target.maxY = maxY;
        target.discard = discard;
        target.seed = seed;
        target.geometry.setSeed(seed);
        try {
            OreVeinGenerator.generate(x, y, z, size, true, target.geometry, target, target.scratch);
        } finally {
            target.access = null;
            target.generator = null;
        }
    }

    @Override
    public int minX() {
        return access.targetMinX();
    }

    @Override
    public int maxX() {
        return access.targetMaxX();
    }

    @Override
    public int minZ() {
        return access.targetMinZ();
    }

    @Override
    public int maxZ() {
        return access.targetMaxZ();
    }

    @Override
    public boolean place(int x, int y, int z) {
        if (y < minY || y > maxY) return false;
        var host = access.getState(x, y, z);
        var replacement = vein != null ? generator.replacement(host, vein) : stones.isDeepslateBase(host) ? ore : null;
        if (replacement == null) return false;
        if (discard > 0 && checkExposure(x, y, z) && WorldGenModernOres.isAdjacentToAir(access, x, y, z)) return false;
        access.setState(x, y, z, replacement);
        return true;
    }

    private boolean checkExposure(int x, int y, int z) {
        if (discard >= 1) return true;
        long position = ((long) x << 38) | (((long) z & 0x3FFFFFFL) << 12) | (y & 4095);
        return (PrimerOreRule.mix(seed ^ position) >>> 40) * 0x1.0p-24F < discard;
    }
}
