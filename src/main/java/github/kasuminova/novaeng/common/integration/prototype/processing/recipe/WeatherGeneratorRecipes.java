package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeTickEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.scanning.RecipeParallelismSelection;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.WeatherGeneratorMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.afterCommit;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.energyRate;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.add;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class WeatherGeneratorRecipes {
    private static final long MAX_OUTPUT = 15_000_000;

    private WeatherGeneratorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var output = RecipeRequirements.ENERGY.requirement(id("weather_generator/energy"),
            new EnergyRequirement(0, 0, MAX_OUTPUT, 0, true));
        var generator = new RecipeBuilder(id("weather_generator/discharge"), 100)
            .parallelismSelection(RecipeParallelismSelection.fixed(1)).addRequirement(output)
            .onEvent(RecipeTickEvent.class, CallbackThread.ASYNC, tick -> {
                if (tick.phase() != RecipeEvent.Phase.PRE) return ProcessResult.SUCCESS;
                var buffer = WeatherGeneratorMachine.buffer(tick.machine());
                long release = Math.min(MAX_OUTPUT, buffer.energy());
                energyRate(tick, output, "capacitor_discharge", -1, release);
                if (release != 0) afterCommit(tick, () -> buffer.discharge(release));
                return ProcessResult.SUCCESS;
            });
        register(event, new DefaultRecipePool(WeatherGeneratorMachine.POOL_ID, WeatherGeneratorMachine.TITLE,
            ObjectLists.singleton(add(generator, line("novaeng.weather_generator.jei.discharge")).build())));
    }
}
