package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.core.definitions.ItemDefinition;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlayTypes;
import com.circulation.prototype_eng.api.recipe.overlay.ResourceRequirementPatch;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifierDescriptor;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.ECOY6MatterGeneratorMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.chancedInput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.recipeModifier;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.scaleRecipeEnergy;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ECOY6MatterGeneratorRecipes {
    private static final ResourceLocation ENERGY = id("eco_y6/energy");
    private static final ResourceLocation CRYSTAL = id("eco_y6/crystal");
    private static final ResourceLocation OUTPUT = id("eco_y6/matter");
    private static final ResourceLocation HATCH_BONUS = id("eco_y6/hatch_bonus");

    private ECOY6MatterGeneratorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        register(event, new DefaultRecipePool(ECOY6MatterGeneratorMachine.POOL_ID, ECOY6MatterGeneratorMachine.TITLE,
            ObjectList.of(
                recipe(1, RegistryPackItems.UU_CRYSTAL_1, 5_000, 4, 25_000_000),
                recipe(2, RegistryPackItems.UU_CRYSTAL_2, 15_000, 2, 40_000_000),
                recipe(3, RegistryPackItems.UU_CRYSTAL_3, 50_000, 0, 150_000_000))));
    }

    private static MachineRecipe recipe(int tier, ItemDefinition<?> crystalItem, long outputAmount, double crystalConsumption, long energyPerTick) {
        var energy = RecipeRequirements.ENERGY.requirement(ENERGY, new EnergyRequirement(0, energyPerTick, 0, 0, false));
        var crystal = chancedInput(CRYSTAL, crystalItem.genericStack(1), crystalConsumption);
        var matter = RecipeRequirements.RESOURCES.requirement(OUTPUT,
            new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.singleton(fluid("ic2uu_matter", outputAmount))));
        var reducedMatter = new ResourceRequirementPatch(null, null, null,
            ObjectLists.singleton(fluid("ic2uu_matter", outputAmount * 7 / 10)), -1);
        var preserveCrystal = new ResourceRequirementPatch(null, null, null, null, -1, 0);
        return new RecipeBuilder(id("eco_y6/uu_" + tier), 100)
            .addRequirement(energy)
            .addRequirement(crystal)
            .addRequirement(matter)
            .addRequirement(recipeModifier("eco_y6/hatch_modifier", new SelectiveModifierDescriptor(HATCH_BONUS, CallbackThread.ASYNC, context -> {
                var hatches = ECOY6MatterGeneratorMachine.hatches(context.machine());
                double energyFactor = hatches.energyFactor();
                if (hatches.preserveCrystal()) {
                    context.putRequirementOverlay(crystal, "eco_y6_preserve_crystal", RecipeOverlayTypes.RESOURCE_IO, preserveCrystal);
                    context.putRequirementOverlay(matter, "eco_y6_reduce_matter", RecipeOverlayTypes.RESOURCE_IO, reducedMatter);
                }
                if (energyFactor != 1) scaleRecipeEnergy(context, energy, true, energyFactor);
            })))
            .build();
    }
}
