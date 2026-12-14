package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.GenericStack;
import ae2.api.stacks.AEItemKey;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.importing.nuclearcraft.AlloyFurnaceRecipePool;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.LargeMetallurgicalComplexMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import zmaster587.libVulpes.api.material.MaterialRegistry;
import zmaster587.libVulpes.api.material.AllowedProducts;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.oreOutput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.orePresence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class LargeMetallurgicalComplexRecipes {
    private LargeMetallurgicalComplexRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        register(event, new AlloyFurnaceRecipePool(id("large_metallurgical_complex/nuclearcraft"),
            "tile.novaeng_core.large_metallurgical_complex.name", (recipe, _, _, _, extras) -> {
            recipe.durationTicks((int) (40 * ((Number) extras.getFirst()).doubleValue()));
            recipe.requirements().removeIf(requirement -> requirement.type() == RecipeRequirements.ENERGY);
            recipe.energy(id("large_metallurgical_complex/energy"), 0, 10_000, 0, 0);
            return true;
        }));
        var resources = id("large_metallurgical_complex/resources");
        var graphene = new RecipeBuilder(id("large_metallurgical_complex/graphene"), 200)
            .energy(id("large_metallurgical_complex/energy"), 0, 10_000, 0, 0)
            .addRequirement(orePresence("large_metallurgical_complex/copper_plate", "plateCopper", 1))
            .addOutput(resources, RegistryPackItems.GRAPHENE.genericStack(1))
            .addOutput(resources, oreOutput("itemSilicon", 1));
        ore(graphene, resources, "ingotSiliconCarbide", 2);
        var silicon = new RecipeBuilder(id("large_metallurgical_complex/silicon_boule"), 200)
            .energy(id("large_metallurgical_complex/energy"), 0, 10_000, 0, 0)
            .addOutput(resources, new GenericStack(AEItemKey.of(MaterialRegistry.getItemStackFromMaterialAndType("Silicon", AllowedProducts.getProductByName("BOULE"))), 1));
        ore(silicon, resources, "nuggetSilicon", 576);
        register(event, new DefaultRecipePool(LargeMetallurgicalComplexMachine.POOL_ID,
            "tile.novaeng_core.large_metallurgical_complex.name", ObjectArrayList.of(graphene.build(), silicon.build())));
    }
}
