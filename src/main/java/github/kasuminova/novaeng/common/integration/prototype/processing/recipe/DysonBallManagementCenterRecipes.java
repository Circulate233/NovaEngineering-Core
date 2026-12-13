package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.core.definitions.ItemDefinition;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeCheckEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFinishEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeTickEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.DysonBallManagementCenterMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.afterCommit;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.research;
import static github.kasuminova.novaeng.common.integration.prototype.processing.machine.DysonBallManagementCenterMachine.orbit;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.add;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class DysonBallManagementCenterRecipes {
    private DysonBallManagementCenterRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = ObjectList.of(connection(), discard(0, RegistryPackItems.PROGRAMMING_CIRCUIT_0), discard(1, RegistryPackItems.PROGRAMMING_CIRCUIT_A));
        for (var recipe : recipes) research(event, recipe, "dyson_sphere");
        register(event, new DefaultRecipePool(DysonBallManagementCenterMachine.POOL_ID, DysonBallManagementCenterMachine.TITLE, recipes));
    }

    private static MachineRecipe connection() {
        return add(new RecipeBuilder(id("dyson_ball_management_center/connection"), 200)
                .recipeGroups(ObjectSets.singleton(DysonBallManagementCenterMachine.LINK))
                .energy(id("dyson_ball_management_center/energy"), 0, 10_000_000, 0, 0)
                .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> event.phase() != RecipeEvent.Phase.PRE || orbit(event.machine()).keyPresent()
                    ? ProcessResult.SUCCESS : new ProcessResult.Blocked("novaeng.dyson.failed.2"))
                .onEvent(RecipeTickEvent.class, CallbackThread.ASYNC, event -> {
                    var orbit = orbit(event.machine());
                    if (!orbit.keyPresent()) return new ProcessResult.Blocked("novaeng.dyson.failed.2");
                    if (event.phase() == RecipeEvent.Phase.POST) afterCommit(event, orbit::poweredTick);
                    return ProcessResult.SUCCESS;
                }), line("tooltip.novaeng_core.dyson_center"),
            line("novaeng.dyson_ball_management_center.recipe.1"), line("novaeng.dyson_ball_management_center.recipe.2"),
            line("novaeng.dyson_ball_management_center.recipe.3")).build();
    }

    private static MachineRecipe discard(int type, ItemDefinition<?> circuit) {
        return add(new RecipeBuilder(id("dyson_ball_management_center/discard_" + type), 1)
            .recipeGroups(ObjectSets.singleton(DysonBallManagementCenterMachine.CONTROL))
            .addInput(id("dyson_ball_management_center/circuit"), circuit.genericStack(1))
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() != RecipeEvent.Phase.PRE) return ProcessResult.SUCCESS;
                var orbit = orbit(event.machine());
                if (!orbit.online()) return new ProcessResult.Blocked("novaeng.dyson.failed.0");
                return orbit.sails(type) == 0 ? new ProcessResult.Blocked("novaeng.dyson.failed.1") : ProcessResult.SUCCESS;
            })
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() == RecipeEvent.Phase.POST)
                    afterCommit(event, () -> orbit(event.machine()).discard(type));
                return ProcessResult.SUCCESS;
            }), line("novaeng.dyson_ball_management_center.recipe." + (type + 4))).build();
    }
}
