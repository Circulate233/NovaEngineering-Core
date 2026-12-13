package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.CompositeRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.SimpleRecipePool;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.EnergyConversionStationMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.pool.InheritedRecipePool;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class EnergyConversionStationRecipes {
    private static final ResourceLocation RESOURCES = id("energy_conversion_station/resources");
    private static final ResourceLocation ENERGY = id("energy_conversion_station/energy");

    private EnergyConversionStationRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        recipes.add(new RecipeBuilder(id("energy_conversion_station/mode_e"), 10)
            .addRequirement(presence("energy_conversion_station/circuit", RegistryPackItems.PROGRAMMING_CIRCUIT_E.genericStack(1)))
            .addInput(RESOURCES, fluid("liquid_energy", 10))
            .energy(ENERGY, 0, 0, 5000000000L, 0)
            .build());
        recipes.add(new RecipeBuilder(id("energy_conversion_station/mode_f"), 10)
            .addRequirement(presence("energy_conversion_station/circuit", RegistryPackItems.PROGRAMMING_CIRCUIT_F.genericStack(1)))
            .addInput(RESOURCES, fluid("liquid_energy", 100))
            .energy(ENERGY, 0, 0, 50000000000L, 0)
            .build());
        String title = "tile.novaeng_core.energy_conversion_station.name";
        var own = SimpleRecipePool.forRecipes(id("energy_conversion_station/custom"), title, recipes);
        var inherited = InheritedRecipePool.create(EnergyConverterRecipes.pool(),
            id("energy_conversion_station/energy_converter"), title, _ -> {
            });
        register(event, new CompositeRecipePool(EnergyConversionStationMachine.POOL_ID, title,
            ObjectList.of(own, inherited)));
    }
}
