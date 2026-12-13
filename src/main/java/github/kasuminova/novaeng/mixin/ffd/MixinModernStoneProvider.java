package github.kasuminova.novaeng.mixin.ffd;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import github.kasuminova.novaeng.common.item.ItemRawOre;
import net.minecraft.block.state.IBlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xy177.farmersfuturedelight.common.worldgen.FFDModernStoneProvider;

@Mixin(value = FFDModernStoneProvider.class, remap = false)
public abstract class MixinModernStoneProvider {
    @ModifyReturnValue(method = "rawIronBlock", at = @At("RETURN"), require = 1)
    private IBlockState nova$rawIron(IBlockState original) {
        return ItemRawOre.getRawBlock("iron").getDefaultState();
    }

    @ModifyReturnValue(method = "rawCopperBlock", at = @At("RETURN"), require = 1)
    private IBlockState nova$rawCopper(IBlockState original) {
        return ItemRawOre.getRawBlock("copper").getDefaultState();
    }
}
