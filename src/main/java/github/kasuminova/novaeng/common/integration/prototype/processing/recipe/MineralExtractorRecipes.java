package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import github.kasuminova.novaeng.common.integration.prototype.processing.controller.MiningMachineSupport;
import github.kasuminova.novaeng.common.integration.prototype.processing.controller.MiningProfile;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class MineralExtractorRecipes {
    private MineralExtractorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        if (MiningMachineSupport.enabled()) MiningRecipes.registerMining(event, MiningProfile.MINERAL_EXTRACTOR);
    }
}
