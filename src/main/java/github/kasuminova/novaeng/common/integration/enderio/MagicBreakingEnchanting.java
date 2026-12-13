package github.kasuminova.novaeng.common.integration.enderio;

import com.enderio.core.common.util.stackable.Things;
import crazypants.enderio.base.recipe.MachineRecipeRegistry;
import crazypants.enderio.base.recipe.RecipeLevel;
import crazypants.enderio.base.recipe.enchanter.EnchanterRecipe;
import github.kasuminova.novaeng.common.enchantment.MagicBreaking;
import github.kasuminova.novaeng.common.registry.RegistryExtended;

public final class MagicBreakingEnchanting {
    private MagicBreakingEnchanting() {
    }

    public static void register() {
        var stone = RegistryExtended.MAGIC_BREAKING_STONE.stack();
        MachineRecipeRegistry.instance.registerRecipe(new EnchanterRecipe(RecipeLevel.IGNORE,
            new Things().add(stone), 1, MagicBreaking.MAGICBREAKING, 1.0));
    }
}
