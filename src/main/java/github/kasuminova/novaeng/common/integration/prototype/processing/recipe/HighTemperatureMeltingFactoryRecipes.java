package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.CompositeRecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFailureEvent;
import com.circulation.prototype_eng.api.recipe.importing.nuclearcraft.MelterRecipePool;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.HighTemperatureMeltingFactoryMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class HighTemperatureMeltingFactoryRecipes {
    private HighTemperatureMeltingFactoryRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var source = new MelterRecipePool(id("high_temp_melting_factory/melter"), HighTemperatureMeltingFactoryMachine.TITLE,
            (recipe, _, _, _, extras) -> {
                recipe.durationTicks(Math.max(1, (int) Math.round(40 * ((Number) extras.getFirst()).doubleValue())));
                recipe.requirements().removeIf(requirement -> requirement.type() == RecipeRequirements.ENERGY);
                recipe.energy(id("high_temp_melting_factory/energy"), 0, 40_000, 0, 0);
                recipe.onEvent(RecipeFailureEvent.class, CallbackThread.ASYNC, failure -> {
                    if (failure.canChangeProgress()) failure.regressProgress(1);
                    return ProcessResult.SUCCESS;
                });
                return true;
            });
        register(event, new CompositeRecipePool(HighTemperatureMeltingFactoryMachine.POOL_ID, HighTemperatureMeltingFactoryMachine.TITLE,
            ObjectLists.singleton(source)));
    }
}
