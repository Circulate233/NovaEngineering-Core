package github.kasuminova.novaeng.mixin.ffd;

import github.kasuminova.novaeng.common.performance.ModernOreGeneration;
import net.minecraft.block.state.IBlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import xy177.farmersfuturedelight.common.world.noise.FFDXoroshiroRandom;
import xy177.farmersfuturedelight.common.world.terrain.FFDModernWorldgenData;
import xy177.farmersfuturedelight.common.worldgen.WorldGenModernOreVeins;
import xy177.farmersfuturedelight.common.worldgen.WorldGenModernOreVeins.VeinType;

@Mixin(value = WorldGenModernOreVeins.class, remap = false)
public abstract class MixinModernOreVeins {
    @Shadow
    @Final
    private FFDModernWorldgenData.VeinDensityComponents density;
    @Shadow
    @Final
    private FFDXoroshiroRandom.PositionalFactory oreRandom;
    @Shadow
    @Final
    private VeinType copper;
    @Shadow
    @Final
    private VeinType iron;

    /**
     * @author NovaEngineering
     * @reason Resolve both direct and interpolated terrain samples through the same density backend.
     */
    @Overwrite
    private IBlockState stateAt(int x, int y, int z, double toggle, double ridged) {
        if (ridged >= 0) return null;
        return ModernOreGeneration.density(x, y, z, Math.abs(toggle), toggle > 0 ? copper : iron, density, oreRandom);
    }
}
