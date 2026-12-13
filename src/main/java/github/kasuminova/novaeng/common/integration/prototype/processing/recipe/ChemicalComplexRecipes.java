package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.importing.nuclearcraft.ChemicalReactorRecipePool;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.SelectiveRequirement;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifiers;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.ChemicalComplexMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import morph.avaritia.init.ModItems;
import net.lrsoft.mets.item.crafting.ItemCraftingManager;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ChemicalComplexRecipes {
    private ChemicalComplexRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        register(event, new ChemicalReactorRecipePool(id("chemical_complex/nuclearcraft"),
            "tile.novaeng_core.chemical_complex.name", (recipe, _, _, _, extras) -> {
            // Apply the source time multiplier to the 20-tick base.
            recipe.durationTicks((int) (20 * ((Number) extras.getFirst()).doubleValue()));
            recipe.requirements().removeIf(requirement -> requirement.type() == RecipeRequirements.ENERGY);
            recipe.energy(id("chemical_complex/energy"), 0, 5_000, 0, 0);
            return true;
        }));
        var nanotube = new RecipeBuilder(id("chemical_complex/carbon_nanotube"), 160)
            .energy(id("chemical_complex/energy"), 0, 10_000, 0, 0)
            .addInput(id("chemical_complex/resources"), RegistryPackItems.GRAPHENE.genericStack(2))
            .addRequirement(presence("chemical_complex/plate", item(ItemCraftingManager.niobium_titanium_plate, 0, 1)))
            .addOutput(id("chemical_complex/resources"), RegistryPackItems.CARBON_NANOTUBE.genericStack(1)).build();
        var acid = new RecipeBuilder(id("chemical_complex/sulfuric_acid"), 960)
            .energy(id("chemical_complex/energy"), 0, 409_600, 0, 0)
            .addRequirement(RecipeRequirements.SELECTIVE.requirement(id("chemical_complex/catalyst"),
                new SelectiveRequirement(ObjectArrayList.of(presence("chemical_complex/neutronium_catalyst",
                    item(ModItems.resource, 5, 1))), ObjectArrayList.of(SelectiveModifiers.processSpeedMultiplier(
                    id("chemical_complex/catalyst_speed"), "neutronium_catalyst", 2)))))
            .addRequirement(presence("chemical_complex/crafting_table", item(com.blakebr0.extendedcrafting.item.ModItems.itemMaterial, 11, 1)))
            .addInput(id("chemical_complex/resources"), fluid("oxygen", 48_000))
            .addInput(id("chemical_complex/resources"), fluid("water", 32_000))
            .addOutput(id("chemical_complex/resources"), fluid("sulfuric_acid", 32_000));
        ore(acid, id("chemical_complex/resources"), "dustSulphur", 32);
        register(event, new DefaultRecipePool(ChemicalComplexMachine.POOL_ID,
            "tile.novaeng_core.chemical_complex.name", ObjectArrayList.of(nanotube, acid.build())));
    }
}
