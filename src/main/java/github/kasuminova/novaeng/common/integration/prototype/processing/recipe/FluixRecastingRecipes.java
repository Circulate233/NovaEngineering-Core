package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.core.definitions.AEBlocks;
import ae2.core.definitions.AEItems;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.universa_cell.items.CellItems;
import com.formlesslab.ae2additions.init.ModContent;
import com.gripe.megacells.definition.MEGAItems;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.FluixRecastingMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.dynamicInputs;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.oreGroup;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.oreOutput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class FluixRecastingRecipes {
    private static final ResourceLocation RESOURCES = id("fluix/resources");
    private static final ResourceLocation ENERGY = id("fluix/energy");

    private FluixRecastingRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        RecipeBuilder builder;
        MachineRecipe recipe;
        builder = new RecipeBuilder(id("fluix/fluix_fluix"), 10);
        builder.energy(ENERGY, 0, 16384, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("dustCertusQuartz", 3),
            oreGroup("dustQuartz", 3));
        builder.addInput(RESOURCES, fluid("redstone", 200));
        builder.addOutput(RESOURCES, oreOutput("gemFluix", 6));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("fluix/fluix_fluix_complex"), 10);
        builder.energy(ENERGY, 0, 16384, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("dustCoal", 3),
            oreGroup("dustFluix", 3),
            oreGroup("itemSilicon", 4));
        builder.addOutput(RESOURCES, item(MEGAItems.SKY_STEEL_INGOT.item(), 0, 4));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("fluix/fluix_vibrant"), 10);
        builder.energy(ENERGY, 0, 16384, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("gemDiamond", 1),
            oreGroup("dustSkyStone", 1));
        builder.addInput(RESOURCES, fluid("ender", 250));
        builder.addOutput(RESOURCES, item(CellItems.CONVERGENT_CRYSTAL.item(), 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("fluix/fluix_spectus"), 10);
        builder.energy(ENERGY, 0, 16384, 0, 0);
        builder.addInput(RESOURCES, item(MEGAItems.SKY_STEEL_INGOT.item(), 0, 48));
        ore(builder, RESOURCES, "dustSkyStone", 48);
        builder.addInput(RESOURCES, item(AEItems.MATTER_BALL.item(), 0, 64));
        builder.addOutput(RESOURCES, item(MEGAItems.ACCUMULATION_PROCESSOR_PRINT.item(), 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("fluix/fluix_sky_steel"), 10);
        builder.energy(ENERGY, 0, 16384, 0, 0);
        builder.addInput(RESOURCES, item(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED.item(), 0, 1));
        ore(builder, RESOURCES, "ingotIron", 1);
        builder.addInput(RESOURCES, item(AEBlocks.SKY_STONE_BLOCK.item(), 0, 1));
        builder.addRequirement(presence("fluix/presence_5", fluid("lava", 1000)));
        builder.addOutput(RESOURCES, item(MEGAItems.SKY_STEEL_INGOT.item(), 0, 2));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("fluix/fluix_sky_bronze"), 10);
        builder.energy(ENERGY, 0, 16384, 0, 0);
        builder.addInput(RESOURCES, item(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED.item(), 0, 1));
        ore(builder, RESOURCES, "ingotCopper", 1);
        builder.addInput(RESOURCES, item(AEBlocks.SKY_STONE_BLOCK.item(), 0, 1));
        builder.addRequirement(presence("fluix/presence_5", fluid("lava", 1000)));
        builder.addOutput(RESOURCES, item(MEGAItems.SKY_BRONZE_INGOT.item(), 0, 2));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("fluix/fluix_entro_ingot"), 10);
        builder.energy(ENERGY, 0, 16384, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("dustEntro", 1),
            oreGroup("ingotGold", 1),
            oreGroup("gemLapis", 1));
        builder.addRequirement(presence("fluix/presence_5", fluid("water", 1000)));
        builder.addOutput(RESOURCES, item(AEItems.ENTRO_INGOT.item(), 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("fluix/fluix_convergent_crystal"), 10);
        builder.energy(ENERGY, 0, 16384, 0, 0);
        builder.addInput(RESOURCES, item(AEItems.ENTRO_DUST.item(), 0, 1));
        builder.addInput(RESOURCES, item(AEItems.ENDER_DUST.item(), 0, 1));
        builder.addInput(RESOURCES, item(AEItems.FLUIX_CRYSTAL.item(), 0, 1));
        builder.addRequirement(presence("fluix/presence_5", fluid("lava", 1000)));
        builder.addOutput(RESOURCES, item(CellItems.CONVERGENT_CRYSTAL.item(), 0, 2));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("fluix/fluix_quantum_alloy"), 10);
        builder.energy(ENERGY, 0, 20000, 0, 0);
        ore(builder, RESOURCES, "ingotIron", 4);
        builder.addInput(RESOURCES, item(ModContent.SHATTERED_SINGULARITY, 0, 4));
        builder.addInput(RESOURCES, item(AEItems.SINGULARITY.item(), 0, 4));
        builder.addRequirement(presence("fluix/presence_5", fluid("quantum_infusion", 1000)));
        builder.addOutput(RESOURCES, item(ModContent.QUANTUM_ALLOY, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("fluix/fluix_quantum_alloy_plate"), 10);
        builder.energy(ENERGY, 0, 100000, 0, 0);
        builder.addInput(RESOURCES, item(ModContent.QUANTUM_ALLOY, 0, 8));
        ore(builder, RESOURCES, "gemDiamond", 2);
        builder.addInput(RESOURCES, item(Items.NETHER_STAR, 0, 1));
        builder.addRequirement(presence("fluix/presence_5", fluid("quantum_infusion", 1000)));
        builder.addOutput(RESOURCES, item(ModContent.QUANTUM_ALLOY_PLATE, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("fluix/fluix_entro_crystal"), 10);
        builder.energy(ENERGY, 0, 16384, 0, 0);
        builder.addInput(RESOURCES, fluid("astralsorcery.liquidstarlight", 1000));
        builder.addInput(RESOURCES, item(AEItems.ENDER_DUST.item(), 0, 1));
        builder.addRequirement(presence("fluix/presence_4", item(AEItems.ENTRO_SEED.item(), 0, 1)));
        builder.addOutput(RESOURCES, item(AEItems.ENTRO_CRYSTAL.item(), 0, 8));
        recipe = builder.build();
        recipes.add(recipe);

        register(event, new DefaultRecipePool(FluixRecastingMachine.POOL_ID, "tile.novaeng_core.fluix.name", recipes));
    }
}
