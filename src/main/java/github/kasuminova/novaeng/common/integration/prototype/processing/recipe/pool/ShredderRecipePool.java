package github.kasuminova.novaeng.common.integration.prototype.processing.recipe.pool;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.AEKey;
import ae2.api.stacks.GenericStack;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.importing.ImportedRecipePool;
import com.circulation.prototype_eng.api.recipe.importing.RecipePoolType;
import com.circulation.prototype_eng.api.recipe.importing.ic2.MaceratorRecipePool;
import com.circulation.prototype_eng.api.recipe.importing.nuclearcraft.ManufactoryRecipePool;
import com.circulation.prototype_eng.api.recipe.importing.thermalexpansion.PulverizerRecipePool;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import mekanism.common.recipe.RecipeHandler;
import mekanism.common.recipe.inputs.ItemStackInput;
import mekanism.common.recipe.machines.CrusherRecipe;
import net.minecraft.util.ResourceLocation;

import java.util.List;
import java.util.Map;

/**
 * TE, NC, Mekanism and IC2 input priority, as in the original combined shredder adapter.
 */
public final class ShredderRecipePool extends ImportedRecipePool {
    public ShredderRecipePool(ResourceLocation id, String title) {
        super(id, title, () -> importRecipes(id, title), RecipePoolType.SINGLE_INPUT);
    }

    private ShredderRecipePool(ShredderRecipePool original, List<MachineRecipe> recipes, List<MachineType> machines) {
        super(original, recipes, machines);
    }

    private static List<MachineRecipe> importRecipes(ResourceLocation poolId, String title) {
        var inputs = new ObjectOpenHashSet<AEKey>();
        var recipes = new ObjectArrayList<MachineRecipe>();
        recipes.addAll(new PulverizerRecipePool(child(poolId, "thermal"), title, (recipe, energy, _) ->
            prepare(recipe, inputs, Math.round(energy * 5D))).recipes());
        recipes.addAll(new ManufactoryRecipePool(child(poolId, "nuclearcraft"), title,
            (recipe, _, _, _, _) -> prepare(recipe, inputs, 10_000)).recipes());
        Map<ItemStackInput, CrusherRecipe> crushing = RecipeHandler.Recipe.CRUSHER.get();
        int index = 0;
        for (var source : crushing.values()) {
            var input = source.getInput().ingredient;
            var output = source.getOutput().output;
            if (input.isEmpty() || output.isEmpty()) continue;
            var recipe = new RecipeBuilder(child(poolId, "mekanism/" + index++), 5)
                .addInput(ProcessingSupport.id("item_shredder/resources"), new GenericStack(AEItemKey.of(input), input.getCount()))
                .addOutput(ProcessingSupport.id("item_shredder/resources"), new GenericStack(AEItemKey.of(output), output.getCount()));
            if (prepare(recipe, inputs, 10_000)) recipes.add(recipe.build());
        }
        recipes.addAll(new MaceratorRecipePool(child(poolId, "ic2"), title,
            (recipe, _) -> prepare(recipe, inputs, 10_000)).recipes());
        return recipes;
    }

    private static boolean prepare(RecipeBuilder recipe, ObjectOpenHashSet<AEKey> registered, long energy) {
        var candidates = new ObjectOpenHashSet<AEKey>();
        for (var requirement : recipe.requirements()) {
            if (requirement.type() != RecipeRequirements.RESOURCES) continue;
            var resources = recipe.resources(requirement.id());
            for (var input : resources.inputs()) candidates.add(input.what());
            for (var group : resources.fuzzyInputs()) candidates.addAll(group.candidates());
            for (var group : resources.dynamicInputs()) candidates.addAll(group.displayedCandidates());
        }
        if (candidates.isEmpty()) return false;
        for (var candidate : candidates) if (registered.contains(candidate)) return false;
        registered.addAll(candidates);
        recipe.durationTicks(5);
        recipe.requirements().removeIf(requirement -> requirement.type() == RecipeRequirements.ENERGY);
        recipe.energy(ProcessingSupport.id("item_shredder/energy"), 0, energy, 0, 0);
        return true;
    }

    private static ResourceLocation child(ResourceLocation id, String path) {
        return new ResourceLocation(id.getNamespace(), id.getPath() + "/" + path);
    }

    @Override
    public ShredderRecipePool freeze(List<MachineRecipe> recipes, List<MachineType> machines) {
        return new ShredderRecipePool(this, recipes, machines);
    }
}
