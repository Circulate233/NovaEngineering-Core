package github.kasuminova.novaeng.common.integration.prototype.processing.recipe.pool;

import ae2.core.definitions.ItemDefinition;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipePool;
import com.circulation.prototype_eng.api.recipe.SimpleRecipePool;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

public final class EnergyCrystalFuelRecipePool {
    private static RecipePool pool;

    private EnergyCrystalFuelRecipePool() {
    }

    public static RecipePool pool() {
        if (pool != null) return pool;
        var recipes = new ObjectArrayList<MachineRecipe>();
        addFuel(recipes, 1, RegistryPackItems.ENERGIZED_FUEL_V1, RegistryPackItems.ENERGIZED_FUEL_DEPLETED_V1, 800, 250_000_000L);
        addFuel(recipes, 2, RegistryPackItems.ENERGIZED_FUEL_V2, RegistryPackItems.ENERGIZED_FUEL_DEPLETED_V2, 600, 2_500_000_000L);
        addFuel(recipes, 3, RegistryPackItems.ENERGIZED_FUEL_V3, RegistryPackItems.ENERGIZED_FUEL_DEPLETED_V3, 9000, 750_000_000L);
        addFuel(recipes, 4, RegistryPackItems.ENERGIZED_FUEL_V4, RegistryPackItems.ENERGIZED_FUEL_DEPLETED_V4, 4500, 4_000_000_000L);
        return pool = SimpleRecipePool.forRecipes(id("energy_crystal/fuels"),
            "tile.novaeng_core.energy_crystal_2.name", recipes);
    }

    private static void addFuel(ObjectArrayList<MachineRecipe> recipes, int tier, ItemDefinition<?> fuel, ItemDefinition<?> depleted, int duration, long energy) {
        recipes.add(new RecipeBuilder(id("energy_crystal/fuel_" + tier), duration)
            .addInput(id("energy_crystal/fuel"), fuel.genericStack(1))
            .energy(id("energy_crystal/energy"), 0, 0, energy, 0)
            .addOutput(id("energy_crystal/depleted"), depleted.genericStack(1))
            .build());
    }

    public static void adapt(RecipeBuilder builder, double durationFactor, double energyFactor, double outputChanceFactor) {
        builder.durationTicks(Math.max(1, (int) (builder.durationTicks() * durationFactor)));
        for (var requirement : builder.requirements()) {
            if (requirement.type() == RecipeRequirements.ENERGY) {
                var base = (EnergyRequirement) requirement.payload();
                builder.energy(requirement.id(), base.input(), base.inputPerTick(),
                    Math.round(base.outputPerTick() * energyFactor), Math.round(base.output() * energyFactor));
            } else if (requirement.type() == RecipeRequirements.RESOURCES) {
                var base = (ResourceRequirement) requirement.payload();
                if (base.outputs().isEmpty()) continue;
                builder.replaceRequirement(RecipeRequirements.RESOURCES.requirement(requirement.id(),
                    new ResourceRequirement(base.inputs(), base.inputsPerTick(), base.outputsPerTick(), base.outputs(),
                        base.voidExcessOutputs(), new ResourceChance(Math.min(100, base.chance().percent() * outputChanceFactor),
                        base.chance().attribute()), base.randomOutputs(), base.fuzzyInputs(), base.dynamicInputs(), base.inputAllocation())));
            }
        }
    }
}
