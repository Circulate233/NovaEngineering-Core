package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.requirement.EnvironmentConditions;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.SolarThermalStationMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class SolarThermalStationRecipes {
    private static final ResourceLocation ENERGY = id("solar_panel_0/energy");
    private static final ResourceLocation TIME = id("solar_panel_0/time");
    private static final ResourceLocation WEATHER = id("solar_panel_0/weather");

    private SolarThermalStationRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        register(event, new DefaultRecipePool(SolarThermalStationMachine.POOL_ID, SolarThermalStationMachine.TITLE,
            ObjectList.of(
                recipe("clear_day", true, EnvironmentConditions.Weather.CLEAR, 2_000_000),
                recipe("clear_night", false, EnvironmentConditions.Weather.CLEAR, 1_400_000),
                recipe("precipitation_day", true, EnvironmentConditions.Weather.RAIN, 1_500_000),
                recipe("precipitation_night", false, EnvironmentConditions.Weather.RAIN, 1_000_000),
                recipe("thunder_day", true, EnvironmentConditions.Weather.THUNDER, 1_200_000),
                recipe("thunder_night", false, EnvironmentConditions.Weather.THUNDER, 600_000))));
    }

    private static MachineRecipe recipe(String name, boolean daytime, EnvironmentConditions.Weather weather, long output) {
        return new RecipeBuilder(id("solar_panel_0/" + name), 13_000)
            .addRequirement(EnvironmentConditions.time(TIME, daytime ? 10 : 13_000, daytime ? 12_999 : 23_992))
            .addRequirement(EnvironmentConditions.weather(WEATHER, weather))
            .energy(ENERGY, 0, 0, output, 0)
            .build();
    }
}
