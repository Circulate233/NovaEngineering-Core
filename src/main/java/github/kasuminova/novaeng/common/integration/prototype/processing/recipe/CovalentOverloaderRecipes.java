package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.CompositeRecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFailureEvent;
import com.circulation.prototype_eng.api.recipe.importing.nuclearcraft.InfuserRecipePool;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.CovalentOverloaderMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class CovalentOverloaderRecipes {
    private CovalentOverloaderRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var source = new InfuserRecipePool(id("covalent_overloader/infuser"), CovalentOverloaderMachine.TITLE,
            (recipe, _, _, _, extras) -> {
                recipe.durationTicks(Math.max(1, (int) Math.round(30 * ((Number) extras.getFirst()).doubleValue())));
                recipe.requirements().removeIf(requirement -> requirement.type() == RecipeRequirements.ENERGY);
                recipe.energy(id("covalent_overloader/energy"), 0, 10_000, 0, 0);
                recipe.onEvent(RecipeFailureEvent.class, CallbackThread.ASYNC, failure -> {
                    if (failure.canChangeProgress()) failure.regressProgress(1);
                    return ProcessResult.SUCCESS;
                });
                return true;
            });
        register(event, new CompositeRecipePool(CovalentOverloaderMachine.POOL_ID, CovalentOverloaderMachine.TITLE,
            ObjectLists.singleton(source)));
    }
}
