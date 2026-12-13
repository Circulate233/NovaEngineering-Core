package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFinishEvent;
import com.circulation.prototype_eng.api.recipe.importing.minecraft.FurnaceRecipePool;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.FurnaceExperience;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.PurpurFurnaceMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class PurpurFurnaceRecipes {
    private PurpurFurnaceRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var pool = new FurnaceRecipePool(PurpurFurnaceMachine.POOL_ID, "tile.novaeng_core.purpur_furance.name", (recipe, experience) -> {
            recipe.durationTicks(12).energy(id("purpur_furance/energy"), 0, 400, 0, 0);
            recipe.onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, finish -> {
                FurnaceExperience.finished(finish, PurpurFurnaceMachine.EXPERIENCE, experience);
                return ProcessResult.SUCCESS;
            });
            return true;
        });
        register(event, pool);
    }
}
