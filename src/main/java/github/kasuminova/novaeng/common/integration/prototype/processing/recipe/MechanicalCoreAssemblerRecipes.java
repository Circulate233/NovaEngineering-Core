package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.core.definitions.AEBlocks;
import ae2.core.definitions.AEItems;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.valkyrieofnight.et.m_multiblocks.m_voidminer.features.VMBlocks;
import crazypants.enderio.machines.init.MachineObject;
import de.ellpeck.actuallyadditions.mod.items.InitItems;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.MechanicalCoreAssemblerMachine;
import github.kasuminova.novaeng.common.integration.recipes.PackMachineItems;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import hellfirepvp.astralsorcery.common.lib.BlocksAS;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import ic2.core.ref.BlockName;
import ic2.core.ref.ItemName;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import mekanism.common.MekanismBlocks;
import mekanism.generators.common.GeneratorsBlocks;
import nc.init.NCBlocks;
import nc.init.NCItems;
import net.lrsoft.mets.item.crafting.ItemCraftingManager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.dynamicInputs;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.oreGroup;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.research;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.taggedItem;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class MechanicalCoreAssemblerRecipes {
    private static final ResourceLocation RESOURCES = id("mach_crafter/resources");
    private static final ResourceLocation ENERGY = id("mach_crafter/energy");

    private MechanicalCoreAssemblerRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        RecipeBuilder builder;
        MachineRecipe recipe;
        if (Loader.isModLoaded("super_solar_panels")) {
            builder = new RecipeBuilder(id("mach_crafter/solar_panel_0_controller"), 1200);
            builder.energy(ENERGY, 0, 3072, 0, 0);
            builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V1.genericStack(4));
            builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(16));
            ore(builder, RESOURCES, "gemBoronArsenide", 16);
            builder.addInput(RESOURCES, item("super_solar_panels:crafting", 17, 16));
            builder.addInput(RESOURCES, item(PackMachineItems.BLOCK_CASING, 0, 1));
            builder.addOutput(RESOURCES, item(PackMachineItems.SOLAR_PANEL_0_CONTROLLER, 0, 1));
            recipe = builder.build();
            recipes.add(recipe);
            research(event, recipe, "solar_panel_0");
        }

        builder = new RecipeBuilder(id("mach_crafter/large_sieving_machine_controller"), 600);
        builder.energy(ENERGY, 0, 400, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(4));
        builder.addInput(RESOURCES, item(Blocks.PISTON, 0, 4));
        builder.addInput(RESOURCES, item(Blocks.HOPPER, 0, 2));
        builder.addInput(RESOURCES, item(Items.FLINT, 0, 8));
        builder.addInput(RESOURCES, item(PackMachineItems.BLOCK_CASING, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.LARGE_SIEVING_MACHINE_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "large_sieving_machine");

        builder = new RecipeBuilder(id("mach_crafter/starlight_well_craft"), 600);
        builder.energy(ENERGY, 0, 768, 0, 0);
        builder.addInput(RESOURCES, item(BlocksAS.blockWell, 0, 6));
        builder.addInput(RESOURCES, item(ItemsAS.craftingComponent, 4, 16));
        builder.addInput(RESOURCES, item(ItemsAS.craftingComponent, 1, 8));
        builder.addInput(RESOURCES, item(ItemsAS.rockCrystal, 0, 1));
        builder.addInput(RESOURCES, item(PackMachineItems.BLOCK_CASING, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.STARLIGHT_WELL_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "starlight_well");

        builder = new RecipeBuilder(id("mach_crafter/engineering_inscriber_controller"), 1200);
        builder.energy(ENERGY, 0, 1536, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V2.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V2.genericStack(8));
        builder.addInput(RESOURCES, item(AEItems.CONCURRENT_PROCESSOR_PRINT.item(), 0, 16));
        builder.addInput(RESOURCES, item(AEBlocks.INSCRIBER.block(), 0, 8));
        builder.addInput(RESOURCES, item(PackMachineItems.BLOCK_CASING, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.ENGINEERING_INSCRIBER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "engineering_inscriber");

        builder = new RecipeBuilder(id("mach_crafter/machine_arm_controller"), 1200);
        builder.energy(ENERGY, 0, 5120, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V2.genericStack(48));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(32));
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V2.genericStack(24));
        builder.addInput(RESOURCES, item(PackMachineItems.BLOCK_CASING, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.MACHINE_ARM_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "machine_arm");

        builder = new RecipeBuilder(id("mach_crafter/mechanical_housing_molding_machine_controller"), 600);
        builder.energy(ENERGY, 0, 512, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("circuitBasic", 16),
            oreGroup("plateSteel", 12));
        builder.addInput(RESOURCES, item(Blocks.PISTON, 0, 8));
        builder.addInput(RESOURCES, item(PackMachineItems.BLOCK_CASING, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.MECHANICAL_HOUSING_MOLDING_MACHINE_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "mechanical_housing_molding_machine");

        builder = new RecipeBuilder(id("mach_crafter/board_assembly_room_controller"), 600);
        builder.energy(ENERGY, 0, 512, 0, 0);
        ore(builder, RESOURCES, "circuitBasic", 16);
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V1.genericStack(6));
        builder.addInput(RESOURCES, item(MekanismBlocks.MachineBlock, 8, 4));
        builder.addInput(RESOURCES, item(PackMachineItems.BLOCK_CASING, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.BOARD_ASSEMBLY_ROOM_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "board_assembly_room");

        builder = new RecipeBuilder(id("mach_crafter/small_ore_drill_controller"), 600);
        builder.energy(ENERGY, 0, 768, 0, 0);
        builder.addInput(RESOURCES, item(BlockName.mining_pipe.getInstance(), 0, 16));
        dynamicInputs(builder, RESOURCES,
            oreGroup("plateSteel", 16),
            oreGroup("circuitBasic", 12));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(2));
        builder.addInput(RESOURCES, item(InitItems.itemMisc, 16, 4));
        builder.addInput(RESOURCES, item(PackMachineItems.BLOCK_CASING, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.SMALL_ORE_DRILL_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "small_ore_drill");

        builder = new RecipeBuilder(id("mach_crafter/purpur_furnace_controller"), 600);
        builder.energy(ENERGY, 0, 512, 0, 0);
        builder.addInput(RESOURCES, item(Items.CHORUS_FRUIT_POPPED, 0, 24));
        ore(builder, RESOURCES, "circuitBasic", 8);
        builder.addInput(RESOURCES, item(Blocks.FURNACE, 0, 8));
        builder.addInput(RESOURCES, item(PackMachineItems.BLOCK_CASING, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.PURPUR_FURANCE_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "purpur_furnace");

        builder = new RecipeBuilder(id("mach_crafter/gas_generator_controller"), 600);
        builder.energy(ENERGY, 0, 512, 0, 0);
        ore(builder, RESOURCES, "plateCopper", 16);
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V1.genericStack(4));
        builder.addInput(RESOURCES, item(ItemName.crafting.getInstance(), 7, 4));
        builder.addInput(RESOURCES, item(PackMachineItems.BLOCK_CASING, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.GAS_GENERATOR_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "gas_generator");

        builder = new RecipeBuilder(id("mach_crafter/hybird_generator_controller"), 600);
        builder.energy(ENERGY, 0, 1_024, 0, 0);
        builder.addInput(RESOURCES, item(GeneratorsBlocks.Generator, 3, 6));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(4));
        builder.addInput(RESOURCES, item(ItemName.crafting.getInstance(), 36, 2));
        builder.addInput(RESOURCES, item(PackMachineItems.BLOCK_CASING, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.HYBRID_GENERATOR_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "hybird_generator");

        builder = new RecipeBuilder(id("mach_crafter/item_shredder_controller"), 1200);
        builder.energy(ENERGY, 0, 1536, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("plateAdvancedAlloy", 12),
            oreGroup("stickWillowalloy", 8));
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V2.genericStack(6));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(4));
        builder.addInput(RESOURCES, item(PackMachineItems.BLOCK_CASING, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.ITEM_SHREDDER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "item_shredder");

        builder = new RecipeBuilder(id("mach_crafter/biogas_generator_controller"), 1200);
        builder.energy(ENERGY, 0, 1536, 0, 0);
        ore(builder, RESOURCES, "dustSkyStone", 12);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(4));
        builder.addInput(RESOURCES, taggedItem(MekanismBlocks.GasTank, 0, 4, tag -> tag.setInteger("tier", 0)));
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V2.genericStack(2));
        builder.addInput(RESOURCES, item(PackMachineItems.BLOCK_CASING, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.BIOGAS_GENERATOR_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "biogas_generator");

        builder = new RecipeBuilder(id("mach_crafter/blueprints_beng"), 1200);
        builder.energy(ENERGY, 0, 4096, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V2.genericStack(32));
        builder.addInput(RESOURCES, item(BlockName.te.getInstance(), 133, 4));
        builder.addInput(RESOURCES, item(MekanismBlocks.BasicBlock, 14, 1));
        builder.addInput(RESOURCES, item(PackMachineItems.BLOCK_CASING, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.BENG_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "beng");

        builder = new RecipeBuilder(id("mach_crafter/mineral_extractor_controller"), 1200);
        builder.energy(ENERGY, 0, 4096, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V1.genericStack(4));
        builder.addInput(RESOURCES, item(VMBlocks.LASER_CORE, 0, 2));
        builder.addInput(RESOURCES, item(MekanismBlocks.MachineBlock2, 13, 2));
        builder.addInput(RESOURCES, item(ItemCraftingManager.diamond_lens, 0, 2));
        builder.addInput(RESOURCES, item(PackMachineItems.BLOCK_CASING, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.MINERAL_EXTRACTOR_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "mineral_extractor");

        builder = new RecipeBuilder(id("mach_crafter/covalent_overloader_controller"), 1200);
        builder.energy(ENERGY, 0, 3072, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V2.genericStack(10));
        builder.addInput(RESOURCES, item(ItemName.plate.getInstance(), 16, 12));
        builder.addInput(RESOURCES, item(NCBlocks.infuser, 0, 8));
        builder.addInput(RESOURCES, item(BlockName.te.getInstance(), 43, 4));
        builder.addInput(RESOURCES, item(MachineObject.block_tank.getItem(), 1, 4));
        builder.addInput(RESOURCES, item(PackMachineItems.BLOCK_CASING, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.COVALENT_OVERLOADER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "covalent_overloader");

        builder = new RecipeBuilder(id("mach_crafter/high_temp_melting_factory_controller"), 1200);
        builder.energy(ENERGY, 0, 2048, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(12));
        builder.addInput(RESOURCES, item(NCBlocks.melter, 0, 4));
        builder.addInput(RESOURCES, item(ItemName.containment_plating.getInstance(), 0, 8));
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V2.genericStack(24));
        builder.addInput(RESOURCES, item(NCItems.alloy, 11, 16));
        builder.addInput(RESOURCES, item(PackMachineItems.BLOCK_CASING, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.HIGH_TEMP_MELTING_FACTORY_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "high_temp_melting_factory");

        register(event, new DefaultRecipePool(MechanicalCoreAssemblerMachine.POOL_ID, "tile.novaeng_core.mach_crafter.name", recipes));
    }
}
