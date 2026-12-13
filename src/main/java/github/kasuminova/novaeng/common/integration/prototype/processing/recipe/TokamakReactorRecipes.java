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
import com.circulation.prototype_eng.api.recipe.scanning.RecipeParallelismSelection;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.TokamakReactorMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.afterCommit;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.compute;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.machine.TokamakReactorMachine.IGNITION;
import static github.kasuminova.novaeng.common.integration.prototype.processing.machine.TokamakReactorMachine.LIMIT;
import static github.kasuminova.novaeng.common.integration.prototype.processing.machine.TokamakReactorMachine.get;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.add;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class TokamakReactorRecipes {
    private static final ResourceLocation RESOURCES = id("tokmak_reactor/fusion_fuel");
    private static final ResourceLocation ENERGY = id("tokmak_reactor/energy");

    private TokamakReactorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>(7);
        recipes.add(heating());
        for (var grade : Grade.values()) {
            var electricity = fusion(grade, false);
            var liquid = fusion(grade, true);
            recipes.add(electricity);
            recipes.add(liquid);
            compute(event, electricity, 50);
            compute(event, liquid, 100);
        }
        register(event, new DefaultRecipePool(TokamakReactorMachine.POOL_ID, TokamakReactorMachine.TITLE, recipes));
    }

    private static MachineRecipe heating() {
        return add(new RecipeBuilder(id("tokmak_reactor/ignition"), 1)
            .recipeGroups(ObjectSets.singleton(TokamakReactorMachine.HEATING))
            .parallelismSelection(RecipeParallelismSelection.fixed(1)).energy(ENERGY, 0, 4_000_000, 0, 0)
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> event.phase() != RecipeEvent.Phase.PRE || get(event.machine()).temperature() < IGNITION
                ? ProcessResult.SUCCESS : new ProcessResult.Blocked("novaeng.tokmak_reactor.ready"))
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() == RecipeEvent.Phase.POST) afterCommit(event, get(event.machine())::warm);
                return ProcessResult.SUCCESS;
            }), line("novaeng.tokmak_reactor.jei.heating")).build();
    }

    private static MachineRecipe fusion(Grade grade, boolean liquid) {
        var builder = new RecipeBuilder(id("tokmak_reactor/" + (liquid ? "liquid_" : "energy_") + grade.circuit), 40)
            .recipeGroups(ObjectSets.singleton(TokamakReactorMachine.REACTION))
            .addRequirement(presence("tokmak_reactor/circuits", item(liquid ? RegistryPackItems.PROGRAMMING_CIRCUIT_D : RegistryPackItems.PROGRAMMING_CIRCUIT_C, 0, 1),
                item(grade.circuitItem, 0, 1)))
            .addInput(RESOURCES, fluid("liquidfusionfuel", 6_250))
            .addOutput(RESOURCES, fluid("plasma", 200L * grade.yield))
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> event.phase() != RecipeEvent.Phase.PRE || get(event.machine()).temperature() >= IGNITION
                ? ProcessResult.SUCCESS : new ProcessResult.Blocked("novaeng.tokmak_reactor.cold"))
            .onEvent(RecipeTickEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() == RecipeEvent.Phase.POST) {
                    var core = get(event.machine());
                    int parallelism = event.parallelism();
                    afterCommit(event, () -> core.fuse(parallelism));
                }
                return ProcessResult.SUCCESS;
            });
        if (grade != Grade.STANDARD) builder.addInput(RESOURCES, fluid("jfh", 20));
        if (grade == Grade.HELIUM) builder.addInput(RESOURCES, fluid("helium_3", 500));
        if (liquid) builder.addOutput(RESOURCES, fluid("liquid_energy", grade.yield));
        else builder.energy(ENERGY, 0, 0, 125_000_000L * grade.yield, 0);
        return add(builder, line("novaeng.tokmak_reactor.jei.range", IGNITION, LIMIT)).build();
    }

    private enum Grade {
        STANDARD("0", 1, RegistryPackItems.PROGRAMMING_CIRCUIT_0),
        EXCITED("a", 4, RegistryPackItems.PROGRAMMING_CIRCUIT_A),
        HELIUM("b", 8, RegistryPackItems.PROGRAMMING_CIRCUIT_B);

        private final String circuit;
        private final int yield;
        private final ItemDefinition<? extends Item> circuitItem;

        Grade(String circuit, int yield, ItemDefinition<? extends Item> circuitItem) {
            this.circuit = circuit;
            this.yield = yield;
            this.circuitItem = circuitItem;
        }
    }
}
