package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.core.definitions.AEItems;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.SimpleRecipePool;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.AlteredLightParticlePolymerizerMachine;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import singulariteam.eternalsingularity.item.EternalSingularityItem;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class AlteredLightParticlePolymerizerRecipes {
    private AlteredLightParticlePolymerizerRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var resources = id("alppm/resources");
        var energy = id("alppm/energy");
        var singularity = new RecipeBuilder(id("alppm/singularity"), 100)
            .addInput(resources, item(AEItems.SINGULARITY.item(), 0, 1))
            .energy(energy, 0, 0, 400_000_000, 0).build();
        var photon = new RecipeBuilder(id("alppm/photon_core"), 16000)
            .addRequirement(RecipeRequirements.RESOURCES.requirement(resources,
                new ResourceRequirement(ObjectLists.singleton(RegistryExtended.PHOTON_CORE_VARIANT.genericStack(1)),
                    ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(), false,
                    new ResourceChance(50, null), null)))
            .energy(energy, 0, 0, 5_000_000_000L, 0).build();
        var eternal = new RecipeBuilder(id("alppm/eternal_singularity"), 12000)
            .addInput(resources, item(EternalSingularityItem.instance, 0, 1))
            .energy(energy, 0, 0, 7_500_000_000L, 0).build();
        register(event, SimpleRecipePool.forRecipes(AlteredLightParticlePolymerizerMachine.POOL_ID,
            "tile.novaeng_core.alppm.name", ObjectArrayList.of(singularity, photon, eternal)));
    }
}
