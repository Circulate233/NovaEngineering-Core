package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.UltraZeroPointVacuumCasingMachine;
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
public final class UltraZeroPointVacuumCasingRecipes {
    private static final ResourceLocation RESOURCES = id("ultra_zero_point_vacuum_displacer_casing/resources");
    private static final ResourceLocation ENERGY = id("ultra_zero_point_vacuum_displacer_casing/energy");

    private UltraZeroPointVacuumCasingRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        recipes.add(new RecipeBuilder(id("ultra_zero_point_vacuum_displacer_casing/energized_fuel_v4_zero_point_casing_gen"), 14_000)
            .addInput(RESOURCES, fluid("cryotheum", 200_000))
            .addInput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_V4.genericStack(1))
            .addInput(RESOURCES, item(MekanismItems.AntimatterPellet, 0, 1))
            .energy(ENERGY, 0, 0, 40_000_000_000L, 0)
            .addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_DEPLETED_V4.genericStack(1))
            .addOutput(RESOURCES, item(MekanismItems.AntimatterPellet, 0, 32))
            .build());
        register(event, new DefaultRecipePool(UltraZeroPointVacuumCasingMachine.POOL_ID, "tile.novaeng_core.ultra_zero_point_vacuum_displacer_casing.name", recipes));
    }
}
