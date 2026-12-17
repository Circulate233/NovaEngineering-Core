package github.kasuminova.novaeng.mixin.megacells;

import com.gripe.megacells.misc.CompressionService;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.NoSuchElementException;

@Mixin(value = CompressionService.class, remap = false)
public abstract class MixinCompressionService {
    // Keep the entire traversal even for firstIngredient. A later dynamic ingredient
    // may change its stacks, perform a callback or throw on this particular call.
    @Inject(method = "firstIngredient", at = @At("HEAD"), cancellable = true, require = 0)
    private static void nova$first(final IRecipe recipe, final CallbackInfoReturnable<Ingredient> cir) {
        Ingredient first = null;
        for (final Ingredient ingredient : recipe.getIngredients()) {
            if (ingredient != null && ingredient != Ingredient.EMPTY && ingredient.getMatchingStacks().length > 0
                && first == null) first = ingredient;
        }
        if (first == null) throw new NoSuchElementException();
        cir.setReturnValue(first);
    }

    @Inject(method = "ingredientCount", at = @At("HEAD"), cancellable = true, require = 0)
    private static void nova$count(final IRecipe recipe, final CallbackInfoReturnable<Integer> cir) {
        int count = 0;
        for (final Ingredient ingredient : recipe.getIngredients()) {
            if (ingredient != null && ingredient != Ingredient.EMPTY && ingredient.getMatchingStacks().length > 0)
                count++;
        }
        cir.setReturnValue(count);
    }
}
