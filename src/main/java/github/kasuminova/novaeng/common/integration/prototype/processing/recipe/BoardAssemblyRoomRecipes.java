package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import WayofTime.bloodmagic.core.RegistrarBloodMagicBlocks;
import WayofTime.bloodmagic.core.RegistrarBloodMagicItems;
import ae2.core.definitions.AEItems;
import cofh.thermalfoundation.init.TFItems;
import com.chocohead.gravisuite.GS_Items;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.scanning.RecipeParallelismSelection;
import com.circulation.universa_cell.items.CellItems;
import com.valkyrieofnight.et.m_resources.features.ETRItems;
import de.ellpeck.actuallyadditions.mod.items.InitItems;
import github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.BoardAssemblyRoomMachine;
import github.kasuminova.novaeng.common.registry.RegistryCoreItems;
import github.kasuminova.novaeng.common.registry.RegistryNetworkItems;
import github.kasuminova.novaeng.common.registry.RegistryPackBlocks;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import ic2.core.ref.ItemName;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import mekanism.common.MekanismItems;
import mustapelto.deepmoblearning.common.DMLRegistry;
import net.lrsoft.mets.item.crafting.ItemCraftingManager;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.dynamicInputs;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.oreGroup;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class BoardAssemblyRoomRecipes {
    private static final ResourceLocation RESOURCES = id("board_assembly_room/resources");
    private static final ResourceLocation ENERGY = id("board_assembly_room/energy");

    private BoardAssemblyRoomRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        RecipeBuilder builder;
        MachineRecipe recipe;
        builder = new RecipeBuilder(id("board_assembly_room/hypernet_cpu_t1"), 800);
        builder.energy(ENERGY, 0, 4800, 0, 0);
        builder.addInput(RESOURCES, fluid("redstone", 800));
        builder.addInput(RESOURCES, item(AEItems.CALCULATION_PROCESSOR.item(), 0, 2));
        ore(builder, RESOURCES, "platePalisEmpowered", 2);
        builder.addOutput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T1.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "cpu_t1");

        builder = new RecipeBuilder(id("board_assembly_room/assembly_basic_1"), 60);
        builder.energy(ENERGY, 0, 1800, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("circuitAdvanced", 4),
            oreGroup("circuitBasic", 8));
        builder.addInput(RESOURCES, RegistryPackItems.ENGINEERING_BATTERY_V1.genericStack(2));
        builder.addOutput(RESOURCES, item(ItemName.upgrade.getInstance(), 2, 12));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/assembly_basic_2"), 60);
        builder.energy(ENERGY, 0, 2400, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("circuitAdvanced", 8),
            oreGroup("circuitBasic", 16));
        builder.addInput(RESOURCES, RegistryPackItems.ENGINEERING_BATTERY_V2.genericStack(1));
        builder.addOutput(RESOURCES, item(ItemName.upgrade.getInstance(), 2, 24));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/hypernet_ram_t1"), 800);
        builder.energy(ENERGY, 0, 4800, 0, 0);
        builder.addInput(RESOURCES, fluid("gold", 432));
        builder.addInput(RESOURCES, item(AEItems.CALCULATION_PROCESSOR.item(), 0, 1));
        builder.addInput(RESOURCES, item(AEItems.LOGIC_PROCESSOR.item(), 0, 1));
        ore(builder, RESOURCES, "platePalisEmpowered", 2);
        builder.addOutput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T1.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "cpu_t1");

        builder = new RecipeBuilder(id("board_assembly_room/industrial_circuit_v1"), 400);
        builder.energy(ENERGY, 0, 9600, 0, 0);
        builder.addInput(RESOURCES, fluid("redstone", 800));
        ore(builder, RESOURCES, "circuitAdvanced", 3);
        builder.addInput(RESOURCES, item(ItemName.crafting.getInstance(), 4, 1));
        builder.addOutput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(3));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/sensor_v1"), 200);
        builder.energy(ENERGY, 0, 4800, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("circuitElite", 1),
            oreGroup("stickTin", 2));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(1));
        builder.addInput(RESOURCES, item(ItemName.crafting.getInstance(), 4, 1));
        builder.addInput(RESOURCES, item(ETRItems.LITHERITE_CRYSTAL, 0, 1));
        builder.addOutput(RESOURCES, RegistryPackItems.SENSOR_V1.genericStack(2));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/electric_motor_v1"), 200);
        builder.energy(ENERGY, 0, 4800, 0, 0);
        builder.addInput(RESOURCES, item(ItemName.crafting.getInstance(), 5, 2));
        dynamicInputs(builder, RESOURCES,
            oreGroup("plateTin", 2),
            oreGroup("stickIron", 1));
        builder.addOutput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V1.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/electric_motor_v2"), 200);
        builder.energy(ENERGY, 0, 9600, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V2.genericStack(4));
        ore(builder, RESOURCES, "plateWillowalloy", 4);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(2));
        builder.addInput(RESOURCES, item(ItemName.crafting.getInstance(), 30, 1));
        builder.addOutput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V2.genericStack(2));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/robot_arm_v1"), 200);
        builder.energy(ENERGY, 0, 4800, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V1.genericStack(2));
        dynamicInputs(builder, RESOURCES,
            oreGroup("stickIron", 2),
            oreGroup("circuitAdvanced", 1));
        builder.addOutput(RESOURCES, RegistryPackItems.ROBOT_ARM_V1.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/robot_arm_v2"), 200);
        builder.energy(ENERGY, 0, 9600, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V2.genericStack(2));
        ore(builder, RESOURCES, "stickWillowalloy", 2);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.ROBOT_ARM_V2.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/engineering_battery_v1"), 200);
        builder.energy(ENERGY, 0, 4800, 0, 0);
        builder.addInput(RESOURCES, fluid("redstone", 450));
        dynamicInputs(builder, RESOURCES,
            oreGroup("plateTin", 2),
            oreGroup("circuitAdvanced", 1));
        builder.addOutput(RESOURCES, RegistryPackItems.ENGINEERING_BATTERY_V1.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/engineering_battery_v2"), 400);
        builder.energy(ENERGY, 0, 9600, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("dustLithium", 16),
            oreGroup("dustGraphite", 4));
        builder.addInput(RESOURCES, item(ItemName.crafting.getInstance(), 4, 1));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.ENGINEERING_BATTERY_V2.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/assembly_basic_3"), 20);
        builder.energy(ENERGY, 0, 600, 0, 0);
        builder.addInput(RESOURCES, fluid("redstone", 10));
        ore(builder, RESOURCES, "plateOsmium", 1);
        builder.addOutput(RESOURCES, item(MekanismItems.ControlCircuit, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/assembly_basic_4"), 20);
        builder.energy(ENERGY, 0, 600, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("plateIron", 1),
            oreGroup("plateCopper", 1));
        builder.addInput(RESOURCES, fluid("redstone", 10));
        builder.addOutput(RESOURCES, item(ItemName.crafting.getInstance(), 1, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/assembly_basic_5"), 40);
        builder.energy(ENERGY, 0, 1200, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("circuitBasic", 1),
            oreGroup("gemLapis", 1),
            oreGroup("dustRedstone", 1),
            oreGroup("dustGlowstone", 1));
        builder.addOutput(RESOURCES, item(ItemName.crafting.getInstance(), 2, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/assembly_basic_6"), 40);
        builder.energy(ENERGY, 0, 1200, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("circuitAdvanced", 2),
            oreGroup("plateSignalum", 1),
            oreGroup("crystalLitherite", 2));
        builder.addInput(RESOURCES, item(MekanismItems.ReinforcedAlloy, 0, 2));
        builder.addInput(RESOURCES, item(AEItems.SILICON_PRINT.item(), 0, 2));
        builder.addInput(RESOURCES, item(ItemCraftingManager.superconducting_cable, 0, 2));
        builder.addOutput(RESOURCES, item(MekanismItems.ControlCircuit, 2, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/hypernet_cpu_t2"), 1200);
        builder.energy(ENERGY, 0, 9600, 0, 0);
        builder.addInput(RESOURCES, fluid("redstone", 1600));
        builder.addInput(RESOURCES, item(AEItems.CALCULATION_PROCESSOR.item(), 0, 8));
        builder.addInput(RESOURCES, item(CellItems.CONVERGENT_CRYSTAL.item(), 0, 6));
        builder.addInput(RESOURCES, item(ItemName.heat_vent.getInstance(), 0, 2));
        ore(builder, RESOURCES, "plateEnergium", 2);
        builder.addOutput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T2.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "cpu_t2");

        builder = new RecipeBuilder(id("board_assembly_room/hypernet_gpu_t1"), 1600);
        builder.energy(ENERGY, 0, 14400, 0, 0);
        builder.addInput(RESOURCES, fluid("redstone", 2400));
        builder.addInput(RESOURCES, item(AEItems.CALCULATION_PROCESSOR.item(), 0, 16));
        builder.addInput(RESOURCES, item(CellItems.CONVERGENT_CRYSTAL.item(), 0, 12));
        ore(builder, RESOURCES, "plateEnergium", 6);
        builder.addInput(RESOURCES, item(ItemName.component_heat_vent.getInstance(), 0, 2));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T2.genericStack(2));
        builder.addOutput(RESOURCES, RegistryNetworkItems.HYPERNET_GPU_T1.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "cpu_t2");

        builder = new RecipeBuilder(id("board_assembly_room/hypernet_ram_t2"), 1200);
        builder.energy(ENERGY, 0, 9600, 0, 0);
        builder.addInput(RESOURCES, fluid("gold", 864));
        builder.addInput(RESOURCES, item(AEItems.CALCULATION_PROCESSOR.item(), 0, 4));
        builder.addInput(RESOURCES, item(AEItems.LOGIC_PROCESSOR.item(), 0, 4));
        builder.addInput(RESOURCES, item(ItemName.heat_vent.getInstance(), 0, 2));
        ore(builder, RESOURCES, "plateEnergium", 2);
        builder.addOutput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T2.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "cpu_t2");

        builder = new RecipeBuilder(id("board_assembly_room/assembly_basic_7"), 80);
        builder.energy(ENERGY, 0, 3600, 0, 0);
        builder.addInput(RESOURCES, item(ItemCraftingManager.superconducting_cable, 0, 4));
        builder.addInput(RESOURCES, item(ItemName.crafting.getInstance(), 2, 2));
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotPlatinum", 2),
            oreGroup("crystalLitherite", 2));
        builder.addInput(RESOURCES, item(Items.DIAMOND, 0, 1));
        builder.addOutput(RESOURCES, item(ItemCraftingManager.super_circuit, 0, 2));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/assembly_basic_8"), 80);
        builder.energy(ENERGY, 0, 4800, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("circuitElite", 2),
            oreGroup("plateEnderium", 1));
        builder.addInput(RESOURCES, item(MekanismItems.AtomicAlloy, 0, 2));
        builder.addInput(RESOURCES, item(AEItems.SILICON_PRINT.item(), 0, 2));
        builder.addInput(RESOURCES, item(GS_Items.CRAFTING.getInstance(), 0, 1));
        builder.addInput(RESOURCES, item(ETRItems.ERODIUM_CRYSTAL, 0, 2));
        builder.addOutput(RESOURCES, item(MekanismItems.ControlCircuit, 3, 2));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/assembly_basic_9"), 100);
        builder.energy(ENERGY, 0, 6200, 0, 0);
        builder.addInput(RESOURCES, item(ItemCraftingManager.super_circuit, 0, 2));
        builder.addInput(RESOURCES, item(ItemCraftingManager.super_iridium_compress_plate, 0, 1));
        builder.addInput(RESOURCES, item(ItemCraftingManager.nano_living_metal, 0, 2));
        builder.addInput(RESOURCES, item(GS_Items.CRAFTING.getInstance(), 1, 2));
        builder.addInput(RESOURCES, item(ETRItems.ERODIUM_CRYSTAL, 0, 2));
        builder.addOutput(RESOURCES, item(ItemCraftingManager.living_circuit, 0, 2));
        recipe = builder.build();
        recipes.add(recipe);

        if (Loader.isModLoaded("super_solar_panels")) {
            builder = new RecipeBuilder(id("board_assembly_room/assembly_basic_10"), 100);
            builder.energy(ENERGY, 0, 8000, 0, 0);
            builder.addInput(RESOURCES, item(MekanismItems.ControlCircuit, 3, 1));
            builder.addInput(RESOURCES, item(ItemCraftingManager.living_circuit, 0, 1));
            builder.addInput(RESOURCES, item("super_solar_panels:crafting", 23, 1));
            builder.addInput(RESOURCES, item(ItemCraftingManager.super_iridium_compress_plate, 0, 1));
            builder.addOutput(RESOURCES, item("super_solar_panels:crafting", 44, 3));
            recipe = builder.build();
            recipes.add(recipe);
        }

        builder = new RecipeBuilder(id("board_assembly_room/assembly_basic_11"), 200);
        builder.energy(ENERGY, 0, 10000, 0, 0);
        builder.addInput(RESOURCES, item(DMLRegistry.ITEM_SOOTED_REDSTONE, 0, 16));
        dynamicInputs(builder, RESOURCES,
            oreGroup("circuitElite", 8),
            oreGroup("ingotEnergium", 8),
            oreGroup("ingotTerraAlloy", 1));
        builder.addOutput(RESOURCES, item(DMLRegistry.ITEM_DATA_MODEL_BLANK, 0, 8));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/assembly_basic_12"), 200);
        builder.energy(ENERGY, 0, 12000, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("circuitAdvanced", 4),
            oreGroup("ingotElvenElementium", 2));
        builder.addInput(RESOURCES, item(ItemCraftingManager.nano_living_metal, 0, 1));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicItems.SLATE, 2, 1));
        builder.addInput(RESOURCES, fluid("astralsorcery.liquidstarlight", 200));
        builder.addOutput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(4));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/assembly_coolant_1"), 60);
        builder.energy(ENERGY, 0, 1200, 0, 0);
        builder.addInput(RESOURCES, fluid("cryotheum", 225));
        dynamicInputs(builder, RESOURCES,
            oreGroup("circuitBasic", 2),
            oreGroup("circuitAdvanced", 1),
            oreGroup("plateSteel", 2));
        builder.addInput(RESOURCES, item(ItemName.fluid_cell.getInstance(), 0, 2));
        builder.addOutput(RESOURCES, item(ItemName.upgrade.getInstance(), 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/assembly_coolant_2"), 60);
        builder.energy(ENERGY, 0, 1200, 0, 0);
        builder.addInput(RESOURCES, fluid("liquid_helium", 250));
        dynamicInputs(builder, RESOURCES,
            oreGroup("circuitBasic", 2),
            oreGroup("circuitAdvanced", 1),
            oreGroup("plateSteel", 2));
        builder.addInput(RESOURCES, item(ItemName.fluid_cell.getInstance(), 0, 2));
        builder.addOutput(RESOURCES, item(ItemName.upgrade.getInstance(), 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/assembly_coolant_3"), 60);
        builder.energy(ENERGY, 0, 1200, 0, 0);
        builder.addInput(RESOURCES, fluid("liquid_nitrogen", 300));
        dynamicInputs(builder, RESOURCES,
            oreGroup("circuitBasic", 2),
            oreGroup("circuitAdvanced", 1),
            oreGroup("plateSteel", 2));
        builder.addInput(RESOURCES, item(ItemName.fluid_cell.getInstance(), 0, 2));
        builder.addOutput(RESOURCES, item(ItemName.upgrade.getInstance(), 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/assembly_coolant_4"), 60);
        builder.energy(ENERGY, 0, 1200, 0, 0);
        builder.addInput(RESOURCES, fluid("ice", 1500));
        dynamicInputs(builder, RESOURCES,
            oreGroup("circuitBasic", 2),
            oreGroup("circuitAdvanced", 1),
            oreGroup("plateSteel", 2));
        builder.addInput(RESOURCES, item(ItemName.fluid_cell.getInstance(), 0, 2));
        builder.addOutput(RESOURCES, item(ItemName.upgrade.getInstance(), 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/assembly_alloy_1"), 20);
        builder.energy(ENERGY, 0, 1200, 0, 0);
        ore(builder, RESOURCES, "ingotIron", 1);
        builder.addInput(RESOURCES, fluid("redstone", 10));
        builder.addOutput(RESOURCES, item(MekanismItems.EnrichedAlloy, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/assembly_alloy_2"), 30);
        builder.energy(ENERGY, 0, 1200, 0, 0);
        ore(builder, RESOURCES, "alloyAdvanced", 1);
        builder.addInput(RESOURCES, fluid("diamond", 10));
        builder.addOutput(RESOURCES, item(MekanismItems.ReinforcedAlloy, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/assembly_alloy_3"), 40);
        builder.energy(ENERGY, 0, 1200, 0, 0);
        ore(builder, RESOURCES, "alloyElite", 1);
        builder.addInput(RESOURCES, fluid("obsidian", 10));
        builder.addOutput(RESOURCES, item(MekanismItems.AtomicAlloy, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/dark_steel_wire_reel"), 100);
        builder.energy(ENERGY, 0, 1600, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("gearDarkSteel", 2),
            oreGroup("plateDarkSteel", 4),
            oreGroup("itemInfinityRod", 1));
        builder.addOutput(RESOURCES, item(RegistryPackBlocks.DARK_STEEL_WIRE_REEL, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/nickel_wire"), 40);
        builder.energy(ENERGY, 0, 800, 0, 0);
        ore(builder, RESOURCES, "plateNickel", 1);
        builder.addOutput(RESOURCES, RegistryPackItems.NICKEL_WIRE.genericStack(2));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/additional_component_0"), 1000);
        builder.energy(ENERGY, 0, 80000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V2.genericStack(8));
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V2.genericStack(4));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(4));
        builder.addInput(RESOURCES, item(InitItems.itemMisc, 18, 4));
        builder.addOutput(RESOURCES, RegistryPackItems.ADDITIONAL_COMPONENT_0.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "additional_component_loading_0");

        builder = new RecipeBuilder(id("board_assembly_room/additional_component_raw_ore"), 1000);
        builder.energy(ENERGY, 0, 80000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V2.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V2.genericStack(4));
        builder.addInput(RESOURCES, item(InitItems.itemMisc, 16, 4));
        builder.addInput(RESOURCES, item(InitItems.itemDrillUpgradeFortuneII, 0, 2));
        builder.addOutput(RESOURCES, RegistryPackItems.ADDITIONAL_COMPONENT_RAW_ORE.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "additional_component_loading_raw_ore");

        builder = new RecipeBuilder(id("board_assembly_room/estorage_cell_16m"), 400);
        builder.energy(ENERGY, 0, 16000, 0, 0);
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T2.genericStack(1));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T2.genericStack(2));
        ore(builder, RESOURCES, "dustRedstone", 32);
        builder.addInput(RESOURCES, item(CellItems.UNIVERSAL_CELL_HOUSING.item(), 0, 4));
        builder.addInput(RESOURCES, item(AEItems.FORMATION_CORE.item(), 0, 8));
        builder.addInput(RESOURCES, item(AEItems.ANNIHILATION_CORE.item(), 0, 8));
        builder.addInput(RESOURCES, item(AEItems.CERTUS_QUARTZ_CRYSTAL.item(), 0, 64));
        builder.addInput(RESOURCES, item(AEItems.CERTUS_QUARTZ_CRYSTAL.item(), 0, 64));
        builder.addOutput(RESOURCES, RegistryCoreItems.ESTORAGE_CELL_16M.genericStack(1));
        builder.parallelismSelection(RecipeParallelismSelection.fixed(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "extendable_digital_storage_subsystem_l4");

        builder = new RecipeBuilder(id("board_assembly_room/ecalculator_cell_64m"), 400);
        builder.energy(ENERGY, 0, 16000, 0, 0);
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T2.genericStack(2));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T2.genericStack(4));
        builder.addInput(RESOURCES, item(GS_Items.CRAFTING.getInstance(), 2, 1));
        builder.addInput(RESOURCES, item(ItemName.crafting.getInstance(), 4, 8));
        builder.addInput(RESOURCES, item(AEItems.FORMATION_CORE.item(), 0, 16));
        builder.addInput(RESOURCES, item(AEItems.ANNIHILATION_CORE.item(), 0, 16));
        builder.addInput(RESOURCES, item(AEItems.CERTUS_QUARTZ_CRYSTAL.item(), 0, 64));
        builder.addInput(RESOURCES, item(AEItems.CERTUS_QUARTZ_CRYSTAL.item(), 0, 64));
        builder.addOutput(RESOURCES, RegistryCoreItems.ECALCULATOR_CELL_64M.genericStack(1));
        builder.parallelismSelection(RecipeParallelismSelection.fixed(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "extendable_calculator_subsystem", "extendable_digital_storage_subsystem_l4");

        builder = new RecipeBuilder(id("board_assembly_room/hysf"), 20);
        builder.energy(ENERGY, 0, 1200, 0, 0);
        builder.addInput(RESOURCES, fluid("diamond", 10));
        ore(builder, RESOURCES, "dustObsidian", 1);
        builder.addOutput(RESOURCES, item(MekanismItems.OtherDust, 5, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/tky"), 20);
        builder.energy(ENERGY, 0, 1200, 0, 0);
        builder.addInput(RESOURCES, item(TFItems.itemMaterial, 656, 1));
        builder.addInput(RESOURCES, RegistryPackItems.ENGINEERING_BATTERY_V1.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.MINERAL_PROBE.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("board_assembly_room/decorative_brick"), 200);
        builder.energy(ENERGY, 0, 1024, 0, 0);
        builder.addInput(RESOURCES, fluid("lifeessence", 1000));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicItems.BLOOD_SHARD, 0, 1));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicBlocks.BLOOD_RUNE, 0, 1));
        builder.addOutput(RESOURCES, item(RegistrarBloodMagicBlocks.DECORATIVE_BRICK, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        var pool = new DefaultRecipePool(BoardAssemblyRoomMachine.POOL_ID, "tile.novaeng_core.board_assembly_room.name", recipes);
        register(event, pool);
        PrecisionAssemblerRecipes.registerRecipes(event, pool);
    }

    private static void research(RecipeRegistrationEvent event, MachineRecipe recipe, String... names) {
        ProcessingSupport.research(event, recipe, names);
        ProcessingSupport.research(event, PrecisionAssemblerRecipes.inheritedRecipeId(recipe.id()), names);
    }
}
