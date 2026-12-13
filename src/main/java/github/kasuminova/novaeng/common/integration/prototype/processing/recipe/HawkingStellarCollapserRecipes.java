package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.brandon3055.draconicevolution.DEFeatures;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.HawkingStellarCollapserMachine;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import mekanism.common.MekanismItems;
import moremekasuitmodules.common.MekaSuitMoreModulesItem;
import morph.avaritia.init.ModItems;
import net.foxmcloud.draconicadditions.DAFeatures;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.compute;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.itemInput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class HawkingStellarCollapserRecipes {
    private static final ResourceLocation RESOURCES = id("star_collapser/resources");
    private static final ResourceLocation ENERGY = id("star_collapser/energy");

    private HawkingStellarCollapserRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        RecipeBuilder builder;
        MachineRecipe recipe;
        builder = new RecipeBuilder(id("star_collapser/mekanismmoduleupgrade24"), 10000);
        builder.energy(ENERGY, 0, 2000000000, 0, 0);
        builder.addInput(RESOURCES, item(MekanismItems.ModuleBase, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.chaoticCore, 0, 64));
        ore(builder, RESOURCES, "sheetHDPE", 10000);
        builder.addInput(RESOURCES, item(MekanismItems.CosmicMatter, 0, 4));
        builder.addInput(RESOURCES, item(MekanismItems.PoloniumPellet, 0, 32));
        builder.addInput(RESOURCES, item(MekanismItems.AtomicAlloy, 0, 10000));
        builder.addInput(RESOURCES, item(DEFeatures.chaosShard, 0, 200));
        builder.addInput(RESOURCES, item(MekanismItems.PlutoniumPellet, 0, 128));
        builder.addInput(RESOURCES, RegistryExtended.CIRCUIT_EXTREME.genericStack(256));
        builder.addOutput(RESOURCES, item(MekaSuitMoreModulesItem.MODULE_ENERGY_SHIELD, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 10000.0);

        builder = new RecipeBuilder(id("star_collapser/star_collapser_ChaoticCore"), 100);
        builder.energy(ENERGY, 0, 10000000, 0, 0);
        builder.addInput(RESOURCES, item(DEFeatures.draconicIngot, 0, 4));
        builder.addInput(RESOURCES, item(DEFeatures.chaosShard, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.awakenedCore, 0, 1));
        builder.addOutput(RESOURCES, item(DEFeatures.chaoticCore, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 1000.0);

        builder = new RecipeBuilder(id("star_collapser/star_collapser_ChaoticEnergyCore"), 100);
        builder.energy(ENERGY, 0, 50000000, 0, 0);
        ore(builder, RESOURCES, "blockRedstone", 4);
        builder.addInput(RESOURCES, item(DEFeatures.chaosShard, 1, 3));
        builder.addInput(RESOURCES, item(DEFeatures.draconicEnergyCore, 0, 1));
        builder.addOutput(RESOURCES, item(DAFeatures.chaoticEnergyCore, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("star_collapser/star_collapser_AwakenedCore"), 100);
        builder.energy(ENERGY, 0, 125000, 0, 0);
        builder.addInput(RESOURCES, item(DEFeatures.draconicIngot, 0, 4));
        builder.addInput(RESOURCES, item(DEFeatures.wyvernCore, 0, 4));
        builder.addOutput(RESOURCES, item(DEFeatures.awakenedCore, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("star_collapser/star_collapser_DragonEgg"), 600);
        builder.energy(ENERGY, 0, 75000000, 0, 0);
        builder.addInput(RESOURCES, item(DEFeatures.chaosShard, 1, 2));
        itemInput(builder, RESOURCES, item(DEFeatures.mobSoul, 0, 1));
        builder.addOutput(RESOURCES, item(Blocks.DRAGON_EGG, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("star_collapser/star_collapser_InfIngot"), 1000);
        builder.energy(ENERGY, 0, 128000000, 0, 0);
        builder.addInput(RESOURCES, item(ModItems.resource, 4, 20));
        builder.addInput(RESOURCES, item(ModItems.resource, 1, 8));
        builder.addInput(RESOURCES, item(ModItems.resource, 5, 8));
        builder.addOutput(RESOURCES, item(ModItems.resource, 6, 1));
        builder.addRequirement(RecipeRequirements.RESOURCES.requirement(id("star_collapser/catalyst_return"),
            new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
                ObjectLists.singleton(item(ModItems.resource, 5, 1)), false, new ResourceChance(10, null), null)));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("star_collapser/star_collapser_antimatter_core"), 1200);
        builder.energy(ENERGY, 0, 128000000, 0, 0);
        builder.addInput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 1000));
        builder.addInput(RESOURCES, item(MekanismItems.AntimatterPellet, 0, 10));
        builder.addInput(RESOURCES, item(DAFeatures.chaoticEnergyCore, 0, 2));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V4.genericStack(1));
        ore(builder, RESOURCES, "gemCrystalRGP", 1);
        builder.addOutput(RESOURCES, RegistryPackItems.ANTIMATTER_CORE.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);

        register(event, new DefaultRecipePool(HawkingStellarCollapserMachine.POOL_ID, "tile.novaeng_core.star_collapser.name", recipes));
    }
}
