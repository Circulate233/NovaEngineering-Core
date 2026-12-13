package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.GenericStack;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.importing.nuclearcraft.ElectrolyzerRecipePool;
import com.circulation.prototype_eng.api.recipe.requirement.DynamicInputGroup;
import com.circulation.prototype_eng.api.recipe.requirement.FuzzyInputGroup;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.LargeElectrolyzerMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.List;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class LargeElectrolyzerRecipes {
    private LargeElectrolyzerRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        register(event, new ElectrolyzerRecipePool(LargeElectrolyzerMachine.POOL_ID, "tile.novaeng_core.large_electrolyzer.name",
            (recipe, _, _, _, extras) -> {
                recipe.durationTicks((int) (80 * ((Number) extras.getFirst()).doubleValue()));
                recipe.requirements().removeIf(requirement -> requirement.type() == RecipeRequirements.ENERGY);
                for (var requirement : recipe.requirements()) {
                    if (requirement.type() == RecipeRequirements.RESOURCES) {
                        var resources = (ResourceRequirement) requirement.payload();
                        var fuzzy = new ObjectArrayList<FuzzyInputGroup>(resources.fuzzyInputs().size());
                        for (var group : resources.fuzzyInputs())
                            fuzzy.add(new FuzzyInputGroup(group.candidates(), Math.multiplyExact(group.amount(), 32)));
                        var dynamic = new ObjectArrayList<DynamicInputGroup>(resources.dynamicInputs().size());
                        for (var group : resources.dynamicInputs())
                            dynamic.add(new DynamicInputGroup(group.matcher(), group.pattern(),
                                Math.multiplyExact(group.amount(), 32), group.displayedCandidates(), group.maxCandidates(), group.candidateOrder()));
                        recipe.replaceRequirement(RecipeRequirements.RESOURCES.requirement(requirement.id(),
                            new ResourceRequirement(scale(resources.inputs()), scale(resources.inputsPerTick()), scale(resources.outputsPerTick()),
                                scale(resources.outputs()), resources.voidExcessOutputs(), resources.chance(), resources.randomOutputs(),
                                fuzzy, dynamic, resources.inputAllocation())));
                    }
                }
                recipe.energy(id("large_electrolyzer/energy"), 0, 2_000_000, 0, 0);
                return true;
            }));
    }

    private static List<GenericStack> scale(List<GenericStack> stacks) {
        if (stacks.isEmpty()) return stacks;
        var scaled = new ObjectArrayList<GenericStack>(stacks.size());
        for (var stack : stacks) scaled.add(new GenericStack(stack.what(), Math.multiplyExact(stack.amount(), 32)));
        return scaled;
    }
}
