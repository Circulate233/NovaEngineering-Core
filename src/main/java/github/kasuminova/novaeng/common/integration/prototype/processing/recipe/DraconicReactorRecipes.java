package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.GenericStack;
import ae2.core.definitions.ItemDefinition;
import com.brandon3055.draconicevolution.DEFeatures;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFinishEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeOutputEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeStartEvent;
import com.circulation.prototype_eng.api.recipe.scanning.RecipeParallelismSelection;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DraconicReactorState;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.DraconicReactorMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.insane96mcp.progressivebosses.item.ModItems;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class DraconicReactorRecipes {
    private static final String TEXT = "novaeng.draconic_reactor.jei.";
    private static final ResourceLocation RESOURCES = id("draconic_reactor/resources");

    private DraconicReactorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        register(event, new DefaultRecipePool(DraconicReactorMachine.POOL_ID, DraconicReactorMachine.TITLE,
            ObjectList.of(settlement(), start(RegistryPackItems.PROGRAMMING_CIRCUIT_0, false), start(RegistryPackItems.PROGRAMMING_CIRCUIT_A, true), fuel())));
    }

    private static MachineRecipe start(ItemDefinition<?> circuit, boolean fixedRate) {
        var builder = reaction(fixedRate ? "fixed" : "variable", 1)
            .addInput(RESOURCES, circuit.genericStack(1))
            .onEvent(RecipeStartEvent.class, CallbackThread.ASYNC, event -> DraconicReactorState.start(event, fixedRate));
        return RecipeInformation.add(builder, line(TEXT + (fixedRate ? "fixed" : "variable")),
            line(TEXT + "limit"), line(TEXT + "field"), line(TEXT + "energy")).build();
    }

    private static MachineRecipe fuel() {
        var builder = new RecipeBuilder(id("draconic_reactor/fill"), 20)
            .recipeGroups(ObjectSets.singleton(DraconicReactorMachine.FUEL))
            .addInput(RESOURCES, fluid("draconic_metal", 1))
            .onEvent(RecipeStartEvent.class, CallbackThread.ASYNC, DraconicReactorState::checkFuel)
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, DraconicReactorState::receiveFuel);
        return RecipeInformation.add(builder, line(TEXT + "fuel")).build();
    }

    private static MachineRecipe settlement() {
        var chaos = item(DEFeatures.chaosShard, 0, 1);
        var star = item(ModItems.starShard, 0, 16);
        var builder = reaction("settle", 20)
            .addOutput(RESOURCES, chaos)
            .addOutput(RESOURCES, star)
            .onEvent(RecipeStartEvent.class, CallbackThread.ASYNC, DraconicReactorState::checkSettlement)
            .onEvent(RecipeOutputEvent.class, CallbackThread.ASYNC, event -> {
                int amount = DraconicReactorState.get(event.machine()).products();
                event.outputs().clear();
                if (amount > 0) {
                    event.outputs().add(new GenericStack(chaos.what(), amount));
                    event.outputs().add(new GenericStack(star.what(), amount * star.amount()));
                }
            })
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, DraconicReactorState::settle);
        return RecipeInformation.add(builder, line(TEXT + "settle")).build();
    }

    private static RecipeBuilder reaction(String name, int ticks) {
        return new RecipeBuilder(id("draconic_reactor/" + name), ticks)
            .recipeGroups(ObjectSets.singleton(DraconicReactorMachine.REACTION))
            .parallelismSelection(RecipeParallelismSelection.fixed(1));
    }
}
