package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.AEFluidKey;
import ae2.api.stacks.GenericStack;
import ae2.core.definitions.ItemDefinition;
import com.circulation.prototype_eng.api.machine.attribute.AttributeModifier;
import com.circulation.prototype_eng.api.machine.attribute.NumericAttributeModifier;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.overlay.EnergyRequirementPatch;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlayTypes;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlays;
import com.circulation.prototype_eng.api.recipe.overlay.ResourceRequirementPatch;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirementSystem;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirementType;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.SelectiveRequirement;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveContext;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifierDescriptor;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.EnergyCrystalMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class EnergyCrystalRecipes {
    private static final ResourceLocation RESOURCES = id("energy_crystal/resources");
    private static final ResourceLocation ITEM_OUTPUT = id("energy_crystal/item_output");
    private static final ResourceLocation ENERGY = id("energy_crystal/energy");
    private static final ResourceLocation CONSUMPTION_CHANCE = id("energy_crystal/crystal_consumption_chance");
    private static final RecipeRequirementType<Object> MODIFIER_TRIGGER =
        new RecipeRequirementType<>(id("energy_crystal/modifier_trigger"), new RecipeRequirementSystem<>() {
        });

    private EnergyCrystalRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        recipes.add(recipe("energized_fuel_v1_gen", 800, RegistryPackItems.ENERGIZED_FUEL_V1, 250_000_000,
            RegistryPackItems.ENERGIZED_FUEL_DEPLETED_V1));
        recipes.add(recipe("energized_fuel_v2_gen", 600, RegistryPackItems.ENERGIZED_FUEL_V2, 2_500_000_000L,
            RegistryPackItems.ENERGIZED_FUEL_DEPLETED_V2));
        recipes.add(recipe("energized_fuel_v3_gen", 9_000, RegistryPackItems.ENERGIZED_FUEL_V3, 750_000_000,
            RegistryPackItems.ENERGIZED_FUEL_DEPLETED_V3));
        recipes.add(recipe("energized_fuel_v4_gen", 4_500, RegistryPackItems.ENERGIZED_FUEL_V4, 4_000_000_000L,
            RegistryPackItems.ENERGIZED_FUEL_DEPLETED_V4));
        register(event, new DefaultRecipePool(EnergyCrystalMachine.POOL_ID,
            "tile.novaeng_core.energy_crystal.name", recipes));
    }

    private static MachineRecipe recipe(String name, int duration, ItemDefinition<?> input, long outputPerTick, ItemDefinition<?> output) {
        var builder = new RecipeBuilder(id("energy_crystal/" + name), duration)
            .addInput(RESOURCES, input.genericStack(1))
            .addOutput(ITEM_OUTPUT, output.genericStack(1))
            .energy(ENERGY, 0, 0, outputPerTick, 0);
        var resources = builder.resources(RESOURCES);
        builder.replaceRequirement(RecipeRequirements.RESOURCES.requirement(RESOURCES,
            new ResourceRequirement(resources.inputs(), resources.inputsPerTick(), resources.outputsPerTick(),
                resources.outputs(), resources.voidExcessOutputs(), new ResourceChance(100, CONSUMPTION_CHANCE),
                resources.randomOutputs(), resources.fuzzyInputs(), resources.dynamicInputs(), resources.inputAllocation())));

        @SuppressWarnings("unchecked")
        var resourceRequirement = (RecipeRequirement<ResourceRequirement>) builder.requirement(RESOURCES);
        @SuppressWarnings("unchecked")
        var energy = (RecipeRequirement<EnergyRequirement>) builder.requirements().stream()
                                                                   .filter(requirement -> requirement.id().equals(ENERGY)).findFirst().orElseThrow();
        var modifiers = new ObjectArrayList<SelectiveModifierDescriptor>();
        modifiers.add(new SelectiveModifierDescriptor(id("energy_crystal/" + name + "/vacuum_left"), CallbackThread.ASYNC, context ->
            apply(context, name, EnergyCrystalMachine.VACUUM_INPUT_LEFT, 0.9, 1.0, resourceRequirement, energy)));
        modifiers.add(new SelectiveModifierDescriptor(id("energy_crystal/" + name + "/vacuum_right"), CallbackThread.ASYNC, context ->
            apply(context, name, EnergyCrystalMachine.VACUUM_INPUT_RIGHT, 1.35, 1.1, resourceRequirement, energy)));
        modifiers.add(new SelectiveModifierDescriptor(id("energy_crystal/" + name + "/super_input_bus"), CallbackThread.ASYNC, context -> {
            if (!EnergyCrystalMachine.hasModifier(context.machine(), EnergyCrystalMachine.SUPER_INPUT_BUS)) return;
            context.putProcessAttributeModifier(CONSUMPTION_CHANCE,
                new NumericAttributeModifier("crystal_consumption_chance", -0.05, AttributeModifier.Operation.MULTIPLY_TOTAL));
            multiplyEnergyOutput(context, name, energy, 0.9);
        }));
        builder.addRequirement(RecipeRequirements.SELECTIVE.requirement(
            id("energy_crystal/" + name + "/structure_modifiers"),
            new SelectiveRequirement(ObjectLists.singleton(MODIFIER_TRIGGER.requirement(
                id("energy_crystal/" + name + "/modifier_trigger"), new Object())), modifiers)));
        return builder.build();
    }

    private static void apply(SelectiveContext context,
                              String recipe, int hatch, double fluidFactor, double energyFactor,
                              RecipeRequirement<ResourceRequirement> resources,
                              RecipeRequirement<EnergyRequirement> energy) {
        if (!EnergyCrystalMachine.hasModifier(context.machine(), hatch)) return;
        var current = RecipeOverlays.getOrCreate(context.process()).resolve(resources).payload();
        var scaled = new ObjectArrayList<GenericStack>(current.inputs().size());
        for (var stack : current.inputs()) {
            scaled.add(stack.what() instanceof AEFluidKey
                ? new GenericStack(stack.what(), Math.round(stack.amount() * fluidFactor)) : stack);
        }
        context.putRequirementOverlay(resources, "energy_crystal/" + recipe + "/fluid_" + hatch,
            RecipeOverlayTypes.RESOURCE_IO, new ResourceRequirementPatch(scaled, null, null, null, -1));
        if (energyFactor != 1.0) multiplyEnergyOutput(context, recipe, energy, energyFactor);
    }

    private static void multiplyEnergyOutput(SelectiveContext context,
                                             String recipe, RecipeRequirement<EnergyRequirement> energy, double factor) {
        var current = RecipeOverlays.getOrCreate(context.process()).resolve(energy).payload();
        context.putRequirementOverlay(energy, "energy_crystal/" + recipe + "/energy_output/" + factor,
            RecipeOverlayTypes.ENERGY_RATES,
            new EnergyRequirementPatch(-1, Math.round(current.outputPerTick() * factor), -1));
    }
}
