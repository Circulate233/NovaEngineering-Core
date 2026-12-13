package github.kasuminova.novaeng.mixin.astralsorcery;

import hellfirepvp.astralsorcery.common.constellation.IMinorConstellation;
import hellfirepvp.astralsorcery.common.item.crystal.base.ItemTunedCrystalBase;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemTunedCrystalBase.class, remap = false)
public abstract class MixinTunedCrystalTrait {
    @Inject(method = "applyTrait", at = @At("HEAD"), cancellable = true)
    private static void nova$restrictNewTrait(ItemStack crystal, IMinorConstellation trait, CallbackInfo ci) {
        if (nova$blocked(crystal, trait)) ci.cancel();
    }

    @Inject(method = "getTrait", at = @At("RETURN"), cancellable = true)
    private static void nova$ignoreBlockedTraitInOldCrystals(ItemStack crystal, CallbackInfoReturnable<IMinorConstellation> cir) {
        if (nova$blocked(crystal, cir.getReturnValue())) cir.setReturnValue(null);
    }

    @Unique
    private static boolean nova$blocked(ItemStack crystal, IMinorConstellation trait) {
        if (trait == null || !"astralsorcery.constellation.alcara".equals(trait.getUnlocalizedName())) return false;
        var focus = ItemTunedCrystalBase.getMainConstellation(crystal);
        return focus != null && "astralsorcery.constellation.horologium".equals(focus.getUnlocalizedName());
    }
}
