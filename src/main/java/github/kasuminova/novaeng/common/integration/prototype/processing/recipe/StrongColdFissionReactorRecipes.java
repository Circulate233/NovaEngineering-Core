package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.GenericStack;
import ae2.core.definitions.AEBlocks;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeCheckEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFinishEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeTickEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.scanning.RecipeParallelismSelection;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.StrongColdFissionReactorMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import ic2.core.ref.ItemName;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import nc.init.NCItems;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.afterCommit;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.compute;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.energyRate;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.infiniteWater;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.machine.StrongColdFissionReactorMachine.get;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.add;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class StrongColdFissionReactorRecipes {
    private static final ResourceLocation RESOURCES = id("reactor_ic2_2/resources");
    private static final ResourceLocation REACTION = StrongColdFissionReactorMachine.REACTION;
    private static final ResourceLocation COOLANT = StrongColdFissionReactorMachine.COOLANT;

    private StrongColdFissionReactorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        var uranium = fuel("uranium", 1, 80_000);
        ore(uranium, RESOURCES, "dustUranium", 1);
        recipes.add(uranium.build());
        recipes.add(fuel("enriched", 2, 1_700_000).addInput(RESOURCES, item(ItemName.nuclear.getInstance(), 0, 1)).build());
        recipes.add(fuel("mox", 3, 15_000_000).addInput(RESOURCES, item(ItemName.nuclear.getInstance(), 4, 1)).build());
        recipes.add(spent("enriched", 2, 0));
        recipes.add(spent("mox", 3, 1));
        recipes.add(coolant("water", 320));
        recipes.add(coolant("ice", 750));
        recipes.add(coolant("ic2coolant", 2_000));
        recipes.add(coolant("liquid_nitrogen", 9_250));
        recipes.add(coolant("liquid_helium", 9_500));
        recipes.add(coolant("cryotheum", 10_250));
        recipes.add(coolantCycle("infinite_water", 320)
            .addRequirement(presence("reactor_ic2_2/infinite_water", new GenericStack(infiniteWater(), 1), item(AEBlocks.IO_PORT.block(), 0, 1)))
            .build());
        var reaction = reaction();
        recipes.add(reaction);
        compute(event, reaction, 10);
        register(event, new DefaultRecipePool(StrongColdFissionReactorMachine.POOL_ID, StrongColdFissionReactorMachine.TITLE, recipes));
    }

    private static RecipeBuilder cycle(String name, ResourceLocation group) {
        return new RecipeBuilder(id("reactor_ic2_2/" + name), 1).recipeGroups(ObjectSets.singleton(group))
                                                                .parallelismSelection(RecipeParallelismSelection.fixed(1));
    }

    private static RecipeBuilder fuel(String name, int type, int amount) {
        var builder = cycle("load/" + name, REACTION)
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> event.phase() != RecipeEvent.Phase.PRE || get(event.machine()).fuelType() == 0
                ? ProcessResult.SUCCESS : new ProcessResult.Blocked("novaeng.reactor_ic2_2.fuel_loaded"))
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() == RecipeEvent.Phase.POST)
                    afterCommit(event, () -> get(event.machine()).load(type, amount));
                return ProcessResult.SUCCESS;
            });
        return add(builder, line("novaeng.reactor_ic2_2.jei.fuel", amount));
    }

    private static MachineRecipe spent(String name, int type, int meta) {
        return cycle("spent/" + name, REACTION)
            .addOutput(RESOURCES, item(NCItems.depleted_fuel_ic2, meta, 1))
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> {
                var state = get(event.machine());
                return event.phase() != RecipeEvent.Phase.PRE || state.fuel() == 0 && state.fuelType() == type
                    ? ProcessResult.SUCCESS : new ProcessResult.Blocked("novaeng.reactor_ic2_2.spent_unavailable");
            })
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() == RecipeEvent.Phase.POST) afterCommit(event, () -> get(event.machine()).load(0, 0));
                return ProcessResult.SUCCESS;
            }).build();
    }

    private static MachineRecipe coolant(String name, int amount) {
        return coolantCycle(name, amount).addInput(RESOURCES, fluid(name, 50)).build();
    }

    private static RecipeBuilder coolantCycle(String name, int amount) {
        var builder = cycle("coolant/" + name, COOLANT)
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> event.phase() != RecipeEvent.Phase.PRE
                || get(event.machine()).coolant() <= StrongColdFissionReactorMachine.COOLANT_CAPACITY - amount
                ? ProcessResult.SUCCESS : new ProcessResult.Blocked("novaeng.reactor_ic2_2.coolant_full"))
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() == RecipeEvent.Phase.POST)
                    afterCommit(event, () -> get(event.machine()).addCoolant(amount));
                return ProcessResult.SUCCESS;
            });
        return add(builder, line("novaeng.reactor_ic2_2.jei.coolant", amount));
    }

    private static MachineRecipe reaction() {
        var energy = RecipeRequirements.ENERGY.requirement(id("reactor_ic2_2/energy"),
            new EnergyRequirement(0, 0, 500_000, 0, false));
        return add(new RecipeBuilder(id("reactor_ic2_2/fission"), 100).recipeGroups(ObjectSets.singleton(REACTION))
                                                                      .addRequirement(energy).parallelismSelection(RecipeParallelismSelection.fixed(1))
                                                                      .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> {
                                                                          if (event.phase() != RecipeEvent.Phase.PRE)
                                                                              return ProcessResult.SUCCESS;
                                                                          var state = get(event.machine());
                                                                          return state.fuel() > 0 && state.coolant() >= 20_000 ? ProcessResult.SUCCESS
                                                                              : new ProcessResult.Blocked("novaeng.reactor_ic2_2.reaction_unavailable");
                                                                      })
                                                                      .onEvent(RecipeTickEvent.class, CallbackThread.ASYNC, event -> {
                                                                          if (event.phase() != RecipeEvent.Phase.PRE)
                                                                              return ProcessResult.SUCCESS;
                                                                          var state = get(event.machine());
                                                                          if (state.fuel() == 0) {
                                                                              energyRate(event, energy, "fission_rate", -1, 0);
                                                                              return ProcessResult.SUCCESS;
                                                                          }
                                                                          int step = Math.min(state.rate(), Math.min(state.fuel() / 50, state.coolant() / 150));
                                                                          if (step == 0)
                                                                              return new ProcessResult.Blocked("novaeng.reactor_ic2_2.reaction_unavailable");
                                                                          energyRate(event, energy, "fission_rate", -1, 500_000L * step);
                                                                          afterCommit(event, () -> state.burn(step));
                                                                          return ProcessResult.SUCCESS;
                                                                      }), line("novaeng.reactor_ic2_2.jei.speed")).build();
    }
}
