package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.EnvironmentConditions;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.scanning.RecipeParallelismSelection;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifierDescriptor;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.StructureTier;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.StellarGeneratorMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.recipeModifier;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.scaleRecipeEnergy;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class StellarGeneratorRecipes {
    private static final ResourceLocation RESOURCES = id("stellargenerator/resources");
    private static final ResourceLocation ENERGY = id("stellargenerator/energy");
    private static final ResourceLocation STRUCTURE_BONUS = id("stellargenerator/alloy_bonus");

    private StellarGeneratorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var thunderbolt = presence("stellargenerator/thunderbolt", RegistryPackItems.THUNDERBOLT_STAR_MAP.genericStack(1));
        var night = recipe("stellar_generator", 12_000, 75_000_000)
            .addRequirement(thunderbolt)
            .addRequirement(EnvironmentConditions.time(id("stellargenerator/night"), 13_000, 23_999))
            .parallelismSelection(RecipeParallelismSelection.fixed(1))
            .build();
        var horologium = recipe("stellar_generator_horologium", 24_000, 65_000_000)
            .addRequirement(thunderbolt)
            .addRequirement(presence("stellargenerator/horologium", RegistryPackItems.HOROLOGIUM_STAR_MAP.genericStack(1)))
            .parallelismSelection(RecipeParallelismSelection.fixed(1))
            .build();
        var photon = recipe("photon", 1, 3_500_000)
            .addInput(RESOURCES, RegistryPackItems.LJGZ.genericStack(1))
            .build();
        register(event, new DefaultRecipePool(StellarGeneratorMachine.POOL_ID, StellarGeneratorMachine.TITLE, ObjectList.of(night, horologium, photon)));
    }

    private static RecipeBuilder recipe(String name, int duration, long output) {
        var energy = RecipeRequirements.ENERGY.requirement(ENERGY, new EnergyRequirement(0, 0, output, 0, false));
        return new RecipeBuilder(id("stellargenerator/" + name), duration)
            .addRequirement(energy)
            .addRequirement(recipeModifier("stellargenerator/alloy_modifier",
                new SelectiveModifierDescriptor(STRUCTURE_BONUS, CallbackThread.ASYNC, context -> {
                    if (StructureTier.get(context.machine()) == 1) {
                        scaleRecipeEnergy(context, energy, false, 2);
                    }
                })));
    }
}
