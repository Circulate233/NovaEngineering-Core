package github.kasuminova.novaeng.common.integration.recipes;

import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class PackRecipeBootstrap {
    private PackRecipeBootstrap() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void register(RecipeRegistrationEvent event) {
        PackOreDictionary.adjustDyes();
        PackCraftingEdits.lateRecipeRegistry(registry -> {
            PackCraftingEdits.apply(registry);
            RawMineralRecipes.registerProcessing(registry);
        });
        PackProcessorEdits.register();
        AstralPackRecipes.register();
        AdditionalAstralRecipes.register();
        StarSoulProgression.register();
        PackProcessorEdits.refreshNuclearCraft();
    }
}
