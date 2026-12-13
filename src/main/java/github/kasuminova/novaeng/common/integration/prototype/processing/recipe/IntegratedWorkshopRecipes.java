package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import WayofTime.bloodmagic.core.RegistrarBloodMagicBlocks;
import WayofTime.bloodmagic.core.RegistrarBloodMagicItems;
import ae2.api.util.AEColor;
import ae2.core.definitions.AEBlocks;
import ae2.core.definitions.AEItems;
import blusunrize.immersiveengineering.common.IEContent;
import cofh.redstonearsenal.init.RABlocks;
import cofh.thermalfoundation.init.TFItems;
import com.brandon3055.draconicevolution.DEFeatures;
import com.chocohead.gravisuite.GS_Items;
import com.circulation.circulation_networks.registry.CFNItems;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.block.DecorativeBlocks;
import com.formlesslab.ae2additions.init.ModContent;
import com.gripe.megacells.definition.MEGAItems;
import com.valkyrieofnight.et.m_resources.features.ETRItems;
import crazypants.enderio.base.init.ModObject;
import de.ellpeck.actuallyadditions.mod.blocks.InitBlocks;
import fi.dy.masa.enderutilities.registry.EnderUtilitiesItems;
import github.kasuminova.novaeng.common.block.BlockDreamEnergyPort;
import github.kasuminova.novaeng.common.block.ecotech.ecalculator.BlockECalculatorController;
import github.kasuminova.novaeng.common.block.ecotech.efabricator.BlockEFabricatorController;
import github.kasuminova.novaeng.common.block.ecotech.estorage.BlockEStorageController;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.IntegratedWorkshopMachine;
import github.kasuminova.novaeng.common.integration.recipes.PackMachineItems;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryNetworkItems;
import github.kasuminova.novaeng.common.registry.RegistryPackBlocks;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import ic2.core.ref.BlockName;
import ic2.core.ref.ItemName;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import mekanism.common.MekanismItems;
import mekanism.generators.common.GeneratorsBlocks;
import morph.avaritia.init.ModItems;
import mustapelto.deepmoblearning.common.DMLRegistry;
import net.foxmcloud.draconicadditions.DAFeatures;
import net.lrsoft.mets.item.crafting.ItemCraftingManager;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import singulariteam.eternalsingularity.item.EternalSingularityItem;
import thundr.redstonerepository.init.RedstoneRepositoryBlocks;
import vazkii.botania.common.block.ModBlocks;
import xyz.phanta.tconevo.init.TconEvoItems;
import zmaster587.advancedRocketry.api.AdvancedRocketryBlocks;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.compute;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.dynamicInputs;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.oreGroup;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.research;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.taggedItem;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class IntegratedWorkshopRecipes {
    private static final ResourceLocation RESOURCES = id("workshop/resources");
    private static final ResourceLocation ENERGY = id("workshop/energy");

    private IntegratedWorkshopRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        RecipeBuilder builder;
        MachineRecipe recipe;
        builder = new RecipeBuilder(id("workshop/decorative"), 2000);
        builder.energy(ENERGY, 0, 1000000, 0, 0);
        builder.addInput(RESOURCES, fluid("ic2uu_matter", 128000));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicBlocks.DECORATIVE_BRICK, 0, 1));
        builder.addInput(RESOURCES, item(com.meteor.extrabotany.common.block.ModBlocks.orichalcosblock, 0, 1));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicItems.ACTIVATION_CRYSTAL, 1, 1));
        builder.addOutput(RESOURCES, item(RegistrarBloodMagicBlocks.DECORATIVE_BRICK, 2, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "jingcu");
        compute(event, recipe, 200.0);

        builder = new RecipeBuilder(id("workshop/hddlz"), 2000);
        builder.energy(ENERGY, 0, 100000000, 0, 0);
        builder.addInput(RESOURCES, item(DEFeatures.craftingInjector, 3, 9));
        builder.addInput(RESOURCES, item(DEFeatures.fusionCraftingCore, 0, 1));
        builder.addInput(RESOURCES, fluid("chaotic_metal", 1440));
        builder.addInput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(32));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V3.genericStack(4));
        builder.addOutput(RESOURCES, RegistryPackItems.CHAOSTIC_DRACONIUM_RESONANT_TUBE.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 2000.0);

        builder = new RecipeBuilder(id("workshop/data_model_chaosguardian"), 1800);
        builder.energy(ENERGY, 0, 1024000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.DATA_MODEL_CARD.genericStack(1));
        builder.addInput(RESOURCES, item(DAFeatures.chaosHeart, 0, 1));
        builder.addInput(RESOURCES, RegistryPackItems.HXS.genericStack(64));
        builder.addInput(RESOURCES, item(DEFeatures.chaosShard, 0, 32));
        builder.addOutput(RESOURCES, taggedItem(DMLRegistry.getDataModel("chaosguardian").getItem(), 0, 1, tag -> tag.setInteger("tier", 0)));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 30000.0);

        builder = new RecipeBuilder(id("workshop/yltj"), 8000);
        builder.energy(ENERGY, 0, 24000000, 0, 0);
        builder.addInput(RESOURCES, fluid("neutronium", 144));
        builder.addInput(RESOURCES, item(ItemsAS.perkSeal, 0, 2));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(4));
        builder.addOutput(RESOURCES, RegistryPackItems.YLTJ.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "dyson_sphere_v2");
        compute(event, recipe, 500.0);

        builder = new RecipeBuilder(id("workshop/ymysq"), 3200);
        builder.energy(ENERGY, 0, 1000000000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V4.genericStack(8));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V4.genericStack(8));
        ore(builder, RESOURCES, "plateInfinity", 16);
        builder.addOutput(RESOURCES, RegistryPackItems.YMYSQ.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("workshop/energized_fuel_v5"), 1000);
        builder.energy(ENERGY, 0, 32768000, 0, 0);
        builder.addInput(RESOURCES, fluid("ancient_debris", 1440));
        builder.addInput(RESOURCES, item(MekanismItems.AntimatterPellet, 0, 48));
        builder.addInput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_V4.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.YMYSQ.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.FWZRLB.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_CONTAINER_V4.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "artificial_supernova");

        builder = new RecipeBuilder(id("workshop/energized_fuel_v6"), 1600);
        builder.energy(ENERGY, 0, 65536000, 0, 0);
        builder.addInput(RESOURCES, fluid("infinity_metal", 144));
        builder.addInput(RESOURCES, fluid("chaotic_metal", 144));
        builder.addInput(RESOURCES, RegistryPackItems.FWZRLB.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.HXS.genericStack(96));
        builder.addInput(RESOURCES, item(RedstoneRepositoryBlocks.blockStorage, 0, 256));
        builder.addInput(RESOURCES, item(RedstoneRepositoryBlocks.blockStorage, 1, 256));
        builder.addInput(RESOURCES, item(RABlocks.blockStorage, 1, 256));
        builder.addInput(RESOURCES, RegistryExtended.GEM_CRYSTAL_RGP.genericStack(2));
        builder.addOutput(RESOURCES, RegistryPackItems.HXSRLB.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "artificial_supernova");

        builder = new RecipeBuilder(id("workshop/assembly_line_plus_controller_plus"), 4800);
        builder.energy(ENERGY, 0, 2048000, 0, 0);
        builder.addInput(RESOURCES, item(PackMachineItems.ASSEMBLY_LINE_CONTROLLER, 0, 1));
        builder.addInput(RESOURCES, item(PackMachineItems.ACAR_CONTROLLER, 0, 1));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(32));
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V4.genericStack(8));
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V4.genericStack(16));
        builder.addInput(RESOURCES, item(PackMachineItems.DATA_PROCESSOR_T3_CONTROLLER, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.ASSEMBLY_LINE_PLUS_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "assembly_line_plus");

        builder = new RecipeBuilder(id("workshop/biogenic_simulation_computer_factory_controller"), 4800);
        builder.energy(ENERGY, 0, 20480000, 0, 0);
        builder.addInput(RESOURCES, item(PackMachineItems.COMPUTATION_CENTER_T3_CONTROLLER, 0, 1));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V3.genericStack(16));
        builder.addInput(RESOURCES, item(MEGAItems.ACCUMULATION_PROCESSOR.item(), 0, 16));
        builder.addOutput(RESOURCES, item(PackMachineItems.BIOGENIC_SIMULATION_COMPUTER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "simulation");

        builder = new RecipeBuilder(id("workshop/polymer_clayshop"), 2000);
        builder.energy(ENERGY, 0, 20480000, 0, 0);
        builder.addInput(RESOURCES, item(TconEvoItems.METAL, 36, 150));
        builder.addInput(RESOURCES, item(ModObject.itemMaterial.getItem(), 76, 150));
        builder.addInput(RESOURCES, item(TconEvoItems.MATERIAL, 0, 75));
        builder.addInput(RESOURCES, item(AEItems.SKY_DUST.item(), 0, 150));
        builder.addOutput(RESOURCES, item(DMLRegistry.ITEM_POLYMER_CLAY, 0, 6400));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "simulation");

        builder = new RecipeBuilder(id("workshop/material_sequence_processing_factory_controller"), 4800);
        builder.energy(ENERGY, 0, 20480000, 0, 0);
        builder.addInput(RESOURCES, item(DMLRegistry.BLOCK_LOOT_FABRICATOR, 0, 8));
        builder.addInput(RESOURCES, item(DMLRegistry.getLivingMatter("overworldian").getItem(), 0, 64));
        builder.addInput(RESOURCES, item(DMLRegistry.getLivingMatter("hellish").getItem(), 0, 64));
        builder.addInput(RESOURCES, item(DMLRegistry.getLivingMatter("extraterrestrial").getItem(), 0, 64));
        builder.addInput(RESOURCES, item(DMLRegistry.getLivingMatter("legend").getItem(), 0, 64));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V3.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V3.genericStack(8));
        builder.addInput(RESOURCES, item(DMLRegistry.BLOCK_INFUSED_INGOT, 0, 4));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.MATERIAL_SEQUENCE_PROCESSING_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "pristine");

        builder = new RecipeBuilder(id("workshop/additional_component_2"), 1000);
        builder.energy(ENERGY, 0, 10000000, 0, 0);
        ore(builder, RESOURCES, "crystalPladium", 64);
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V3.genericStack(16));
        builder.addInput(RESOURCES, item(ModItems.endest_pearl, 0, 16));
        builder.addInput(RESOURCES, RegistryPackItems.CHARGING_CRYSTAL_BLOCK.genericStack(8));
        builder.addInput(RESOURCES, fluid("ic2uu_matter", 6000));
        builder.addOutput(RESOURCES, RegistryPackItems.ADDITIONAL_COMPONENT_2.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "additional_component_loading_2");

        builder = new RecipeBuilder(id("workshop/additional_component_3"), 1000);
        builder.energy(ENERGY, 0, 320000000, 0, 0);
        builder.addInput(RESOURCES, item(ModItems.resource, 5, 1));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V4.genericStack(2));
        builder.addInput(RESOURCES, item(EnderUtilitiesItems.ENDER_PART, 12, 16));
        builder.addInput(RESOURCES, item(AEItems.SINGULARITY.item(), 0, 96));
        builder.addOutput(RESOURCES, RegistryPackItems.ADDITIONAL_COMPONENT_3.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "additional_component_loading_ex");

        builder = new RecipeBuilder(id("workshop/computation_center_t3_controller"), 7200);
        builder.energy(ENERGY, 0, 6144000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(32));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V3.genericStack(24));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T3.genericStack(8));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T3.genericStack(16));
        builder.addInput(RESOURCES, item(CFNItems.sourceflowCrystal, 0, 64));
        builder.addInput(RESOURCES, item(CFNItems.sourceflowCrystal, 0, 64));
        builder.addInput(RESOURCES, item(InitBlocks.blockMisc, 8, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.COMPUTATION_CENTER_T3_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "cpu_t3");
        compute(event, recipe, 350.0);

        builder = new RecipeBuilder(id("workshop/data_processor_t3_controller"), 7200);
        builder.energy(ENERGY, 0, 6144000, 0, 0);
        builder.addInput(RESOURCES, fluid("cryotheum", 64000));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(32));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T3.genericStack(8));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T3.genericStack(16));
        builder.addInput(RESOURCES, item(CFNItems.sourceflowCrystal, 0, 64));
        builder.addInput(RESOURCES, item(InitBlocks.blockMisc, 8, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.DATA_PROCESSOR_T3_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "cpu_t3");
        compute(event, recipe, 250.0);

        builder = new RecipeBuilder(id("workshop/data_processor_t4_controller"), 7200);
        builder.energy(ENERGY, 0, 409600000, 0, 0);
        builder.addInput(RESOURCES, fluid("cryotheum", 128000));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(12));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T4.genericStack(8));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T4.genericStack(16));
        builder.addInput(RESOURCES, item(CFNItems.sourceflowCrystal, 0, 64));
        builder.addInput(RESOURCES, item(CFNItems.sourceflowCrystal, 0, 64));
        ore(builder, RESOURCES, "blockCrystalMatrix", 16);
        builder.addInput(RESOURCES, item(InitBlocks.blockMisc, 8, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.DATA_PROCESSOR_T4_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "cpu_t5");
        compute(event, recipe, 2000.0);

        builder = new RecipeBuilder(id("workshop/dream_energy_port"), 720);
        builder.energy(ENERGY, 0, 4096000, 0, 0);
        builder.addInput(RESOURCES, item(CFNItems.sourceflowCrystal, 0, 512));
        builder.addInput(RESOURCES, item(CFNItems.netherforgedCrystal, 0, 64));
        builder.addInput(RESOURCES, item(CFNItems.endercoreCrystal, 0, 16));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(8));
        builder.addInput(RESOURCES, item(RegistryPackBlocks.EXTREMEMACHINEBLOCK, 0, 1));
        builder.addOutput(RESOURCES, item(BlockDreamEnergyPort.INSTANCE, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "dream_energy_core");
        compute(event, recipe, 240.0);

        builder = new RecipeBuilder(id("workshop/eco_t7_controller"), 7200);
        builder.energy(ENERGY, 0, 10240000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V2.genericStack(4));
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotTerraAlloy", 4),
            oreGroup("blockCrystalMatrix", 6));
        builder.addInput(RESOURCES, item(com.meteor.extrabotany.common.block.ModBlocks.quantummanabuffer, 0, 2));
        builder.addInput(RESOURCES, item(ModBlocks.pool, 3, 6));
        builder.addInput(RESOURCES, item(PackMachineItems.MANA_COLLECTOR_CONTROLLER, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.ECO_T7_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "eco_t7");
        compute(event, recipe, 650.0);

        builder = new RecipeBuilder(id("workshop/research_station_t3_controller"), 7200);
        builder.energy(ENERGY, 0, 204800000, 0, 0);
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T3.genericStack(6));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T3.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V3.genericStack(8));
        builder.addInput(RESOURCES, item(DEFeatures.reactorComponent, 0, 8));
        builder.addInput(RESOURCES, item(PackMachineItems.RESEARCH_STATION_T2_CONTROLLER, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.RESEARCH_STATION_T3_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "beyond_limits");

        builder = new RecipeBuilder(id("workshop/regeneration_machine_controller"), 7200);
        builder.energy(ENERGY, 0, 819200000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V4.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V5.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V5.genericStack(6));
        builder.addInput(RESOURCES, RegistryPackItems.ANTIMATTER_CORE.genericStack(2));
        ore(builder, RESOURCES, "blockInfinity", 4);
        builder.addInput(RESOURCES, item(PackMachineItems.CNRC_CONTROLLER, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.REGENERATION_MACHINE_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "regeneration_machine");
        compute(event, recipe, 12000.0);

        builder = new RecipeBuilder(id("workshop/geocentric_drill_controller"), 7200);
        builder.energy(ENERGY, 0, 102400000, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("crystalIonite", 384),
            oreGroup("crystalAethium", 192));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V4.genericStack(32));
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V4.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V4.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V3.genericStack(8));
        builder.addInput(RESOURCES, RegistryPackItems.ADDITIONAL_COMPONENT_3.genericStack(1));
        builder.addInput(RESOURCES, fluid("crystalloidneutron", 14400));
        builder.addOutput(RESOURCES, item(PackMachineItems.GEOCENTRIC_DRILL_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "secrets_of_the_planetary_depths");
        compute(event, recipe, 8000.0);

        builder = new RecipeBuilder(id("workshop/controller_lightspeed_material_accelerator"), 32000);
        builder.energy(ENERGY, 0, 65536000000L, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V4.genericStack(64));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V4.genericStack(64));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V5.genericStack(64));
        builder.addInput(RESOURCES, RegistryPackItems.ANTIMATTER_CORE.genericStack(48));
        ore(builder, RESOURCES, "ingotAlloyT3", 12);
        builder.addInput(RESOURCES, RegistryPackItems.SUPERLUMINAL_CORE.genericStack(1));
        builder.addOutput(RESOURCES, item(PackMachineItems.LIGHT_SPEED_MATERIAL_ACCELERATOR_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "breakthrough_world");
        compute(event, recipe, 120000.0);

        builder = new RecipeBuilder(id("workshop/controller_arc"), 9600);
        builder.energy(ENERGY, 0, 256000000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(32));
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V3.genericStack(16));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.ATOMIC_RECONSTRUCTOR_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "atomic_reconstructor");
        compute(event, recipe, 4200.0);

        builder = new RecipeBuilder(id("workshop/extendable_calculator_subsystem_l9_controller"), 9600);
        builder.energy(ENERGY, 0, 8192000, 0, 0);
        builder.addInput(RESOURCES, fluid("crystalloid", 6000));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T3.genericStack(8));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T3.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(8));
        builder.addInput(RESOURCES, item(ItemName.advanced_heat_vent.getInstance(), 0, 32));
        builder.addInput(RESOURCES, item(ItemName.component_heat_vent.getInstance(), 0, 64));
        builder.addInput(RESOURCES, item(AEItems.COLORED_LUMEN_PAINT_BALL.item(AEColor.MAGENTA), 0, 24));
        builder.addInput(RESOURCES, item(ItemName.crafting.getInstance(), 4, 16));
        builder.addInput(RESOURCES, item(AEBlocks.CRAFTING_MONITOR.block(), 0, 1));
        builder.addOutput(RESOURCES, item(BlockECalculatorController.L9, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "extendable_calculator_subsystem", "extendable_digital_storage_subsystem_l9");

        builder = new RecipeBuilder(id("workshop/extendable_fabricator_subsystem_l9_controller"), 9600);
        builder.energy(ENERGY, 0, 8192000, 0, 0);
        builder.addInput(RESOURCES, fluid("crystalloid", 6000));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T3.genericStack(6));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T3.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(32));
        builder.addInput(RESOURCES, item(ItemName.advanced_heat_vent.getInstance(), 0, 24));
        builder.addInput(RESOURCES, item(ItemName.component_heat_vent.getInstance(), 0, 48));
        builder.addInput(RESOURCES, item(AEItems.COLORED_LUMEN_PAINT_BALL.item(AEColor.MAGENTA), 0, 16));
        ore(builder, RESOURCES, "plateCarbon", 32);
        builder.addInput(RESOURCES, item(ModContent.ASSEMBLER_MATRIX_CRAFTER, 0, 1));
        builder.addOutput(RESOURCES, item(BlockEFabricatorController.L9, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "extendable_fabricator_subsystem", "extendable_digital_storage_subsystem_l9");

        builder = new RecipeBuilder(id("workshop/extendable_digital_storage_subsystem_l9_controller"), 9600);
        builder.energy(ENERGY, 0, 8192000, 0, 0);
        builder.addInput(RESOURCES, fluid("crystalloid", 6000));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T3.genericStack(4));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T3.genericStack(8));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(24));
        builder.addInput(RESOURCES, item(ItemName.advanced_heat_vent.getInstance(), 0, 16));
        builder.addInput(RESOURCES, item(ItemName.component_heat_vent.getInstance(), 0, 32));
        builder.addInput(RESOURCES, item(AEItems.COLORED_LUMEN_PAINT_BALL.item(AEColor.MAGENTA), 0, 16));
        ore(builder, RESOURCES, "plateDenseSteel", 32);
        builder.addInput(RESOURCES, item(AEBlocks.CONTROLLER.item(), 0, 1));
        builder.addOutput(RESOURCES, item(BlockEStorageController.L9, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "extendable_digital_storage_subsystem_l9");

        builder = new RecipeBuilder(id("workshop/melodic_smelting_plant_controller"), 7200);
        builder.energy(ENERGY, 0, 6144000, 0, 0);
        builder.addInput(RESOURCES, fluid("nitronite_fluid", 41472));
        builder.addInput(RESOURCES, item(PackMachineItems.PURPUR_SMELTING_PLANT_CONTROLLER, 0, 1));
        builder.addInput(RESOURCES, item(PackMachineItems.HIGH_TEMP_MELTING_FACTORY_CONTROLLER, 0, 1));
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V3.genericStack(18));
        dynamicInputs(builder, RESOURCES,
            oreGroup("plateMelodicAlloy", 24),
            oreGroup("gearMelodicAlloy", 12),
            oreGroup("plateStellarAlloy", 12),
            oreGroup("gearStellarAlloy", 6));
        builder.addInput(RESOURCES, RegistryPackItems.ENGINEERING_BATTERY_V3.genericStack(8));
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V3.genericStack(16));
        builder.addInput(RESOURCES, taggedItem(IEContent.blockConveyor, 0, 16, tag -> tag.setString("conveyorType", "immersiveengineering:conveyor")));
        builder.addOutput(RESOURCES, item(PackMachineItems.MELODIC_SMELTING_PLANT_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "melodic_smelting_plant");

        builder = new RecipeBuilder(id("workshop/neutron_accretion_plate_factory_controller"), 7200);
        builder.energy(ENERGY, 0, 10240000, 0, 0);
        builder.addInput(RESOURCES, item(PackMachineItems.NEUTRON_ACCRETION_PLATE_CONTROLLER, 0, 8));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(12));
        builder.addInput(RESOURCES, item("moreplates:infinity_plate", 0, 1));
        builder.addInput(RESOURCES, item(TconEvoItems.METAL, 13, 4));
        builder.addInput(RESOURCES, item(TconEvoItems.METAL, 8, 16));
        ore(builder, RESOURCES, "plateCosmicNeutronium", 64);
        builder.addOutput(RESOURCES, item(PackMachineItems.NEUTRON_ACCRETION_PLATE_FACTORY_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "neutron_accretion_plate");

        builder = new RecipeBuilder(id("workshop/phase_planet_traction_tower_factory_controller"), 7200);
        builder.energy(ENERGY, 0, 10240000, 0, 0);
        builder.addInput(RESOURCES, item(PackMachineItems.PHASE_PLANET_TRACTION_TOWER_CONTROLLER, 0, 4));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(12));
        builder.addInput(RESOURCES, item("moreplates:infinity_plate", 0, 1));
        builder.addInput(RESOURCES, item(TconEvoItems.METAL, 13, 4));
        builder.addInput(RESOURCES, item(TconEvoItems.METAL, 8, 16));
        builder.addInput(RESOURCES, RegistryPackItems.YUNSHI.genericStack(8));
        builder.addOutput(RESOURCES, item(PackMachineItems.PHASE_PLANET_TRACTION_TOWER_FACTORY_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "phase_planet_traction_tower");

        builder = new RecipeBuilder(id("workshop/controller_tidal_generator"), 9600);
        builder.energy(ENERGY, 0, 800000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(40));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V3.genericStack(12));
        ore(builder, RESOURCES, "ingotFallenStarAlloy", 20);
        builder.addInput(RESOURCES, item(EternalSingularityItem.instance, 0, 32));
        builder.addInput(RESOURCES, item(ItemsAS.craftingComponent, 0, 60));
        builder.addInput(RESOURCES, item(Blocks.PRISMARINE, 1, 60));
        builder.addOutput(RESOURCES, item(PackMachineItems.TIDAL_GENERATOR_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "tidal_generator");
        compute(event, recipe, 2700.0);

        builder = new RecipeBuilder(id("workshop/controller_ultra_zero_point_vacuum_displacer_core"), 9600);
        builder.energy(ENERGY, 0, 25600000, 0, 0);
        builder.addInput(RESOURCES, fluid("crystalloidneutron", 9216));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(48));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V2.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.CHARGING_CRYSTAL_BLOCK.genericStack(24));
        ore(builder, RESOURCES, "blockInfinity", 1);
        builder.addInput(RESOURCES, item(GeneratorsBlocks.Reactor, 0, 1));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.ULTRA_ZERO_POINT_VACUUM_DISPLACER_CORE_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "ultra_zero_point_vacuum_displacer_core");
        compute(event, recipe, 2000.0);

        builder = new RecipeBuilder(id("workshop/controller_ultra_zero_point_vacuum_displacer_casing"), 14400);
        builder.energy(ENERGY, 0, 102400000, 0, 0);
        builder.addInput(RESOURCES, fluid("crystalloid", 16000));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V4.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V3.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.WORLD_ENERGY_CORE.genericStack(1));
        builder.addInput(RESOURCES, item(PackMachineItems.ULTRA_ZERO_POINT_VACUUM_DISPLACER_CORE_CONTROLLER, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.ULTRA_ZERO_POINT_VACUUM_DISPLACER_CASING_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "ultra_zero_point_vacuum_displacer_casing");
        compute(event, recipe, 7300.0);

        builder = new RecipeBuilder(id("workshop/controller_ultra_zero_point_vacuum_displacer"), 19200);
        builder.energy(ENERGY, 0, 409600000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V4.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V4.genericStack(32));
        builder.addInput(RESOURCES, RegistryPackItems.ANTIMATTER_CORE.genericStack(6));
        builder.addInput(RESOURCES, item(PackMachineItems.ULTRA_ZERO_POINT_VACUUM_DISPLACER_CASING_CONTROLLER, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.ULTRA_ZERO_POINT_VACUUM_DISPLACER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "ultra_zero_point_vacuum_displacer");
        compute(event, recipe, 21000.0);

        builder = new RecipeBuilder(id("workshop/space_generator_controller"), 7200);
        builder.energy(ENERGY, 0, 102400000, 0, 0);
        builder.addInput(RESOURCES, fluid("crystalloid", 7680));
        builder.addInput(RESOURCES, item(ItemCraftingManager.nano_living_metal, 0, 384));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V3.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V4.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V2.genericStack(6));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T3.genericStack(6));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T3.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.CHARGING_CRYSTAL_BLOCK.genericStack(24));
        builder.addInput(RESOURCES, item(ETRItems.IONITE_CRYSTAL, 0, 256));
        builder.addOutput(RESOURCES, item(PackMachineItems.SPACE_GENERATOR_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "basic_material_research");
        compute(event, recipe, 2400.0);

        builder = new RecipeBuilder(id("workshop/starburst_reactor_controller"), 10000);
        builder.energy(ENERGY, 0, 7680000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V4.genericStack(48));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V4.genericStack(32));
        builder.addInput(RESOURCES, RegistryPackItems.ANTIMATTER_CORE.genericStack(6));
        builder.addInput(RESOURCES, RegistryPackItems.CHARGING_CRYSTAL_BLOCK.genericStack(64));
        builder.addInput(RESOURCES, RegistryPackItems.CHARGING_CRYSTAL_BLOCK.genericStack(64));
        builder.addInput(RESOURCES, item(PackMachineItems.ALPPM_CONTROLLER, 0, 1));
        builder.addInput(RESOURCES, item(PackMachineItems.ENERGY_CRYSTAL_2_CONTROLLER, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.STARBURST_REACTOR_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "starburst_reactor");
        compute(event, recipe, 24000.0);

        builder = new RecipeBuilder(id("workshop/ark_auxiliary_warehouse_controller"), 7200);
        builder.energy(ENERGY, 0, 300000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V4.genericStack(6));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V4.genericStack(2));
        builder.addInput(RESOURCES, RegistryPackItems.ANTIMATTER_CORE.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.CHARGING_CRYSTAL_BLOCK.genericStack(6));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.ARK_AUXILIARY_WAREHOUSE_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "starburst_reactor");
        compute(event, recipe, 6000.0);

        builder = new RecipeBuilder(id("workshop/controller_energy_crystal"), 6000);
        builder.energy(ENERGY, 0, 64000000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(24));
        dynamicInputs(builder, RESOURCES,
            oreGroup("blockCrystalMatrix", 24),
            oreGroup("blockElectrumFlux", 24));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V2.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.ENGINEERING_BATTERY_V4.genericStack(12));
        builder.addInput(RESOURCES, item(com.meteor.extrabotany.common.block.ModBlocks.orichalcosblock, 0, 6));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.ENERGY_CRYSTAL_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "energy_crystal");
        compute(event, recipe, 1000.0);

        builder = new RecipeBuilder(id("workshop/controller_energy_crystal_2"), 6000);
        builder.energy(ENERGY, 0, 256000000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V3.genericStack(12));
        builder.addInput(RESOURCES, item(MekanismItems.AntimatterPellet, 0, 8));
        builder.addInput(RESOURCES, RegistryPackItems.WORLD_ENERGY_CORE.genericStack(1));
        builder.addInput(RESOURCES, item(PackMachineItems.ENERGY_CRYSTAL_CONTROLLER, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.ENERGY_CRYSTAL_2_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "energy_crystal_beta");
        compute(event, recipe, 6000.0);

        builder = new RecipeBuilder(id("workshop/controller_star_collapser"), 9600);
        builder.energy(ENERGY, 0, 204800000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V3.genericStack(24));
        builder.addInput(RESOURCES, item(DEFeatures.reactorComponent, 0, 4));
        builder.addInput(RESOURCES, item(DEFeatures.particleGenerator, 0, 32));
        builder.addInput(RESOURCES, item(ModObject.blockAlloyEndergy.getBlock(), 3, 16));
        builder.addInput(RESOURCES, item(DEFeatures.draconicBlock, 0, 16));
        builder.addInput(RESOURCES, item(com.meteor.extrabotany.common.block.ModBlocks.orichalcosblock, 0, 4));
        ore(builder, RESOURCES, "gemCrystalRGP", 1);
        builder.addOutput(RESOURCES, item(PackMachineItems.STAR_COLLAPSER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "star_collapser");
        compute(event, recipe, 8500.0);

        builder = new RecipeBuilder(id("workshop/zero_factor_converter_controller"), 6000);
        builder.energy(ENERGY, 0, 1280000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(20));
        builder.addInput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(10));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V3.genericStack(4));
        builder.addInput(RESOURCES, item(ItemCraftingManager.nano_living_metal, 0, 40));
        builder.addInput(RESOURCES, item(TFItems.itemMaterial, 359, 20));
        ore(builder, RESOURCES, "ingotFallenStarAlloy", 2);
        builder.addOutput(RESOURCES, item(PackMachineItems.ZERO_FACTOR_CONVERTER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "eco_y7");
        compute(event, recipe, 450.0);

        if (Loader.isModLoaded("super_solar_panels")) {
            builder = new RecipeBuilder(id("workshop/alppm_controller"), 6000);
            builder.energy(ENERGY, 0, 750000, 0, 0);
            builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V3.genericStack(32));
            builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(24));
            builder.addInput(RESOURCES, RegistryExtended.PHOTON_CORE_VARIANT.genericStack(2));
            builder.addInput(RESOURCES, item("super_solar_panels:machines", 5, 2));
            builder.addInput(RESOURCES, item(PackMachineItems.MATERIAL_ISOMERS_CONTROLLER, 0, 1));
            builder.addOutput(RESOURCES, item(PackMachineItems.ALPPM_CONTROLLER, 0, 1));
            recipe = builder.build();
            recipes.add(recipe);
            research(event, recipe, "alppm");
            compute(event, recipe, 6000.0);
        }

        if (Loader.isModLoaded("super_solar_panels")) {
            builder = new RecipeBuilder(id("workshop/npc_controller"), 7200);
            builder.energy(ENERGY, 0, 64000000, 0, 0);
            builder.addInput(RESOURCES, fluid("crystalloidneutron", 2880));
            builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(24));
            builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V2.genericStack(24));
            builder.addInput(RESOURCES, item("super_solar_panels:crafting", 29, 24));
            builder.addInput(RESOURCES, item("super_solar_panels:machines", 10, 24));
            builder.addOutput(RESOURCES, item(PackMachineItems.NEUTRON_PARTICLE_CRYSTAL_CONTROLLER, 0, 1));
            recipe = builder.build();
            recipes.add(recipe);
            research(event, recipe, "neutron_particle_crystal");
            compute(event, recipe, 1200.0);
        }

        if (Loader.isModLoaded("super_solar_panels")) {
            builder = new RecipeBuilder(id("workshop/nsemc_controller"), 7200);
            builder.energy(ENERGY, 0, 51200000, 0, 0);
            builder.addInput(RESOURCES, fluid("crystalloidneutron", 28800));
            builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(12));
            builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V3.genericStack(8));
            builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V2.genericStack(6));
            builder.addInput(RESOURCES, item("super_solar_panels:crafting", 29, 16));
            builder.addInput(RESOURCES, item(BlockName.te.getInstance(), 64, 6));
            builder.addOutput(RESOURCES, item(PackMachineItems.NSEMC_CONTROLLER, 0, 1));
            recipe = builder.build();
            recipes.add(recipe);
            research(event, recipe, "cnrc");
            compute(event, recipe, 6000.0);
        }

        builder = new RecipeBuilder(id("workshop/Supercritical_phase_shifter_controller"), 6000);
        builder.energy(ENERGY, 0, 5120000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.ANTIMATTER_CORE.genericStack(10));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V4.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V4.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V5.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.CHARGING_CRYSTAL_BLOCK.genericStack(48));
        builder.addInput(RESOURCES, item("avaritiaio:infinitecapacitor", 0, 6));
        builder.addInput(RESOURCES, item(PackMachineItems.ENERGY_CRYSTAL_2_CONTROLLER, 0, 1));
        builder.addInput(RESOURCES, fluid("liquid_energy", 100000));
        builder.addOutput(RESOURCES, item(PackMachineItems.SUPERCRITICAL_PHASE_SHIFTER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "supercritical_shifting");
        compute(event, recipe, 26000.0);

        builder = new RecipeBuilder(id("workshop/energy_conversion_station_controller"), 7200);
        builder.energy(ENERGY, 0, 6144000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(6));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(16));
        builder.addInput(RESOURCES, item(DAFeatures.chaoticEnergyCore, 0, 6));
        ore(builder, RESOURCES, "ingotEnergium", 32);
        builder.addInput(RESOURCES, item(morph.avaritia.init.ModBlocks.resource, 2, 2));
        builder.addInput(RESOURCES, item(PackMachineItems.TINY_ENERGY_CONVERTER_CONTROLLER, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.ENERGY_CONVERSION_STATION_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "energy_conversion_station");
        compute(event, recipe, 125.0);

        builder = new RecipeBuilder(id("workshop/cnrc_controller"), 12000);
        builder.energy(ENERGY, 0, 204800000, 0, 0);
        builder.addInput(RESOURCES, fluid("crystalloidneutron", 28800));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V4.genericStack(32));
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.ANTIMATTER_CORE.genericStack(2));
        builder.addInput(RESOURCES, item(com.blakebr0.extendedcrafting.block.ModBlocks.blockCompressor, 0, 8));
        builder.addInput(RESOURCES, item(BlockName.te.getInstance(), 63, 32));
        builder.addOutput(RESOURCES, item(PackMachineItems.CNRC_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "cnrc");
        compute(event, recipe, 8500.0);

        builder = new RecipeBuilder(id("workshop/dream_energy_core_controller"), 7_200);
        builder.energy(ENERGY, 0, 4_096_000, 0, 0);
        builder.addInput(RESOURCES, item(DEFeatures.draconicBlock, 0, 369));
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotElvenElementium", 48),
            oreGroup("elvenPixieDust", 48),
            oreGroup("elvenDragonstone", 32));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(8));
        builder.addInput(RESOURCES, item(com.meteor.extrabotany.common.item.ModItems.relics, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.energyStorageCore, 0, 1));
        builder.addInput(RESOURCES, item(PackMachineItems.ALFHEIM_PORTAL_CONTROLLER, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.DREAM_ENERGY_CORE_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 240);
        research(event, recipe, "dream_energy_core");

        for (int tier = 1; tier <= 2; tier++) {
            var controller = tier == 1 ? PackMachineItems.TOKMAK_REACTOR_CONTROLLER : PackMachineItems.MK2_CONTROLLER;
            builder = new RecipeBuilder(id("workshop/" + controller.getRegistryName().getPath()), 7_200);
            builder.energy(ENERGY, 0, 4_096_000, 0, 0);
            builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(32));
            builder.addInput(RESOURCES, item(tier == 1 ? RegistryPackItems.FIELD_GENERATOR_V1 : RegistryPackItems.FIELD_GENERATOR_V2, 0, tier == 1 ? 48 : 16));
            builder.addInput(RESOURCES, RegistryPackItems.COIL_V3.genericStack(128));
            builder.addInput(RESOURCES, RegistryPackItems.COIL_V4.genericStack(48));
            builder.addInput(RESOURCES, item(GeneratorsBlocks.Reactor, 0, 1));
            builder.addOutput(RESOURCES, item(controller, 0, 1));
            recipe = builder.build();
            recipes.add(recipe);
            compute(event, recipe, 150);
            research(event, recipe, "tokmak_reactor");
        }

        for (int variant = 1; variant <= 2; variant++) {
            builder = new RecipeBuilder(id("workshop/controller_y7" + (variant == 1 ? "" : "_2")), 9_600);
            builder.energy(ENERGY, 0, 600_000, 0, 0);
            builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(32));
            builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(128));
            builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V3.genericStack(32));
            builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V3.genericStack(4));
            builder.addInput(RESOURCES, item(GS_Items.CRAFTING.getInstance(), 1, 128));
            builder.addInput(RESOURCES, item(EternalSingularityItem.instance, 0, variant == 1 ? 12 : 2));
            builder.addInput(RESOURCES, RegistryPackItems.CHARGING_CRYSTAL_BLOCK.genericStack(12));
            dynamicInputs(builder, RESOURCES,
                oreGroup("itemEnhancedMachineChassi", 2),
                oreGroup("itemUnsouledMachineChassi", 2));
            builder.addInput(RESOURCES, item(PackMachineItems.ECO_Y6_CONTROLLER, 0, 1));
            if (variant == 2) builder.addInput(RESOURCES, fluid("crystalloid", 1_000));
            builder.addOutput(RESOURCES, item(PackMachineItems.ECO_Y7_CONTROLLER, 0, 1));
            recipe = builder.build();
            recipes.add(recipe);
            compute(event, recipe, 1_200);
            research(event, recipe, "eco_y7");
        }

        builder = new RecipeBuilder(id("workshop/dyson_cloud_transmitter_controller"), 7_200);
        builder.energy(ENERGY, 0, 6_144_000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V3.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V3.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V3.genericStack(12));
        builder.addInput(RESOURCES, item(GS_Items.CRAFTING.getInstance(), 3, 8));
        ore(builder, RESOURCES, "ingotFallenStarAlloy", 4);
        builder.addOutput(RESOURCES, item(PackMachineItems.DYSON_CLOUD_TRANSMITTER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 220);
        research(event, recipe, "theory_of_dyson_cloud");

        builder = new RecipeBuilder(id("workshop/dyson_ball_management_center"), 4_800);
        builder.energy(ENERGY, 0, 20_480_000, 0, 0);
        builder.addInput(RESOURCES, item(AdvancedRocketryBlocks.blockWarpShipMonitor, 0, 32));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(32));
        builder.addInput(RESOURCES, item(PackMachineItems.DYSON_CLOUD_TRANSMITTER_CONTROLLER, 0, 1));
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V4.genericStack(8));
        builder.addInput(RESOURCES, item(MEGAItems.ACCUMULATION_PROCESSOR.item(), 0, 16));
        builder.addOutput(RESOURCES, item(PackMachineItems.DYSON_BALL_MANAGEMENT_CENTER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "dyson_sphere");

        builder = new RecipeBuilder(id("workshop/dyson_cloud_receiver"), 4_800);
        builder.energy(ENERGY, 0, 20_480_000, 0, 0);
        builder.addInput(RESOURCES, item(AEItems.SINGULARITY.item(), 0, 32));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(32));
        builder.addInput(RESOURCES, item(PackMachineItems.DYSON_CLOUD_ENERGY_RECEIVER_CONTROLLER, 0, 8));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V3.genericStack(32));
        builder.addInput(RESOURCES, item(MEGAItems.ACCUMULATION_PROCESSOR.item(), 0, 16));
        builder.addOutput(RESOURCES, item(PackMachineItems.DYSON_CLOUD_RECEIVER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "dyson_sphere");

        builder = new RecipeBuilder(id("workshop/orbital_framework_launch_site"), 4_800);
        builder.energy(ENERGY, 0, 20_480_000, 0, 0);
        builder.addInput(RESOURCES, item(AdvancedRocketryBlocks.blockWarpShipMonitor, 0, 32));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(32));
        builder.addInput(RESOURCES, item(PackMachineItems.DYSON_CLOUD_TRANSMITTER_CONTROLLER, 0, 1));
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V4.genericStack(8));
        builder.addInput(RESOURCES, item(MEGAItems.ACCUMULATION_PROCESSOR.item(), 0, 8));
        builder.addOutput(RESOURCES, item(PackMachineItems.ORBITAL_FRAMEWORK_LAUNCH_SITE_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "dyson_sphere");

        builder = new RecipeBuilder(id("workshop/transition_orbit_emitter"), 4_800);
        builder.energy(ENERGY, 0, 20_480_000, 0, 0);
        builder.addInput(RESOURCES, item(AdvancedRocketryBlocks.blockWarpShipMonitor, 0, 8));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(4));
        builder.addInput(RESOURCES, item(GeneratorsBlocks.Generator, 9, 64));
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V4.genericStack(4));
        builder.addOutput(RESOURCES, item(PackMachineItems.TRANSITION_ORBIT_EMITTER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "dyson_sphere");

        builder = new RecipeBuilder(id("workshop/xihe_star_creation_device_controller"), 14_400);
        builder.energy(ENERGY, 0, 7_680_000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V4.genericStack(48));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V4.genericStack(32));
        builder.addInput(RESOURCES, RegistryPackItems.ANTIMATTER_CORE.genericStack(10));
        builder.addInput(RESOURCES, RegistryPackItems.CHARGING_CRYSTAL_BLOCK.genericStack(128));
        builder.addInput(RESOURCES, RegistryPackItems.WORLD_ENERGY_CORE.genericStack(2));
        builder.addOutput(RESOURCES, item(PackMachineItems.XIHE_STAR_CREATION_DEVICE_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 24_000);
        research(event, recipe, "artificial_supernova");

        register(event, new DefaultRecipePool(IntegratedWorkshopMachine.POOL_ID, "tile.novaeng_core.workshop.name", recipes));
    }
}
