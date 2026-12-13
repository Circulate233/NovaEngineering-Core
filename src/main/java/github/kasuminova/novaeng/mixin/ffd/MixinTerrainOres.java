package github.kasuminova.novaeng.mixin.ffd;

import com.llamalad7.mixinextras.sugar.Local;
import github.kasuminova.novaeng.common.performance.PrimerOreGeneration;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xy177.farmersfuturedelight.common.world.ChunkGeneratorExtended;
import xy177.farmersfuturedelight.common.world.ChunkGeneratorModern;

@Mixin(value = {ChunkGeneratorExtended.class, ChunkGeneratorModern.class}, remap = false)
public abstract class MixinTerrainOres {
    // Both the scheduled terrain path and the structure-dependent path have committed their sections here.
    @Inject(method = {"finishChunk", "generateChunk", "func_185932_a"}, at = @At(value = "INVOKE",
        target = "Lxy177/farmersfuturedelight/common/world/biome/FFDVerticalBiomeManager;put(Lnet/minecraft/world/World;IILxy177/farmersfuturedelight/common/world/biome/FFDVerticalBiomeData;)V"),
        require = 1, allow = 1)
    private void nova$finishTerrain(CallbackInfoReturnable<Chunk> cir, @Local Chunk chunk) {
        PrimerOreGeneration.generateModern(chunk);
    }
}
