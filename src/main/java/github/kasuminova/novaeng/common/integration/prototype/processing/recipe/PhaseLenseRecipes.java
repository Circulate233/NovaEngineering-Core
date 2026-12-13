package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.CompositeRecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.importing.nuclearcraft.AlloyFurnaceRecipePool;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.EnvironmentConditions;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifierDescriptor;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.PhaseLenseMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.recipeModifier;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.scaleRecipeEnergy;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class PhaseLenseRecipes {
    private PhaseLenseRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        register(event, new CompositeRecipePool(PhaseLenseMachine.POOL_ID, PhaseLenseMachine.TITLE,
            ObjectList.of(alloys(true), alloys(false))));
    }

    private static AlloyFurnaceRecipePool alloys(boolean horologium) {
        var fornax = presence("phaselense/fornax", RegistryPackItems.FORNAX_STAR_MAP.genericStack(1));
        var energy = RecipeRequirements.ENERGY.requirement(id("phaselense/energy"),
            new EnergyRequirement(0, 10_000, 0, 0, false));
        var hatch = recipeModifier("phaselense/hatch", new SelectiveModifierDescriptor(id("phaselense/energy_hatch"), CallbackThread.ASYNC,
            context -> {
                int factor = context.process().owner().components().get(PhaseLenseMachine.CONDITION).energyFactor();
                if (factor > 1) scaleRecipeEnergy(context, energy, true, factor);
            }));
        var starlight = horologium ? presence("phaselense/horologium", RegistryPackItems.HOROLOGIUM_STAR_MAP.genericStack(1))
            : EnvironmentConditions.night(id("phaselense/night"));
        return new AlloyFurnaceRecipePool(id(horologium ? "phaselense/alloys" : "phaselense/night_alloys"),
            PhaseLenseMachine.TITLE, (recipe, _, _, _, extras) -> {
            recipe.durationTicks(Math.max(1, (int) Math.round(20 * ((Number) extras.getFirst()).doubleValue())));
            recipe.requirements().removeIf(requirement -> requirement.type() == RecipeRequirements.ENERGY);
            recipe.addRequirement(energy).addRequirement(fornax).addRequirement(hatch).addRequirement(starlight);
            return true;
        });
    }
}
