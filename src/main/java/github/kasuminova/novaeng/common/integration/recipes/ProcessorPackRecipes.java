package github.kasuminova.novaeng.common.integration.recipes;

import WayofTime.bloodmagic.api.impl.BloodMagicAPI;
import ae2.core.definitions.AEItems;
import cofh.thermalfoundation.init.TFItems;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import nc.recipe.NCRecipes;
import net.lrsoft.mets.item.crafting.ItemCraftingManager;
import net.minecraft.item.ItemStack;
import vazkii.botania.common.item.ModItems;

import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.ingredient;
import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.stack;

public final class ProcessorPackRecipes {
    private ProcessorPackRecipes() {
    }

    public static void register() {
        NCRecipes.pressurizer.addRecipe("rodWillowalloy", stack(RegistryPackItems.COIL_V2, 0, 3), 2.0D, 1.5D);
        var psi = stack(vazkii.psi.common.item.base.ModItems.material, 1, 8);
        var tin = stack(TFItems.itemMaterial, 134, 8);
        NCRecipes.alloy_furnace.addRecipe(psi, tin, stack(RegistryExtended.INGOT_PSI_ALLOY, 0, 8), 1.0D, 1.0D);

        altar(stack(ItemCraftingManager.nano_living_metal), stack(ModItems.manaResource, 7), 2, 1000, 50, 50);
        altar(stack(com.meteor.extrabotany.common.item.ModItems.material, 1), stack(com.meteor.extrabotany.common.item.ModItems.material, 3), 5, 20_000, 200, 100);
        altar(stack(ModItems.manaResource, 1), stack(AEItems.FLUIX_PEARL.asItem()), 2, 1000, 50, 50);
    }

    private static void altar(ItemStack input, ItemStack output, int level, int lp, int consumption, int drain) {
        BloodMagicAPI.INSTANCE.getRecipeRegistrar().addBloodAltar(ingredient(input), output, level, lp, consumption, drain);
    }
}
