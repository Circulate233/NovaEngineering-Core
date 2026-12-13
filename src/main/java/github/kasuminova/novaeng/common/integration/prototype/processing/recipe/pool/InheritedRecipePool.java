package github.kasuminova.novaeng.common.integration.prototype.processing.recipe.pool;

import com.circulation.prototype_eng.api.recipe.CompositeRecipePool;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipePool;
import com.circulation.prototype_eng.api.recipe.SimpleRecipePool;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.ResourceLocation;

import java.util.function.Consumer;

public final class InheritedRecipePool {
    private InheritedRecipePool() {
    }

    public static RecipePool create(RecipePool source, ResourceLocation id, String title, Consumer<RecipeBuilder> adapter) {
        if (source instanceof CompositeRecipePool composite) {
            var children = new ObjectArrayList<RecipePool>(composite.pools().size());
            for (var sourceChild : composite.pools()) {
                children.add(create(sourceChild, nestedId(id, sourceChild.id()), title, adapter));
            }
            return new CompositeRecipePool(id, title, children);
        }

        var sourceRecipes = source.recipes();
        var recipes = new ObjectArrayList<MachineRecipe>(sourceRecipes.size());
        for (var sourceRecipe : sourceRecipes) {
            var builder = RecipeBuilder.from(sourceRecipe);
            adapter.accept(builder);
            var adapted = builder.build();
            recipes.add(new MachineRecipe(nestedId(id, sourceRecipe.id()), adapted.durationTicks(),
                adapted.orderedRequirements(), adapted.recipeGroups(), adapted.maxConcurrentThreads(),
                adapted.parallelismSelection(), adapted.resultEvents(), adapted.events()));
        }

        if (source instanceof SimpleRecipePool) {
            return SimpleRecipePool.forRecipes(id, title, recipes);
        }
        return new DefaultRecipePool(id, title, recipes);
    }

    private static ResourceLocation nestedId(ResourceLocation parent, ResourceLocation source) {
        return new ResourceLocation(parent.getNamespace(), parent.getPath() + "/" + source.getNamespace() + "/" + source.getPath());
    }
}
