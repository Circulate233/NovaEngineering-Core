package github.kasuminova.novaeng.mixin.ffd;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import hellfirepvp.astralsorcery.common.world.attributes.GenAttributeGlowstoneFlower;
import hellfirepvp.astralsorcery.common.world.structure.StructureAncientShrine;
import hellfirepvp.astralsorcery.common.world.structure.StructureDesertShrine;
import hellfirepvp.astralsorcery.common.world.structure.StructureSmallRuin;
import hellfirepvp.astralsorcery.common.world.structure.StructureSmallShrine;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xy177.farmersfuturedelight.core.FFDHeightHooks;

@Mixin(value = {GenAttributeGlowstoneFlower.class, StructureAncientShrine.class, StructureDesertShrine.class,
    StructureSmallShrine.class, StructureSmallRuin.class}, remap = false)
public abstract class MixinAstralSurface {
    @ModifyExpressionValue(method = {"canSpawnShrineCorner", "canSpawnPosition", "fulfillsSpecificConditions"}, at = @At(value = "INVOKE",
        target = "Lhellfirepvp/astralsorcery/common/data/config/entry/WorldGenEntry;getMaxY()I"), require = 1)
    private int nova$surfaceLimit(int configured, @Local(argsOnly = true) World world) {
        return configured == 255 ? FFDHeightHooks.maxYExclusive(world) - 1 : configured;
    }
}
