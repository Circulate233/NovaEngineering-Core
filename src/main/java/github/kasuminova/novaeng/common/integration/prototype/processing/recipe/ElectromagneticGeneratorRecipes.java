package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.EnvironmentConditions;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifierDescriptor;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.StructureTier;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.ElectromagneticGeneratorMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.recipeModifier;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.scaleRecipeEnergy;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.add;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ElectromagneticGeneratorRecipes {
    private static final ResourceLocation ENERGY = id("di_ci/energy");
    private static final ResourceLocation HEIGHT = id("di_ci/height");
    private static final ResourceLocation HATCH_BONUS = id("di_ci/energy_hatch_bonus");

    private ElectromagneticGeneratorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        register(event, new DefaultRecipePool(ElectromagneticGeneratorMachine.POOL_ID, ElectromagneticGeneratorMachine.TITLE,
            ObjectList.of(
                recipe("dici_0", -64, 32, 80_000_000),
                recipe("dici_1", 33, 96, 70_000_000),
                recipe("dici_2", 97, 192, 55_000_000),
                recipe("dici_3", 193, 319, 40_000_000))));
    }

    private static MachineRecipe recipe(String name, int minimumHeight, int maximumHeight, long output) {
        var energy = RecipeRequirements.ENERGY.requirement(ENERGY, new EnergyRequirement(0, 0, output, 0, false));
        var builder = new RecipeBuilder(id("di_ci/" + name), 24_000)
            .addRequirement(EnvironmentConditions.height(HEIGHT, minimumHeight, maximumHeight))
            .addRequirement(energy)
            .addRequirement(recipeModifier("di_ci/hatch_modifier", new SelectiveModifierDescriptor(HATCH_BONUS, CallbackThread.ASYNC, context -> {
                if (StructureTier.get(context.machine()) == 7) {
                    scaleRecipeEnergy(context, energy, false, 1.25);
                }
            })));
        return add(builder, line("tooltip.novaeng_core.di_ci.hatch")).build();
    }
}
