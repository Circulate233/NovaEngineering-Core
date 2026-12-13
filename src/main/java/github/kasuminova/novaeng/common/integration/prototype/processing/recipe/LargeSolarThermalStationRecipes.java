package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.requirement.EnvironmentConditions;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.LargeSolarThermalStationMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class LargeSolarThermalStationRecipes {
    private static final ResourceLocation ENERGY = id("solar_panel_1/energy");
    private static final ResourceLocation TIME = id("solar_panel_1/time");
    private static final ResourceLocation WEATHER = id("solar_panel_1/weather");
    private static final ResourceLocation HEIGHT = id("solar_panel_1/height");

    private LargeSolarThermalStationRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var clear = EnvironmentConditions.weather(WEATHER, EnvironmentConditions.Weather.CLEAR);
        var aboveClouds = EnvironmentConditions.height(HEIGHT, 230, 319);
        register(event, new DefaultRecipePool(LargeSolarThermalStationMachine.POOL_ID, LargeSolarThermalStationMachine.TITLE,
            ObjectList.of(
                recipe("clear_day", true, clear),
                recipe("clear_night", false, clear),
                recipe("above_clouds_day", true, aboveClouds),
                recipe("above_clouds_night", false, aboveClouds))));
    }

    private static MachineRecipe recipe(String name, boolean daytime, RecipeRequirement<?> condition) {
        return new RecipeBuilder(id("solar_panel_1/" + name), 13_000)
            .addRequirement(EnvironmentConditions.time(TIME, daytime ? 10 : 13_000, daytime ? 12_999 : 23_992))
            .addRequirement(condition)
            .energy(ENERGY, 0, 0, daytime ? 20_000_000 : 10_000_000, 0)
            .build();
    }
}
