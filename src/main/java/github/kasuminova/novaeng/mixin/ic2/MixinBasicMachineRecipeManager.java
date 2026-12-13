package github.kasuminova.novaeng.mixin.ic2;

import com.llamalad7.mixinextras.sugar.Local;
import ic2.api.recipe.IRecipeInput;
import ic2.core.recipe.BasicMachineRecipeManager;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Collection;
import java.util.List;

@Mixin(value = BasicMachineRecipeManager.class, remap = false)
public abstract class MixinBasicMachineRecipeManager {

    private static List<String> displayNames(final Collection<ItemStack> stacks) {
        final List<String> names = new ObjectArrayList<>(stacks.size());
        for (ItemStack stack : stacks) names.add(stack.getDisplayName());
        return names;
    }

    @Shadow
    protected abstract void displayError(String msg);

    @Redirect(method = "addRecipe(Lic2/api/recipe/IRecipeInput;Ljava/util/Collection;Lnet/minecraft/nbt/NBTTagCompound;Z)Z", at = @At(value = "INVOKE", target = "Lic2/core/recipe/BasicMachineRecipeManager;displayError(Ljava/lang/String;)V"))
    private void new$displayError(BasicMachineRecipeManager basicMachineRecipeManager, String msg, @Local(name = "input") IRecipeInput input, @Local(name = "output") Collection<ItemStack> output) {
        this.displayError("Input ItemStack " + displayNames(input.getInputs()) + " ,output ItemStack " + displayNames(output) + " is invalid.");
    }
}
