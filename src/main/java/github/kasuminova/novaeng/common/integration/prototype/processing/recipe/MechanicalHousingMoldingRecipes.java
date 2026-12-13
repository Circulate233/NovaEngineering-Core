package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import cofh.thermalexpansion.init.TEItems;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import crazypants.enderio.base.init.ModObject;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.MechanicalHousingMoldingMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import ic2.core.ref.BlockName;
import ic2.core.ref.ItemName;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import mekanism.common.MekanismBlocks;
import nc.init.NCItems;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.dynamicInputs;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.oreGroup;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class MechanicalHousingMoldingRecipes {
    private static final ResourceLocation RESOURCES = id("mechanical_housing_molding_machine/resources");
    private static final ResourceLocation ENERGY = id("mechanical_housing_molding_machine/energy");

    private MechanicalHousingMoldingRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        RecipeBuilder builder;
        MachineRecipe recipe;
        builder = new RecipeBuilder(id("mechanical_housing_molding_machine/nuclearcraft_part_12_1"), 200);
        builder.energy(ENERGY, 0, 6400, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotSteel", 192),
            oreGroup("ingotBronze", 64));
        builder.addInput(RESOURCES, item(NCItems.alloy, 1, 192));
        builder.addOutput(RESOURCES, item(NCItems.part, 12, 64));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("mechanical_housing_molding_machine/nuclearcraft_part_10_1"), 200);
        builder.energy(ENERGY, 0, 6400, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotLead", 192),
            oreGroup("ingotSteel", 192));
        builder.addInput(RESOURCES, item(NCItems.alloy, 1, 64));
        builder.addOutput(RESOURCES, item(NCItems.part, 10, 64));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("mechanical_housing_molding_machine/mekanism_basicblock_8_1"), 200);
        builder.energy(ENERGY, 0, 6400, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotSteel", 192),
            oreGroup("blockGlass", 192),
            oreGroup("ingotOsmium", 64));
        builder.addOutput(RESOURCES, item(MekanismBlocks.BasicBlock, 8, 64));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("mechanical_housing_molding_machine/ic2_resource_12_1"), 200);
        builder.energy(ENERGY, 0, 2400, 0, 0);
        ore(builder, RESOURCES, "plateIron", 384);
        builder.addOutput(RESOURCES, item(BlockName.resource.getInstance(), 12, 64));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("mechanical_housing_molding_machine/ic2_resource_13_1"), 200);
        builder.energy(ENERGY, 0, 12800, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("plateSteel", 192),
            oreGroup("plateCarbon", 96));
        builder.addInput(RESOURCES, item(ItemName.crafting.getInstance(), 3, 96));
        builder.addOutput(RESOURCES, item(BlockName.resource.getInstance(), 13, 64));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("mechanical_housing_molding_machine/thermalfoundation_material_257_1"), 200);
        builder.energy(ENERGY, 0, 2400, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotIron", 192),
            oreGroup("blockGlass", 192),
            oreGroup("gearTin", 64));
        builder.addOutput(RESOURCES, item(TEItems.itemFrame, 0, 64));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("mechanical_housing_molding_machine/thermalfoundation_material_64_1"), 200);
        builder.energy(ENERGY, 0, 1600, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotTin", 192),
            oreGroup("blockGlass", 192),
            oreGroup("gearCopper", 64));
        builder.addOutput(RESOURCES, item(TEItems.itemFrame, 64, 64));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("mechanical_housing_molding_machine/enderio_item_material_1"), 200);
        builder.energy(ENERGY, 0, 2400, 0, 0);
        builder.addInput(RESOURCES, item(Blocks.IRON_BARS, 0, 192));
        ore(builder, RESOURCES, "ingotIron", 192);
        builder.addInput(RESOURCES, item(ModObject.itemMaterial.getItem(), 20, 32));
        builder.addOutput(RESOURCES, item(ModObject.itemMaterial.getItem(), 0, 64));
        recipe = builder.build();
        recipes.add(recipe);

        register(event, new DefaultRecipePool(MechanicalHousingMoldingMachine.POOL_ID, "tile.novaeng_core.mechanical_housing_molding_machine.name", recipes));
    }
}
