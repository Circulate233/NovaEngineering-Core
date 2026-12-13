package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.GenericStack;
import ae2.core.definitions.ItemDefinition;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeCheckEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFailureEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFinishEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeOutputEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeStartEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeTickEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.recipe.scanning.RecipeParallelismSelection;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.ECOY7MatterGeneratorMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.ECOY7MatterGeneratorMachine.Capacitor;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.afterCommit;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.chancedInput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.compute;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.energyRate;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.singleTickOutput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.machine.ECOY7MatterGeneratorMachine.get;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.add;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ECOY7MatterGeneratorRecipes {
    private static final ResourceLocation RESOURCES = id("eco_y7/resources");
    private static final ResourceLocation ENERGY = id("eco_y7/energy");

    private ECOY7MatterGeneratorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        for (var capacitor : Capacitor.values()) {
            recipes.add(install(capacitor));
            recipes.add(remove(capacitor));
        }
        addCrystal(event, recipes, RegistryPackItems.UU_CRYSTAL_1, 1, 1, 4);
        addCrystal(event, recipes, RegistryPackItems.UU_CRYSTAL_2, 2, 2.5, 2);
        addCrystal(event, recipes, RegistryPackItems.UU_CRYSTAL_3, 3, 10, 0);
        register(event, new DefaultRecipePool(ECOY7MatterGeneratorMachine.POOL_ID, ECOY7MatterGeneratorMachine.TITLE, recipes));
    }

    private static void addCrystal(RecipeRegistrationEvent event, ObjectArrayList<MachineRecipe> recipes,
                                   ItemDefinition<?> crystal, int tier, double efficiency, double consumption) {
        var material = crystal.genericStack(1);
        var pulse = pulse(tier, efficiency)
            .addRequirement(consumption == 0 ? presence("eco_y7/crystal", material) : chancedInput(id("eco_y7/crystal"), material, consumption * 5))
            .build();
        var field = field(tier, efficiency)
            .addRequirement(consumption == 0 ? presence("eco_y7/crystal", material) : chancedInput(id("eco_y7/crystal"), material, consumption))
            .build();
        recipes.add(pulse);
        recipes.add(field);
        compute(event, pulse, 100 * efficiency);
        compute(event, field, 150 * efficiency);
    }

    private static RecipeBuilder pulse(int tier, double efficiency) {
        long rate = (long) (100_000_000 * efficiency);
        long baseYield = (long) (5 * efficiency);
        var power = RecipeRequirements.ENERGY.requirement(ENERGY, new EnergyRequirement(0, rate, 0, 0, false));
        var crystalloid = fluid("crystalloid", baseYield);
        return add(cycle("pulse_" + tier, (int) (1_000 / efficiency))
            .addRequirement(power).addOutput(RESOURCES, crystalloid)
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> check(event, false, efficiency))
            .onEvent(RecipeTickEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() != RecipeEvent.Phase.PRE) return ProcessResult.SUCCESS;
                var state = get(event.machine());
                var cap = state.capacitor();
                if (cap == null || state.removal() || state.overload() != 0) {
                    return new ProcessResult.Failure("novaeng.eco_y7.mode_unavailable");
                }
                long energy = Math.round(rate * cap.efficiency * state.hatchEnergy());
                energyRate(event, power, "pulse_input", energy, -1);
                afterCommit(event, () -> state.track(0, state.fractionalOutput(), energy, 0));
                return ProcessResult.SUCCESS;
            })
            .onEvent(RecipeOutputEvent.class, CallbackThread.ASYNC, event -> {
                var state = get(event.process().owner());
                var cap = state.capacitor();
                event.outputs().clear();
                if (cap != null) {
                    long amount = (long) (baseYield * cap.efficiency * state.hatchYield());
                    if (amount > 0) event.outputs().add(new GenericStack(crystalloid.what(), amount));
                }
            })
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() == RecipeEvent.Phase.POST)
                    afterCommit(event, () -> get(event.machine()).wear((int) (efficiency * 1.5)));
                return ProcessResult.SUCCESS;
            }), line("novaeng.eco_y7.jei.pulse"));
    }

    private static RecipeBuilder field(int tier, double efficiency) {
        long rate = (long) (150_000_000 * efficiency);
        var power = RecipeRequirements.ENERGY.requirement(ENERGY, new EnergyRequirement(0, rate, 0, 0, false));
        var crystalloid = fluid("crystalloid", 1);
        var output = RecipeRequirements.RESOURCES.requirement(RESOURCES,
            new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.singleton(crystalloid), ObjectLists.emptyList(), false));
        return add(cycle("energy_field_" + tier, 100)
            .addRequirement(power).addRequirement(output)
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> check(event, true, efficiency))
            .onEvent(RecipeTickEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() != RecipeEvent.Phase.PRE) return ProcessResult.SUCCESS;
                var state = get(event.machine());
                var cap = state.capacitor();
                int overload = state.overload();
                if (overload == 0 || cap == null) return new ProcessResult.Failure("novaeng.eco_y7.mode_unavailable");
                var random = ThreadLocalRandom.current();
                double strength = state.field();
                double multiplier = Math.max(strength * cap.efficiency, 1);
                double nextStrength = strength;
                if (strength > overload + .005) {
                    multiplier = 0;
                    nextStrength -= random.nextDouble(.0001, .001) * efficiency;
                } else if (strength >= overload) {
                    multiplier *= .5;
                } else {
                    nextStrength += random.nextDouble(.00001, .00025) * efficiency;
                }
                double actual = efficiency * strength * cap.efficiency * state.hatchYield() / 4;
                double accrued = state.fractionalOutput() + actual;
                long amount = (long) accrued;
                long energy = Math.round(rate * multiplier * state.hatchEnergy());
                energyRate(event, power, "field_energy", energy, -1);
                singleTickOutput(event, output, "field_output", crystalloid, amount);
                double updatedStrength = nextStrength;
                int wear = random.nextDouble() <= .01 * overload ? (int) (efficiency * Math.max(1, strength)) : 0;
                afterCommit(event, () -> {
                    state.track(updatedStrength, accrued - amount, energy, actual);
                    if (wear > 0) state.wear(wear);
                });
                return ProcessResult.SUCCESS;
            })
            .onEvent(RecipeFailureEvent.class, CallbackThread.ASYNC, event -> {
                var state = get(event.machine());
                var cap = state.capacitor();
                if (event.canChangeProgress() && cap != null && state.field() > 0) {
                    int wear = (int) (cap.durability * .03 * Math.max(1, state.field()));
                    state.track(0, state.fractionalOutput(), 0, 0);
                    state.wear(wear);
                }
                return ProcessResult.SUCCESS;
            }), line("novaeng.eco_y7.jei.field"));
    }

    private static ProcessResult check(RecipeCheckEvent event, boolean field, double efficiency) {
        if (event.phase() != RecipeEvent.Phase.PRE) return ProcessResult.SUCCESS;
        var state = get(event.machine());
        if (state.removal() || (state.overload() > 0) != field) {
            return new ProcessResult.Blocked("novaeng.eco_y7.mode_unavailable");
        }
        if (state.capacitor() == null || state.durability() < efficiency * 100) {
            return new ProcessResult.Blocked("novaeng.eco_y7.capacitor_missing");
        }
        return ProcessResult.SUCCESS;
    }

    private static RecipeBuilder cycle(String name, int ticks) {
        return new RecipeBuilder(id("eco_y7/" + name), ticks).parallelismSelection(RecipeParallelismSelection.fixed(1));
    }

    private static MachineRecipe install(Capacitor cap) {
        var builder = cycle("capacitor/install_" + cap.name().toLowerCase(Locale.ROOT), 100)
            .energy(ENERGY, 0, 100_000, 0, 0).addInput(RESOURCES, item(cap.item, cap.meta, 4))
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> event.phase() != RecipeEvent.Phase.PRE
                || !get(event.machine()).removal() && get(event.machine()).durability() < 1_000
                ? ProcessResult.SUCCESS : new ProcessResult.Blocked("novaeng.eco_y7.capacitor_active"))
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() == RecipeEvent.Phase.POST)
                    afterCommit(event, () -> get(event.machine()).install(cap));
                return ProcessResult.SUCCESS;
            });
        return add(builder, line("novaeng.eco_y7.gui.capacitor", cap.efficiency, cap.durability, cap.durability)).build();
    }

    private static MachineRecipe remove(Capacitor cap) {
        var material = item(cap.item, cap.meta, 4);
        return add(cycle("capacitor/remove_" + cap.name().toLowerCase(Locale.ROOT), 100)
            .energy(ENERGY, 0, 100_000, 0, 0).addOutput(RESOURCES, material)
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() != RecipeEvent.Phase.PRE) return ProcessResult.SUCCESS;
                var state = get(event.machine());
                return state.removal() && state.capacitor() == cap && state.durability() >= cap.durability / 4
                    ? ProcessResult.SUCCESS : new ProcessResult.Blocked("novaeng.eco_y7.mode_unavailable");
            })
            .onEvent(RecipeStartEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() == RecipeEvent.Phase.POST) {
                    var state = get(event.machine());
                    afterCommit(event, () -> state.track(0, state.fractionalOutput(), 0, 0));
                }
                return ProcessResult.SUCCESS;
            })
            .onEvent(RecipeOutputEvent.class, CallbackThread.ASYNC, event -> {
                var state = get(event.process().owner());
                long count = state.durability() * 4L / cap.durability;
                event.outputs().clear();
                if (count > 0) event.outputs().add(new GenericStack(material.what(), count));
            })
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> {
                if (event.phase() == RecipeEvent.Phase.POST) {
                    var state = get(event.machine());
                    int amount = state.durability() / (cap.durability / 4);
                    afterCommit(event, () -> state.wear(amount * cap.durability / 4));
                }
                return ProcessResult.SUCCESS;
            }), line("novaeng.eco_y7.jei.remove")).build();
    }
}
