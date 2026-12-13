package github.kasuminova.novaeng.common.integration.enderio;

import com.enderio.core.common.util.NNList;
import com.enderio.core.common.util.stackable.Things;
import crazypants.enderio.base.recipe.IRecipeInput;
import crazypants.enderio.base.recipe.RecipeLevel;
import crazypants.enderio.base.recipe.ThingsRecipeInput;
import crazypants.enderio.base.recipe.alloysmelter.AlloyRecipeManager;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

public final class ModulariumAlloying {
    private ModulariumAlloying() {
    }

    public static void register() {
        if (OreDictionary.getOres("ingotTinSilver", false).isEmpty()
            || OreDictionary.getOres("ingotBoron", false).isEmpty()) return;

        var inputs = new NNList<IRecipeInput>();
        inputs.add(new ThingsRecipeInput(new Things().addOredict("ingotTinSilver")).setCount(4));
        inputs.add(new ThingsRecipeInput(new Things().addOredict("ingotBoron")).setCount(2));
        inputs.add(new ThingsRecipeInput(new Things().addOredict("dustRedstone")).setCount(8));
        AlloyRecipeManager.getInstance().addRecipe(false, inputs,
            new ItemStack(RegistryExtended.INGOT_MODULARIUM.item(), 6), 12_000, 0, RecipeLevel.IGNORE);
    }
}
