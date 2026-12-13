package github.kasuminova.novaeng.mixin.ffd;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import nc.enumm.MetaEnums.OreType;
import nc.worldgen.ore.OreGenerator;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import xy177.farmersfuturedelight.core.FFDHeightHooks;

import java.util.Random;

@Mixin(value = OreGenerator.class, remap = false)
public abstract class MixinNuclearCraftOres {
    @Shadow
    @Final
    protected OreGenerator.WorldGenOre[] ores;

    @WrapWithCondition(method = "generateOres", at = @At(value = "INVOKE",
        target = "Lnc/worldgen/ore/OreGenerator;generateOre(Lnc/worldgen/ore/OreGenerator$WorldGenOre;Lnet/minecraft/world/World;Ljava/util/Random;IIIII)V"), require = 1)
    private boolean nova$uniqueOres(OreGenerator.WorldGenOre ore, World world, Random random, int x, int z,
                                    int attempts, int minY, int maxY) {
        return !FFDHeightHooks.isExtended(world) || ore != ores[OreType.COPPER.ordinal()]
            && ore != ores[OreType.TIN.ordinal()] && ore != ores[OreType.LEAD.ordinal()] && ore != ores[OreType.URANIUM.ordinal()];
    }
}
