package github.kasuminova.novaeng.mixin.ffd;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import techguns.world.structures.MilitaryBaseStructure;
import techguns.world.structures.WorldgenStructure;
import techguns.world.structures.city.CityStructure;
import xy177.farmersfuturedelight.core.FFDHeightHooks;

@Mixin(value = {WorldgenStructure.class, MilitaryBaseStructure.class, CityStructure.class}, remap = false)
public abstract class MixinTechgunsStructures {
    @ModifyExpressionValue(method = "spawnStructureWorldgen", at = @At(value = "INVOKE",
        target = "Ltechguns/util/BlockUtils;getValidSpawnYArea(Lnet/minecraft/world/World;IIIIII)I"), require = 1)
    private int nova$fitStructure(int y, @Local(argsOnly = true) World world, @Local(argsOnly = true, ordinal = 3) int sizeY) {
        return FFDHeightHooks.isExtended(world) && y + sizeY > FFDHeightHooks.MAX_Y_EXCLUSIVE ? -1 : y;
    }
}
