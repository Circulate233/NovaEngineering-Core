package github.kasuminova.novaeng.mixin.ffd;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import xy177.farmersfuturedelight.core.FFDHeightHooks;

@Pseudo
@Mixin(targets = "zone.rong.loliasm.patches.RenderGlobalPatch", remap = false)
public abstract class MixinChibiRenderBounds {
    @ModifyVariable(method = "getCorrectBoundingBox", at = @At("STORE"), index = 3, require = 1)
    private static int nova$entitySection(int section, @Local Chunk chunk) {
        return FFDHeightHooks.entitySectionIndexForChunk(section, chunk);
    }
}
