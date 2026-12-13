package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import com.circulation.prototype_eng.api.ResourceKeys;
import com.circulation.prototype_eng.api.recipe.CompositeRecipePool;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.requirement.DynamicInputGroup;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.FuzzyInputGroup;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourcePresenceRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.ECOT7ManaCollectorMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.pool.InheritedRecipePool;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import vazkii.botania.common.block.ModBlocks;

import java.util.List;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.itemInput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.mana;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.taggedItem;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ECOT7ManaCollectorRecipes {
    private static final String TITLE = "tile.novaeng_core.eco-t7.name";
    private static final ResourceLocation RESOURCES = id("eco-t7/resources");

    private ECOT7ManaCollectorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        recipes.add(new RecipeBuilder(id("eco-t7/asgard_mana"), 1200)
            .addRequirement(asgardFlower())
            .addOutputPerTick(RESOURCES, mana(60_000))
            .build());
        var own = new DefaultRecipePool(id("eco-t7/custom"), TITLE, recipes);
        var inherited = InheritedRecipePool.create(ManaCollectorRecipes.pool(), id("eco-t7/mana_collector"), TITLE,
            ECOT7ManaCollectorRecipes::adaptManaCollector);
        register(event, new CompositeRecipePool(ECOT7ManaCollectorMachine.POOL_ID, TITLE, ObjectList.of(own, inherited)));
    }

    private static RecipeRequirement<ResourcePresenceRequirement> asgardFlower() {
        var material = id("eco-t7/asgard_flower");
        var builder = new RecipeBuilder(material, 0);
        itemInput(builder, material, taggedItem(ModBlocks.specialFlower, 0, 1, tag -> tag.setString("type", "asgardandelion")));
        return RecipeRequirements.RESOURCE_PRESENCE.requirement(material,
            new ResourcePresenceRequirement(builder.resources(material)));
    }

    private static void adaptManaCollector(RecipeBuilder builder) {
        for (var requirement : builder.requirements()) {
            if (requirement.type() == RecipeRequirements.ENERGY) {
                var base = (EnergyRequirement) requirement.payload();
                builder.replaceRequirement(RecipeRequirements.ENERGY.requirement(requirement.id(),
                    new EnergyRequirement(Math.multiplyExact(base.input(), 5), Math.multiplyExact(base.inputPerTick(), 5),
                        base.outputPerTick(), base.output(), base.voidExcessOutputs(), base.inputAllocation())));
            } else if (requirement.type() == RecipeRequirements.RESOURCES) {
                builder.replaceRequirement(RecipeRequirements.RESOURCES.requirement(requirement.id(),
                    adaptResources((ResourceRequirement) requirement.payload())));
            } else if (requirement.type() == RecipeRequirements.RESOURCE_PRESENCE) {
                var base = ((ResourcePresenceRequirement) requirement.payload()).resources();
                builder.replaceRequirement(RecipeRequirements.RESOURCE_PRESENCE.requirement(requirement.id(),
                    new ResourcePresenceRequirement(adaptResources(base))));
            }
        }
    }

    private static ResourceRequirement adaptResources(ResourceRequirement base) {
        var fuzzy = new ObjectArrayList<FuzzyInputGroup>(base.fuzzyInputs().size());
        for (var group : base.fuzzyInputs()) {
            fuzzy.add(new FuzzyInputGroup(group.candidates(), group.candidates().getFirst() instanceof AEItemKey
                ? Math.max(1, Math.round(group.amount() * 0.5)) : group.amount()));
        }
        var dynamic = new ObjectArrayList<DynamicInputGroup>(base.dynamicInputs().size());
        for (var group : base.dynamicInputs()) {
            dynamic.add(new DynamicInputGroup(group.matcher(), group.pattern(),
                group.pattern() instanceof AEItemKey ? Math.max(1, Math.round(group.amount() * 0.5)) : group.amount(),
                group.displayedCandidates(), group.maxCandidates(), group.candidateOrder()));
        }
        return new ResourceRequirement(inputs(base.inputs()), inputs(base.inputsPerTick()), outputs(base.outputsPerTick()),
            outputs(base.outputs()), base.voidExcessOutputs(), base.chance(), base.randomOutputs(), fuzzy, dynamic, base.inputAllocation());
    }

    private static List<GenericStack> inputs(List<GenericStack> stacks) {
        if (stacks.isEmpty()) return stacks;
        var result = new ObjectArrayList<GenericStack>(stacks.size());
        for (var stack : stacks) {
            result.add(stack.what() instanceof AEItemKey
                ? new GenericStack(stack.what(), Math.max(1, Math.round(stack.amount() * 0.5))) : stack);
        }
        return result;
    }

    private static List<GenericStack> outputs(List<GenericStack> stacks) {
        if (stacks.isEmpty()) return stacks;
        var manaKey = ResourceKeys.mana();
        var result = new ObjectArrayList<GenericStack>(stacks.size());
        for (var stack : stacks) {
            result.add(stack.what().equals(manaKey)
                ? new GenericStack(stack.what(), Math.multiplyExact(stack.amount(), 5)) : stack);
        }
        return result;
    }
}
