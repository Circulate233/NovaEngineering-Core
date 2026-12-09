package github.kasuminova.novaeng.mixin.minecraft.forge;

import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.fml.common.ModContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CraftingHelper.class, remap = false)
public abstract class MixinDisableQIOProcessingRecipes {

    @Inject(method = "loadRecipes(Lnet/minecraftforge/fml/common/ModContainer;)Z", at = @At("HEAD"), cancellable = true, require = 1)
    private static void nova$skipProcessingRecipes(final ModContainer mod, final CallbackInfoReturnable<Boolean> cir) {
        if ("mekanismqioprocessing".equals(mod.getModId())) {
            cir.setReturnValue(true);
        }
    }
}
