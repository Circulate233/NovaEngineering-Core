package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.brandon3055.draconicevolution.DEFeatures;
import com.circulation.prototype_eng.api.recipe.CompositeRecipePool;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import electroblob.wizardry.registry.WizardryItems;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.MaterialIsomersMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.pool.InheritedRecipePool;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import morph.avaritia.init.ModItems;
import mustapelto.deepmoblearning.common.DMLRegistry;
import net.foxmcloud.draconicadditions.DAFeatures;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class MaterialIsomersRecipes {
    private static final ResourceLocation RESOURCES = id("material_isomers/resources");
    private static final ResourceLocation ENERGY = id("material_isomers/energy");
    private static final String TITLE = "tile.novaeng_core.material_isomers.name";

    private MaterialIsomersRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        RecipeBuilder builder;

        if (Loader.isModLoaded("super_solar_panels")) {
            builder = new RecipeBuilder(id("material_isomers/phocore_2"), 4800);
            builder.addInput(RESOURCES, item("super_solar_panels:crafting", 34, 8));
            builder.addInput(RESOURCES, fluid("crystalloidneutron", 4320));
            builder.addOutput(RESOURCES, RegistryExtended.PHOTON_CORE_VARIANT.genericStack(1));
            builder.energy(ENERGY, 0, 0, 1000000, 0);
            recipes.add(builder.build());
        }

        builder = new RecipeBuilder(id("material_isomers/ebw_crystal_2"), 400);
        builder.energy(ENERGY, 0, 51200, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.MANA_CRYSTAL_1.genericStack(1));
        builder.addOutput(RESOURCES, item(WizardryItems.grand_crystal, 0, 1));
        recipes.add(builder.build());

        builder = new RecipeBuilder(id("material_isomers/fxlxfz"), 4800);
        builder.addInput(RESOURCES, item(DAFeatures.chaosHeart, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.chaosShard, 0, 20));
        builder.addInput(RESOURCES, item(DEFeatures.dragonHeart, 0, 1));
        builder.addOutput(RESOURCES, item(DAFeatures.chaosHeart, 0, 2));
        builder.energy(ENERGY, 0, 1000000, 0, 0);
        recipes.add(builder.build());

        builder = new RecipeBuilder(id("material_isomers/resource_7"), 480);
        builder.addInput(RESOURCES, item(DMLRegistry.getPristineMatter("creeper").getItem(), 0, 1));
        builder.addInput(RESOURCES, item(DMLRegistry.getPristineMatter("skeleton").getItem(), 0, 1));
        builder.addInput(RESOURCES, item(Blocks.TNT, 0, 1));
        builder.energy(ENERGY, 0, 1000000, 0, 0);
        builder.addOutput(RESOURCES, item(ModItems.resource, 7, 8));
        recipes.add(builder.build());

        var children = new ObjectArrayList<RecipePool>(3);
        children.add(new DefaultRecipePool(id("material_isomers/recipes/own"), TITLE, recipes));
        children.add(InheritedRecipePool.create(MaterialEntropyConverterRecipes.simpleSourcePool(),
            id("material_isomers/recipes/inherited/entropy/simple"), TITLE, MaterialIsomersRecipes::adaptEntropyRecipe));
        children.add(InheritedRecipePool.create(MaterialEntropyConverterRecipes.multipleInputsSourcePool(),
            id("material_isomers/recipes/inherited/entropy/multiple_inputs"), TITLE, MaterialIsomersRecipes::adaptEntropyRecipe));
        register(event, new CompositeRecipePool(MaterialIsomersMachine.POOL_ID, TITLE, children));
    }

    private static void adaptEntropyRecipe(RecipeBuilder builder) {
        builder.durationTicks(Math.max(1, (int) (builder.durationTicks() * 0.25)));
        for (var requirement : builder.requirements()) {
            if (requirement.type() != RecipeRequirements.ENERGY) continue;
            var energy = (EnergyRequirement) requirement.payload();
            builder.energy(requirement.id(), energy.input(), Math.multiplyExact(energy.inputPerTick(), 2),
                energy.outputPerTick(), energy.output());
        }
    }
}
