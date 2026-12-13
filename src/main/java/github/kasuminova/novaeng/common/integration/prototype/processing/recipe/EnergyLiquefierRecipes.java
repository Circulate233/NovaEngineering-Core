package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.core.definitions.ItemDefinition;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.scanning.RecipeParallelismSelection;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.EnergyLiquefierMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class EnergyLiquefierRecipes {
    private EnergyLiquefierRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        register(event, new DefaultRecipePool(EnergyLiquefierMachine.POOL_ID, EnergyLiquefierMachine.TITLE, ObjectList.of(
            mode("d", RegistryPackItems.PROGRAMMING_CIRCUIT_D, 1, 5_000_000_000L),
            mode("c", RegistryPackItems.PROGRAMMING_CIRCUIT_C, 5, 1_000_000_000),
            mode("b", RegistryPackItems.PROGRAMMING_CIRCUIT_B, 20, 250_000_000),
            mode("a", RegistryPackItems.PROGRAMMING_CIRCUIT_A, 50, 100_000_000))));
    }

    private static MachineRecipe mode(String name, ItemDefinition<?> circuit, int duration, long energyPerTick) {
        return new RecipeBuilder(id("energy_liquefier/mode_" + name), duration)
            .addRequirement(presence("energy_liquefier/circuit", circuit.genericStack(1)))
            .energy(id("energy_liquefier/energy"), 0, energyPerTick, 0, 0)
            .addOutput(id("energy_liquefier/liquid_energy"), fluid("liquid_energy", 1))
            .parallelismSelection(RecipeParallelismSelection.fixed(1))
            .build();
    }
}
