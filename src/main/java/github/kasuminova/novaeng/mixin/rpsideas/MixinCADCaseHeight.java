package github.kasuminova.novaeng.mixin.rpsideas;

import com.kamefrede.rpsideas.tiles.TileCADCase;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xy177.farmersfuturedelight.core.FFDHeightHooks;

@Mixin(value = TileCADCase.class, remap = false)
public abstract class MixinCADCaseHeight extends TileEntity {
    // Only the first read is shifted into a storage index. The second is the local Y within that section.
    @ModifyExpressionValue(method = "onLoad", at = @At(value = "INVOKE", remap = true, ordinal = 0,
        target = "Lnet/minecraft/util/math/BlockPos;getY()I"), require = 1)
    private int nova$sectionY(int y) {
        return FFDHeightHooks.storageIndex(y, world) << 4;
    }
}
