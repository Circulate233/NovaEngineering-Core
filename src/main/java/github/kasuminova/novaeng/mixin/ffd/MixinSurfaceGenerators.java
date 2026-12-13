package github.kasuminova.novaeng.mixin.ffd;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.pam.harvestcraft.worldgen.BeehiveWorldGen;
import com.pam.harvestcraft.worldgen.BushWorldGen;
import com.pam.harvestcraft.worldgen.FruitTreeWorldGen;
import com.sosnitzka.taiga.world.WorldGen;
import com.windanesz.ancientspellcraft.worldgen.WorldGenSageFlax;
import de.ellpeck.actuallyadditions.mod.gen.AAWorldGen;
import electroblob.wizardry.worldgen.WorldGenCrystalFlower;
import electroblob.wizardry.worldgen.WorldGenWizardryStructure;
import hellfirepvp.astralsorcery.common.world.AstralWorldGenerator;
import ic2.core.Ic2WorldDecorator;
import nc.worldgen.decoration.BushGenerator;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import slimeknights.tconstruct.world.worldgen.SlimeIslandGenerator;
import techguns.world.WorldGenTGStructureSpawn;
import xy177.farmersfuturedelight.core.FFDHeightHooks;

import java.util.Random;

/**
 * Forge calls generators from inside FFD's legacy scope. Only opt in audited surface generators.
 */
@Mixin(value = {
    BeehiveWorldGen.class, BushWorldGen.class, FruitTreeWorldGen.class,
    WorldGen.class, WorldGenSageFlax.class, AAWorldGen.class, WorldGenCrystalFlower.class,
    WorldGenWizardryStructure.class, AstralWorldGenerator.class, Ic2WorldDecorator.class,
    BushGenerator.class, SlimeIslandGenerator.class, WorldGenTGStructureSpawn.class
}, remap = false)
public abstract class MixinSurfaceGenerators {
    @WrapMethod(method = "generate(Ljava/util/Random;IILnet/minecraft/world/World;Lnet/minecraft/world/gen/IChunkGenerator;Lnet/minecraft/world/chunk/IChunkProvider;)V", require = 1)
    private void nova$generate(Random random, int x, int z, World world, IChunkGenerator generator,
                               IChunkProvider provider, Operation<Void> original) {
        try (var scope = FFDHeightHooks.isExtended(world) ? FFDHeightHooks.enterExtendedWorldgenHeight() : null) {
            original.call(random, x, z, world, generator, provider);
        }
    }
}
