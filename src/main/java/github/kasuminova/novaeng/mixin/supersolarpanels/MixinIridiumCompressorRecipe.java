package github.kasuminova.novaeng.mixin.supersolarpanels;

import ic2.api.recipe.IRecipeInput;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.Denfop.ssp.SPPRecipes", remap = false)
public abstract class MixinIridiumCompressorRecipe {
    @Redirect(method = "addCraftingRecipes", at = @At(value = "INVOKE",
        target = "Lcom/Denfop/ssp/SPPRecipes;addCompressorRecipe(Lic2/api/recipe/IRecipeInput;Lnet/minecraft/item/ItemStack;)V",
        ordinal = 1), require = 1)
    private static void nova$skipNativeIridiumCompression(IRecipeInput input, ItemStack output) {
        // SSP's second compressor registration is 9 IRIDIUM_INGOT -> QuantumItems2.
        // Core registers the ore-dictionary version after OOI has unified these items.
    }
}
