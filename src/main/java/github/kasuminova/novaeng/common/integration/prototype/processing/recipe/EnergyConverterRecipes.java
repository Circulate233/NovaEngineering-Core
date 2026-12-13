package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.SimpleRecipePool;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.EnergyConverterMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class EnergyConverterRecipes {
    private static final ResourceLocation RESOURCES = id("energy_converter/resources");
    private static final ResourceLocation ENERGY = id("energy_converter/energy");
    private static RecipePool pool;

    private EnergyConverterRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        register(event, pool());
    }

    public static RecipePool pool() {
        if (pool != null) return pool;
        var recipes = new ObjectArrayList<MachineRecipe>();
        recipes.add(new RecipeBuilder(id("energy_converter/mode_a"), 1000)
            .addRequirement(presence("energy_converter/circuit", RegistryPackItems.PROGRAMMING_CIRCUIT_A.genericStack(1)))
            .addInput(RESOURCES, fluid("liquid_energy", 1))
            .energy(ENERGY, 0, 0, 5000000L, 0)
            .build());
        recipes.add(new RecipeBuilder(id("energy_converter/mode_b"), 100)
            .addRequirement(presence("energy_converter/circuit", RegistryPackItems.PROGRAMMING_CIRCUIT_B.genericStack(1)))
            .addInput(RESOURCES, fluid("liquid_energy", 1))
            .energy(ENERGY, 0, 0, 50000000L, 0)
            .build());
        recipes.add(new RecipeBuilder(id("energy_converter/mode_c"), 10)
            .addRequirement(presence("energy_converter/circuit", RegistryPackItems.PROGRAMMING_CIRCUIT_C.genericStack(1)))
            .addInput(RESOURCES, fluid("liquid_energy", 1))
            .energy(ENERGY, 0, 0, 500000000L, 0)
            .build());
        recipes.add(new RecipeBuilder(id("energy_converter/mode_d"), 1)
            .addRequirement(presence("energy_converter/circuit", RegistryPackItems.PROGRAMMING_CIRCUIT_D.genericStack(1)))
            .addInput(RESOURCES, fluid("liquid_energy", 1))
            .energy(ENERGY, 0, 0, 5000000000L, 0)
            .build());
        return pool = SimpleRecipePool.forRecipes(EnergyConverterMachine.POOL_ID, "tile.novaeng_core.energy_converter.name", recipes);
    }
}
