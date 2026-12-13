package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import cofh.thermalexpansion.util.managers.machine.InsolatorManager;
import cofh.thermalfoundation.init.TFItems;
import com.circulation.prototype_eng.api.recipe.CompositeRecipePool;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFinishEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeStartEvent;
import com.circulation.prototype_eng.api.recipe.importing.thermalexpansion.InsolatorRecipePool;
import com.circulation.prototype_eng.api.recipe.importing.thermalexpansion.InsolatorTreeRecipePool;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlayTypes;
import com.circulation.prototype_eng.api.recipe.overlay.ResourceRequirementPatch;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.requirement.EnvironmentConditions;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.RequirementTransaction;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifierDescriptor;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.PROCESS_PARALLELISM;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.recipeModifier;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.machine.PhaseInsolatorMachine.CHARGING;
import static github.kasuminova.novaeng.common.integration.prototype.processing.machine.PhaseInsolatorMachine.CULTIVATION;
import static github.kasuminova.novaeng.common.integration.prototype.processing.machine.PhaseInsolatorMachine.FERTILIZER;
import static github.kasuminova.novaeng.common.integration.prototype.processing.machine.PhaseInsolatorMachine.POOL_ID;
import static github.kasuminova.novaeng.common.integration.prototype.processing.machine.PhaseInsolatorMachine.TITLE;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.add;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class PhaseInsolatorRecipes {
    private static final int CAPACITY = 100_000;
    private static final int CHARGE_PARALLELISM = 1_000;
    private static final int CULTIVATION_PARALLELISM = 32;
    private static final ResourceLocation BOOST = id("phaseinsolator/fertilized");
    private static final ProcessResult CACHE_FULL = new ProcessResult.Blocked("novaeng.processing.fertilizer.full");
    private static final ProcessResult CACHE_LOW = new ProcessResult.Blocked("novaeng.processing.fertilizer.low");

    private PhaseInsolatorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var charging = new ObjectArrayList<MachineRecipe>(3);
        for (int quality = 0; quality < 3; quality++) {
            charging.add(charge(quality).build());
        }
        register(event, new CompositeRecipePool(POOL_ID, TITLE, ObjectList.of(
            new DefaultRecipePool(CHARGING, TITLE, charging),
            new InsolatorRecipePool(id("phaseinsolator/day/plants"), TITLE,
                (recipe, energy, _, _, fertilizer) -> cultivate(recipe, energy, fertilizer, true)),
            new InsolatorTreeRecipePool(id("phaseinsolator/day/trees"), TITLE,
                (recipe, energy, _, _, fertilizer) -> cultivate(recipe, energy, fertilizer, true)),
            new InsolatorRecipePool(id("phaseinsolator/night/plants"), TITLE,
                (recipe, energy, _, _, fertilizer) -> cultivate(recipe, energy, fertilizer, false)),
            new InsolatorTreeRecipePool(id("phaseinsolator/night/trees"), TITLE,
                (recipe, energy, _, _, fertilizer) -> cultivate(recipe, energy, fertilizer, false)))));
    }

    private static RecipeBuilder charge(int quality) {
        return add(new RecipeBuilder(id("phaseinsolator/charge/" + quality), 5)
            .recipeGroups(ObjectLists.singleton(CHARGING))
            .addInput(id("phaseinsolator/fertilizer_input"), item(TFItems.itemFertilizer, quality, 3 - quality))
            .parallelismSelection(process -> {
                int available = CAPACITY - process.owner().components().get(FERTILIZER).amount();
                process.attributes().setResolvedBase(PROCESS_PARALLELISM, Math.clamp(available, 1, CHARGE_PARALLELISM));
            })
            .onEvent(RecipeStartEvent.class, CallbackThread.ASYNC, event -> {
                if (event.machine().components().get(FERTILIZER).amount() + event.parallelism() > CAPACITY)
                    return CACHE_FULL;
                return ProcessResult.SUCCESS;
            })
            .onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, event -> {
                changeFertilizer(event, event.parallelism());
                return ProcessResult.SUCCESS;
            }), line("novaeng.phaseinsolator.jei.charge"));
    }

    private static boolean cultivate(RecipeBuilder recipe, int sourceEnergy, boolean hasFertilizer, boolean daytime) {
        recipe.durationTicks(Math.max(1, Math.round(sourceEnergy / 20F * 0.09F)))
              .recipeGroups(ObjectLists.singleton(CULTIVATION))
              .maxConcurrentThreads(1)
              .parallelismSelection(process -> {
                  int amount = process.owner().components().get(FERTILIZER).amount();
                  process.attributes().setResolvedBase(BOOST, amount > 0 ? 1 : 0);
                  process.attributes().setResolvedBase(PROCESS_PARALLELISM, Math.clamp(amount, 1, CULTIVATION_PARALLELISM));
              })
              .addRequirement(daytime ? EnvironmentConditions.day(id("phaseinsolator/day"))
                  : EnvironmentConditions.night(id("phaseinsolator/night")))
              .onEvent(RecipeStartEvent.class, CallbackThread.ASYNC, event -> {
                  if (event.process().attributes().value(BOOST, 0) == 0) {
                      return ProcessResult.SUCCESS;
                  }
                  if (event.machine().components().get(FERTILIZER).amount() < event.parallelism()) return CACHE_LOW;
                  changeFertilizer(event, -event.parallelism());
                  return ProcessResult.SUCCESS;
              })
              .addRequirement(presence("phaseinsolator/bootes", RegistryPackItems.BOOTES_STAR_MAP.genericStack(1)));
        if (daytime) {
            recipe.addRequirement(presence("phaseinsolator/horologium", RegistryPackItems.HOROLOGIUM_STAR_MAP.genericStack(1)));
        }

        // The source's fertilizer slot is supplied by the controller's separate charging recipe.
        recipe.requirements().removeIf(requirement -> requirement.type() == RecipeRequirements.ENERGY);
        var requirements = recipe.requirements();
        var boosts = new ObjectArrayList<OutputBoost>(2);
        for (int index = 0; index < requirements.size(); index++) {
            var requirement = requirements.get(index);
            if (!(requirement.payload() instanceof ResourceRequirement resources)) continue;
            var inputs = resources.dynamicInputs();
            if (hasFertilizer && inputs.size() == 2) {
                var primary = ((AEItemKey) inputs.getFirst().pattern()).toStack();
                boolean fertilizerFirst = primary.getItem() == Items.GLOWSTONE_DUST || InsolatorManager.isItemFertilizer(primary);
                resources = new ResourceRequirement(resources.inputs(), resources.inputsPerTick(), resources.outputsPerTick(),
                    resources.outputs(), resources.voidExcessOutputs(), resources.chance(), resources.randomOutputs(),
                    resources.fuzzyInputs(), ObjectLists.singleton(inputs.get(fertilizerFirst ? 1 : 0)), resources.inputAllocation());
            }
            var resource = RecipeRequirements.RESOURCES.requirement(requirement.id(), resources);
            requirements.set(index, resource);
            if (!resources.outputs().isEmpty()) {
                var outputs = new ObjectArrayList<GenericStack>(resources.outputs().size());
                for (var output : resources.outputs())
                    outputs.add(new GenericStack(output.what(), 3 * output.amount()));
                boosts.add(new OutputBoost(resource, new ResourceRequirementPatch(null, null, null, outputs, -1)));
            }
        }
        recipe.energy(id("phaseinsolator/energy"), 0, 20_000, 0, 0)
              .addRequirement(recipeModifier("phaseinsolator/boost", new SelectiveModifierDescriptor(BOOST, CallbackThread.ASYNC, context -> {
                  if (context.process().attributes().value(BOOST, 0) == 0) return;
                  context.mulProcessSpeed(BOOST.toString(), 2);
                  for (var output : boosts) {
                      context.putRequirementOverlay(output.requirement, BOOST.toString(), RecipeOverlayTypes.RESOURCE_IO, output.patch);
                  }
              })));
        add(recipe, line("novaeng.phaseinsolator.jei.fertilizer", CULTIVATION_PARALLELISM));
        return true;
    }

    private static void changeFertilizer(RecipeEvent event, int delta) {
        var cache = event.machine().components().get(FERTILIZER);
        event.addTransaction(new RequirementTransaction() {
            private boolean committed;

            @Override
            public ProcessResult result() {
                return ProcessResult.SUCCESS;
            }

            @Override
            public void commit() {
                cache.change(delta);
                committed = true;
            }

            @Override
            public void rollback() {
                if (committed) cache.change(-delta);
            }
        });
    }

    private record OutputBoost(RecipeRequirement<ResourceRequirement> requirement, ResourceRequirementPatch patch) {
    }
}
