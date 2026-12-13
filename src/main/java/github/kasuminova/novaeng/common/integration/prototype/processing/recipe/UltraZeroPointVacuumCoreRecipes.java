package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.UltraZeroPointVacuumCoreMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import mekanism.common.MekanismItems;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class UltraZeroPointVacuumCoreRecipes {
    private static final ResourceLocation RESOURCES = id("ultra_zero_point_vacuum_displacer_core/resources");
    private static final ResourceLocation ENERGY = id("ultra_zero_point_vacuum_displacer_core/energy");

    private UltraZeroPointVacuumCoreRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        recipes.add(new RecipeBuilder(id("ultra_zero_point_vacuum_displacer_core/energized_fuel_v4_zero_point_core_gen"), 14_000)
            .addInput(RESOURCES, fluid("cryotheum", 240_000))
            .addInput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_V4.genericStack(1))
            .addInput(RESOURCES, item(MekanismItems.AntimatterPellet, 0, 1))
            .energy(ENERGY, 0, 0, 20_000_000_000L, 0)
            .addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_DEPLETED_V4.genericStack(1))
            .addOutput(RESOURCES, item(MekanismItems.AntimatterPellet, 0, 8))
            .build());
        register(event, new DefaultRecipePool(UltraZeroPointVacuumCoreMachine.POOL_ID, "tile.novaeng_core.ultra_zero_point_vacuum_displacer_core.name", recipes));
    }
}
