package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import WayofTime.bloodmagic.core.RegistrarBloodMagicBlocks;
import WayofTime.bloodmagic.core.RegistrarBloodMagicItems;
import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import ae2.api.util.AEColor;
import ae2.core.definitions.AEBlocks;
import ae2.core.definitions.AEItems;
import ae2.core.definitions.AEParts;
import blusunrize.immersiveengineering.common.IEContent;
import cofh.thermalexpansion.init.TEItems;
import com.brandon3055.draconicevolution.DEFeatures;
import com.chocohead.gravisuite.GS_Items;
import com.circulation.circulation_networks.registry.CFNItems;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.matching.NamedResourceMatcher;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.requirement.DynamicInputGroup;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourcePresenceRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.storage.HatchMode;
import com.circulation.prototype_eng.block.DecorativeBlocks;
import com.circulation.prototype_eng.block.MEAssemblyBlocks;
import com.formlesslab.ae2additions.init.ModContent;
import com.gripe.megacells.definition.MEGAItems;
import com.xinyihl.ymadditions.common.registry.Registry;
import crazypants.enderio.base.init.ModObject;
import crazypants.enderio.conduits.init.ConduitObject;
import crazypants.enderio.endergy.init.EndergyObject;
import crazypants.enderio.machines.init.MachineObject;
import de.ellpeck.actuallyadditions.mod.blocks.InitBlocks;
import electroblob.wizardry.registry.WizardryItems;
import github.kasuminova.novaeng.common.block.ecotech.ecalculator.BlockECalculatorController;
import github.kasuminova.novaeng.common.block.ecotech.efabricator.BlockEFabricatorController;
import github.kasuminova.novaeng.common.block.ecotech.estorage.BlockEStorageController;
import github.kasuminova.novaeng.common.integration.prototype.PackHatchItems;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.IndustrialMechanicalArmMachine;
import github.kasuminova.novaeng.common.integration.recipes.PackMachineItems;
import github.kasuminova.novaeng.common.registry.RegistryCoreItems;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryNetworkItems;
import github.kasuminova.novaeng.common.registry.RegistryPackBlocks;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import hellfirepvp.astralsorcery.common.lib.BlocksAS;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import ic2.core.block.TeBlockRegistry;
import ic2.core.ref.BlockName;
import ic2.core.ref.ItemName;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import jackyy.avaritiatweaks.compat.botania.BotaniaCompat;
import mcjty.rftools.blocks.screens.ScreenSetup;
import mekanism.common.MekanismBlocks;
import mekanism.common.MekanismItems;
import mekanism.generators.common.GeneratorsBlocks;
import mekanism.multiblockmachine.common.registries.MultiblockMachineItems;
import morph.avaritia.init.ModItems;
import nc.init.NCBlocks;
import net.lrsoft.mets.block.MetsBlockWithTileEntity;
import net.lrsoft.mets.item.crafting.ItemCraftingManager;
import net.lrsoft.mets.manager.BlockManager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import slimeknights.tconstruct.shared.TinkerCommons;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import vazkii.botania.common.block.ModBlocks;

import java.util.function.Predicate;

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
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.add;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class IndustrialMechanicalArmRecipes {
    private static final ResourceLocation RESOURCES = id("machine_arm/resources");
    private static final ResourceLocation ENERGY = id("machine_arm/energy");

    private IndustrialMechanicalArmRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        RecipeBuilder builder;
        MachineRecipe recipe;
        builder = new RecipeBuilder(id("machine_arm/orevisualdetector_scanner"), 600);
        builder.energy(ENERGY, 0, 102400, 0, 0);
        builder.addInput(RESOURCES, item(ScreenSetup.screenBlock, 0, 64));
        builder.addInput(RESOURCES, item(GeneratorsBlocks.Generator, 5, 1));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(16));
        builder.addInput(RESOURCES, item(ItemName.crafting.getInstance(), 4, 4));
        builder.addInput(RESOURCES, RegistryPackItems.ENGINEERING_BATTERY_V3.genericStack(1));
        builder.addOutput(RESOURCES, item("orevisualdetector:scanner", 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("machine_arm/iridescentobservatory_controller"), 2400);
        builder.energy(ENERGY, 0, 384000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V1.genericStack(48));
        dynamicInputs(builder, RESOURCES,
            oreGroup("manaDiamond", 48),
            oreGroup("elvenDragonstone", 24),
            oreGroup("manaPearl", 48),
            oreGroup("elvenPixieDust", 24));
        builder.addInput(RESOURCES, item(BlocksAS.blockAltar, 3, 1));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.IRIDESCENTOBSERVATORY_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "iridescentobservatory");

        builder = new RecipeBuilder(id("machine_arm/phaseinsolator_controller"), 2400);
        builder.energy(ENERGY, 0, 384000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V1.genericStack(24));
        builder.addInput(RESOURCES, item(IEContent.blockMetalDevice1, 13, 8));
        builder.addInput(RESOURCES, item(BlocksAS.treeBeacon, 0, 4));
        ore(builder, RESOURCES, "goldweave", 4);
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.PHASEINSOLATOR_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "phaseinsolator");

        builder = new RecipeBuilder(id("machine_arm/stellaformer_controller"), 3200);
        builder.energy(ENERGY, 0, 768000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V2.genericStack(12));
        builder.addInput(RESOURCES, item(Blocks.QUARTZ_BLOCK, 0, 48));
        builder.addInput(RESOURCES, item(Blocks.OBSIDIAN, 0, 48));
        builder.addInput(RESOURCES, item(ModItems.resource, 1, 8));
        builder.addInput(RESOURCES, item(PackMachineItems.ION_GENERATOR_CONTROLLER, 0, 2));
        builder.addOutput(RESOURCES, item(PackMachineItems.STELLAFORMER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "stellaformer");

        builder = new RecipeBuilder(id("machine_arm/stellargenerator_controller"), 4000);
        builder.energy(ENERGY, 0, 1024000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V2.genericStack(12));
        builder.addInput(RESOURCES, item(GS_Items.CRAFTING.getInstance(), 1, 48));
        builder.addInput(RESOURCES, item(Blocks.QUARTZ_BLOCK, 0, 48));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.STELLARGENERATOR_CONTROLLER, 0, 1));
        var crystal = taggedItem(ItemsAS.celestialCrystal, 0, 1, tag -> {
            var properties = new NBTTagCompound();
            properties.setInteger("purity", 100);
            var astral = new NBTTagCompound();
            astral.setTag("crystalProperties", properties);
            tag.setTag("astralsorcery", astral);
        });
        builder.addRequirement(RecipeRequirements.RESOURCE_PRESENCE.requirement(id("machine_arm/pure_crystal"),
            new ResourcePresenceRequirement(conditionalInput("pure_crystal", crystal,
                tag -> tag.getCompoundTag("astralsorcery").getCompoundTag("crystalProperties").getInteger("purity") == 100))));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "stellargenerator");

        builder = new RecipeBuilder(id("machine_arm/phase_lense_controller"), 1200);
        builder.energy(ENERGY, 0, 256000, 0, 0);
        builder.addInput(RESOURCES, item(PackMachineItems.LARGE_METALLURGICAL_COMPLEX_CONTROLLER, 0, 1));
        builder.addInput(RESOURCES, item(MachineObject.block_enhanced_alloy_smelter.getBlock(), 0, 12));
        dynamicInputs(builder, RESOURCES,
            oreGroup("obsidian", 64),
            oreGroup("blockQuartz", 64));
        builder.addInput(RESOURCES, item(TinkerCommons.blockFirewood, 1, 48));
        builder.addInput(RESOURCES, item(WizardryItems.magic_crystal, 1, 24));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.PHASELENSE_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "phaselense");

        builder = new RecipeBuilder(id("machine_arm/emo"), 800);
        builder.energy(ENERGY, 0, 512_000, 0, 0);
        builder.addInput(RESOURCES, fluid("lifeessence", 256_000));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicBlocks.DEMON_CRUCIBLE, 0, 4));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicBlocks.DEMON_PYLON, 0, 4));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicBlocks.SOUL_FORGE, 0, 4));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicBlocks.DEMON_CRYSTALLIZER, 0, 4));
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(16));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicBlocks.DECORATIVE_BRICK, 0, 64));
        builder.addOutput(RESOURCES, item(PackMachineItems.SPIRIT_FORGE_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "emo");

        builder = new RecipeBuilder(id("machine_arm/data_processor_t2_controller"), 800);
        builder.energy(ENERGY, 0, 64000, 0, 0);
        builder.addInput(RESOURCES, fluid("ic2coolant", 16000));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T2.genericStack(3));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T2.genericStack(6));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(16));
        builder.addInput(RESOURCES, item(ItemName.advanced_heat_vent.getInstance(), 0, 6));
        builder.addInput(RESOURCES, item(ItemName.component_heat_vent.getInstance(), 0, 12));
        ore(builder, RESOURCES, "plateCopper", 32);
        builder.addInput(RESOURCES, item(CFNItems.sourceflowCrystal, 0, 24));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.DATA_PROCESSOR_T2_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "cpu_t2");

        builder = new RecipeBuilder(id("machine_arm/research_station_t2_controller"), 2400);
        builder.energy(ENERGY, 0, 768000, 0, 0);
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T2.genericStack(6));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T2.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(16));
        builder.addInput(RESOURCES, item(ItemCraftingManager.diamond_lens, 0, 4));
        builder.addInput(RESOURCES, item(ItemName.advanced_heat_vent.getInstance(), 0, 8));
        builder.addInput(RESOURCES, item(ItemName.component_heat_vent.getInstance(), 0, 16));
        ore(builder, RESOURCES, "plateCopper", 48);
        builder.addInput(RESOURCES, item(CFNItems.sourceflowCrystal, 0, 16));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.RESEARCH_STATION_T2_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "the_eve_of_a_technological_revolution");

        builder = new RecipeBuilder(id("machine_arm/computation_center_t2_controller"), 2400);
        builder.energy(ENERGY, 0, 768000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(32));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V2.genericStack(24));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T2.genericStack(8));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T2.genericStack(16));
        builder.addInput(RESOURCES, item(ItemName.advanced_heat_vent.getInstance(), 0, 10));
        builder.addInput(RESOURCES, item(ItemName.component_heat_vent.getInstance(), 0, 20));
        ore(builder, RESOURCES, "plateCopper", 64);
        builder.addInput(RESOURCES, item(CFNItems.sourceflowCrystal, 0, 48));
        builder.addInput(RESOURCES, item(AEParts.SMART_DENSE_CABLE.item(AEColor.TRANSPARENT), 0, 16));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.COMPUTATION_CENTER_T2_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "the_eve_of_a_technological_revolution");

        builder = new RecipeBuilder(id("machine_arm/mineral_dissolver_controller"), 1600);
        builder.energy(ENERGY, 0, 256000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(32));
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V2.genericStack(24));
        builder.addInput(RESOURCES, item(MekanismBlocks.MachineBlock2, 6, 1));
        builder.addInput(RESOURCES, item(MekanismBlocks.MachineBlock2, 7, 2));
        builder.addInput(RESOURCES, item(MekanismBlocks.MachineBlock2, 8, 4));
        builder.addInput(RESOURCES, item(MekanismBlocks.MachineBlock2, 3, 6));
        builder.addInput(RESOURCES, item(MekanismBlocks.MachineBlock, 9, 8));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.MINERAL_DISSOLVER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "mineral_dissolver");

        builder = new RecipeBuilder(id("machine_arm/material_entropy_converter_controller"), 3600);
        builder.energy(ENERGY, 0, 768000, 0, 0);
        builder.addInput(RESOURCES, fluid("crystal_matrix", 2304));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(12));
        ore(builder, RESOURCES, "ingotAlloyT1", 6);
        builder.addInput(RESOURCES, item(PackMachineItems.ION_GENERATOR_CONTROLLER, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.MATERIAL_ENTROPY_CONVERTER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "material_entropy_converter");

        builder = new RecipeBuilder(id("machine_arm/mana_collector_controller"), 3600);
        builder.energy(ENERGY, 0, 768000, 0, 0);
        builder.addInput(RESOURCES, fluid("crystal_matrix", 2304));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(12));
        dynamicInputs(builder, RESOURCES,
            oreGroup("elvenPixieDust", 32),
            oreGroup("ingotTerrasteel", 16));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.MANA_COLLECTOR_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "mana_collector");

        builder = new RecipeBuilder(id("machine_arm/black_dragon_lotus_controller"), 3600);
        builder.energy(ENERGY, 0, 768000, 0, 0);
        builder.addInput(RESOURCES, fluid("crystal_matrix", 2304));
        builder.addInput(RESOURCES, item(Items.CHORUS_FRUIT, 0, 64));
        dynamicInputs(builder, RESOURCES,
            oreGroup("elvenDragonstone", 32),
            oreGroup("ingotTerraAlloy", 6));
        builder.addInput(RESOURCES, item(Items.SKULL, 5, 1));
        builder.addInput(RESOURCES, item(PackMachineItems.MANA_COLLECTOR_CONTROLLER, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.BLACK_DRAGON_LOTUS_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "black_dragon_lotus");

        builder = new RecipeBuilder(id("machine_arm/energized_fuel_container_v1"), 800);
        builder.energy(ENERGY, 0, 128000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(2));
        ore(builder, RESOURCES, "plateWillowalloy", 4);
        builder.addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_CONTAINER_V1.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "crystal_injector");

        builder = new RecipeBuilder(id("machine_arm/energized_fuel_container_v2"), 1600);
        builder.energy(ENERGY, 0, 512000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(2));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(4));
        builder.addInput(RESOURCES, item(ItemCraftingManager.neutron_plate, 0, 4));
        builder.addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_CONTAINER_V2.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "tokmak_reactor");

        builder = new RecipeBuilder(id("machine_arm/energized_fuel_container_v3"), 2400);
        builder.energy(ENERGY, 0, 2048000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V2.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(2));
        ore(builder, RESOURCES, "plateDraconicMetal", 3);
        builder.addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_CONTAINER_V3.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "energy_crystal");

        builder = new RecipeBuilder(id("machine_arm/energized_fuel_container_v4"), 3200);
        builder.energy(ENERGY, 0, 8192000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V3.genericStack(2));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(4));
        ore(builder, RESOURCES, "plateChaoticMetal", 3);
        builder.addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_CONTAINER_V4.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "beyond_limits");

        builder = new RecipeBuilder(id("machine_arm/me_item_output_bus"), 200);
        builder.energy(ENERGY, 0, 32000, 0, 0);
        builder.addInput(RESOURCES, item(PackHatchItems.Family.RESOURCE.item(HatchMode.OUTPUT, 5), 0, 1));
        builder.addInput(RESOURCES, item(AEBlocks.INTERFACE.item(), 0, 1));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(2));
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V2.genericStack(4));
        builder.addOutput(RESOURCES, item(MEAssemblyBlocks.resources().get(1), 0, 2));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("machine_arm/me_item_input_bus"), 200);
        builder.energy(ENERGY, 0, 32000, 0, 0);
        builder.addInput(RESOURCES, item(PackHatchItems.Family.RESOURCE.item(HatchMode.INPUT, 5), 0, 1));
        builder.addInput(RESOURCES, item(AEBlocks.INTERFACE.item(), 0, 1));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(2));
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V2.genericStack(4));
        builder.addOutput(RESOURCES, item(MEAssemblyBlocks.resources().get(0), 0, 2));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("machine_arm/me_pattern_provider"), 300);
        builder.energy(ENERGY, 0, 128000, 0, 0);
        builder.addInput(RESOURCES, item(MEAssemblyBlocks.resources().get(0), 0, 1));
        builder.addInput(RESOURCES, RegistryCoreItems.ESTORAGE_CELL_16M.genericStack(1));
        builder.addInput(RESOURCES, item(AEItems.PATTERN_EXPANSION_CARD.item(), 0, 2));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(4));
        builder.addInput(RESOURCES, item(AEItems.COLORED_PAINT_BALL.item(AEColor.LIGHT_GRAY), 0, 4));
        builder.addOutput(RESOURCES, item(MEAssemblyBlocks.pattern(), 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("machine_arm/me_pattern_mirror_image"), 300);
        builder.energy(ENERGY, 0, 128000, 0, 0);
        builder.addInput(RESOURCES, item(MEAssemblyBlocks.pattern(), 0, 1));
        builder.addInput(RESOURCES, item(InitBlocks.blockPhantomface, 0, 1));
        builder.addInput(RESOURCES, item(InitBlocks.blockPhantomLiquiface, 0, 1));
        builder.addInput(RESOURCES, item(Registry.blockNetworkHub, 0, 1));
        builder.addInput(RESOURCES, item(MEGAItems.ACCUMULATION_PROCESSOR.item(), 0, 8));
        builder.addOutput(RESOURCES, item(MEAssemblyBlocks.mirror(), 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("machine_arm/reinforced_vent"), 200);
        builder.energy(ENERGY, 0, 32000, 0, 0);
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V3.genericStack(4));
        builder.addOutput(RESOURCES, item(RegistryPackBlocks.REINFORCED_VENT, 0, 2));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("machine_arm/additional_component_1"), 1000);
        builder.energy(ENERGY, 0, 320000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V3.genericStack(8));
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V2.genericStack(8));
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V3.genericStack(4));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(4));
        builder.addInput(RESOURCES, item(MultiblockMachineItems.LaserLenses, 0, 1));
        builder.addOutput(RESOURCES, RegistryPackItems.ADDITIONAL_COMPONENT_1.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "additional_component_loading_1");

        builder = new RecipeBuilder(id("machine_arm/extreme_machine_casing"), 200);
        builder.energy(ENERGY, 0, 256000, 0, 0);
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        dynamicInputs(builder, RESOURCES,
            oreGroup("plateWillowalloy", 4),
            oreGroup("ingotElectrumFlux", 1));
        builder.addInput(RESOURCES, item(MekanismItems.OtherDust, 5, 2));
        builder.addOutput(RESOURCES, item(RegistryPackBlocks.EXTREMEMACHINEBLOCK, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("machine_arm/arkmachineblock"), 1200);
        builder.energy(ENERGY, 0, 1024000, 0, 0);
        builder.addInput(RESOURCES, item(RegistryPackBlocks.EXTREMEMACHINEBLOCK, 0, 8));
        builder.addInput(RESOURCES, RegistryExtended.CIRCUIT_EXTREME.genericStack(8));
        ore(builder, RESOURCES, "ingotArk", 1);
        builder.addOutput(RESOURCES, item(RegistryPackBlocks.ARKMACHINEBLOCK, 0, 8));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("machine_arm/void_miner_factory_controller"), 1200);
        builder.energy(ENERGY, 0, 96000, 0, 0);
        builder.addInput(RESOURCES, fluid("melodic_alloy", 3456));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T2.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V1.genericStack(8));
        dynamicInputs(builder, RESOURCES,
            oreGroup("gemDimensionalShard", 16),
            oreGroup("pearlEnderEye", 12));
        builder.addInput(RESOURCES, item(PackMachineItems.SMALL_ORE_DRILL_CONTROLLER, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.VOID_MINER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "void_miner");

        builder = new RecipeBuilder(id("machine_arm/different_world_controller"), 1200);
        builder.energy(ENERGY, 0, 96000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V2.genericStack(12));
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotAlloyT1", 6),
            oreGroup("gemDimensionalShard", 32),
            oreGroup("netherStar", 6));
        builder.addInput(RESOURCES, item(PackMachineItems.VOID_MINER_CONTROLLER, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.DIFFERENT_WORLD_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "different_world");

        builder = new RecipeBuilder(id("machine_arm/mana_ore_drill_controller"), 3600);
        builder.energy(ENERGY, 0, 768000, 0, 0);
        builder.addInput(RESOURCES, item(vazkii.botania.common.item.ModItems.terraPick, 0, 1));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(12));
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotTerraAlloy", 8),
            oreGroup("manaPearl", 36));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V2.genericStack(12));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addInput(RESOURCES, item(PackMachineItems.VOID_MINER_CONTROLLER, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.MANA_ORE_DRILL_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "mana_ore_drill");

        builder = new RecipeBuilder(id("machine_arm/orichalcos_drill_controller"), 3600);
        builder.energy(ENERGY, 0, 768000, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("plateElvenElementium", 32),
            oreGroup("plateTerrasteel", 16),
            oreGroup("ingotOrichalcos", 4));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V2.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V2.genericStack(6));
        builder.addInput(RESOURCES, item(PackMachineItems.MANA_ORE_DRILL_CONTROLLER, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.ORICHALCOS_DRILL_CONTROLLER, 0, 1));
        builder.addRequirement(RecipeRequirements.RESOURCES.requirement(id("machine_arm/charged_terrapick"),
            conditionalInput("charged_terrapick", taggedItem(vazkii.botania.common.item.ModItems.terraPick, 0, 1, tag -> tag.setInteger("mana", 100000000)),
                tag -> tag.getInteger("mana") >= 100000000)));
        recipe = add(builder, line("novaeng.machine_arm.jei.charged_terrapick", "100,000,000")).build();
        recipes.add(recipe);
        research(event, recipe, "orichalcos_drill");
        compute(event, recipe, 550.0);

        builder = new RecipeBuilder(id("machine_arm/numerical_control_machine_controller"), 800);
        builder.energy(ENERGY, 0, 96000, 0, 0);
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T2.genericStack(1));
        ore(builder, RESOURCES, "actuator", 32);
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V2.genericStack(24));
        builder.addInput(RESOURCES, item(NCBlocks.pressurizer, 0, 6));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.NUMERICAL_CONTROL_MACHINE_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "numerical_control_machine");

        builder = new RecipeBuilder(id("machine_arm/workshop_controller"), 4800);
        builder.energy(ENERGY, 0, 2048000, 0, 0);
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T2.genericStack(8));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T2.genericStack(6));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V3.genericStack(48));
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V3.genericStack(16));
        builder.addInput(RESOURCES, item(AEItems.WIRELESS_RECEIVER.item(), 0, 8));
        builder.addInput(RESOURCES, item(ModObject.itemMaterial.getItem(), 44, 4));
        builder.addInput(RESOURCES, item(InitBlocks.blockMisc, 8, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.WORKSHOP_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "assembly_line");

        builder = new RecipeBuilder(id("machine_arm/acar_controller"), 7200);
        builder.energy(ENERGY, 0, 3072000, 0, 0);
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T2.genericStack(6));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T2.genericStack(3));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V3.genericStack(48));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V2.genericStack(24));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.ACAR_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "assembly_line");

        builder = new RecipeBuilder(id("machine_arm/assembly_line_controller"), 4800);
        builder.energy(ENERGY, 0, 2048000, 0, 0);
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T2.genericStack(4));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T2.genericStack(2));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V3.genericStack(32));
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V3.genericStack(16));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.ASSEMBLY_LINE_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "assembly_line");

        builder = new RecipeBuilder(id("machine_arm/crystal_injector_controller"), 600);
        builder.energy(ENERGY, 0, 128000, 0, 0);
        builder.addInput(RESOURCES, fluid("crystal_matrix", 2880));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(8));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V3.genericStack(4));
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V3.genericStack(12));
        builder.addInput(RESOURCES, item(WizardryItems.grand_crystal, 0, 12));
        ore(builder, RESOURCES, "ingotTerraAlloy", 2);
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.CRYSTAL_INJECTOR_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "crystal_injector");

        builder = new RecipeBuilder(id("machine_arm/extendable_calculator_subsystem_l4_controller"), 1600);
        builder.energy(ENERGY, 0, 64000, 0, 0);
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T2.genericStack(6));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T2.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(8));
        builder.addInput(RESOURCES, item(ItemName.heat_vent.getInstance(), 0, 12));
        builder.addInput(RESOURCES, item(ItemName.component_heat_vent.getInstance(), 0, 24));
        builder.addInput(RESOURCES, item(AEItems.COLORED_LUMEN_PAINT_BALL.item(AEColor.BLACK), 0, 24));
        builder.addInput(RESOURCES, item(ItemName.crafting.getInstance(), 4, 16));
        builder.addInput(RESOURCES, item(AEBlocks.CRAFTING_MONITOR.block(), 0, 1));
        builder.addOutput(RESOURCES, item(BlockECalculatorController.L4, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "extendable_calculator_subsystem", "extendable_digital_storage_subsystem_l4");

        builder = new RecipeBuilder(id("machine_arm/extendable_calculator_subsystem_l6_controller"), 9600);
        builder.energy(ENERGY, 0, 512000, 0, 0);
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T2.genericStack(12));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T2.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(8));
        builder.addInput(RESOURCES, item(ItemName.advanced_heat_vent.getInstance(), 0, 24));
        builder.addInput(RESOURCES, item(ItemName.component_heat_vent.getInstance(), 0, 48));
        builder.addInput(RESOURCES, item(AEItems.COLORED_LUMEN_PAINT_BALL.item(AEColor.LIGHT_GRAY), 0, 24));
        builder.addInput(RESOURCES, item(ItemName.crafting.getInstance(), 4, 16));
        builder.addInput(RESOURCES, item(AEBlocks.CRAFTING_MONITOR.block(), 0, 1));
        builder.addOutput(RESOURCES, item(BlockECalculatorController.L6, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "extendable_calculator_subsystem", "extendable_digital_storage_subsystem_l6");

        builder = new RecipeBuilder(id("machine_arm/extendable_fabricator_subsystem_l4_controller"), 1600);
        builder.energy(ENERGY, 0, 64000, 0, 0);
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T2.genericStack(4));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T2.genericStack(8));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(24));
        builder.addInput(RESOURCES, item(ItemName.heat_vent.getInstance(), 0, 9));
        builder.addInput(RESOURCES, item(ItemName.component_heat_vent.getInstance(), 0, 18));
        builder.addInput(RESOURCES, item(AEItems.COLORED_LUMEN_PAINT_BALL.item(AEColor.BLACK), 0, 16));
        ore(builder, RESOURCES, "plateCarbon", 32);
        builder.addInput(RESOURCES, item(ModContent.ASSEMBLER_MATRIX_CRAFTER, 0, 1));
        builder.addOutput(RESOURCES, item(BlockEFabricatorController.L4, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "extendable_fabricator_subsystem", "extendable_digital_storage_subsystem_l4");

        builder = new RecipeBuilder(id("machine_arm/extendable_fabricator_subsystem_l6_controller"), 9600);
        builder.energy(ENERGY, 0, 512000, 0, 0);
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T2.genericStack(9));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T2.genericStack(18));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(24));
        builder.addInput(RESOURCES, item(ItemName.advanced_heat_vent.getInstance(), 0, 18));
        builder.addInput(RESOURCES, item(ItemName.component_heat_vent.getInstance(), 0, 36));
        builder.addInput(RESOURCES, item(AEItems.COLORED_LUMEN_PAINT_BALL.item(AEColor.LIGHT_GRAY), 0, 16));
        ore(builder, RESOURCES, "plateCarbon", 32);
        builder.addInput(RESOURCES, item(ModContent.ASSEMBLER_MATRIX_CRAFTER, 0, 1));
        builder.addOutput(RESOURCES, item(BlockEFabricatorController.L6, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "extendable_fabricator_subsystem", "extendable_digital_storage_subsystem_l6");

        builder = new RecipeBuilder(id("machine_arm/extendable_digital_storage_subsystem_l4_controller"), 1600);
        builder.energy(ENERGY, 0, 64000, 0, 0);
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T2.genericStack(3));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T2.genericStack(6));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(16));
        builder.addInput(RESOURCES, item(ItemName.heat_vent.getInstance(), 0, 6));
        builder.addInput(RESOURCES, item(ItemName.component_heat_vent.getInstance(), 0, 12));
        builder.addInput(RESOURCES, item(AEItems.COLORED_LUMEN_PAINT_BALL.item(AEColor.BLACK), 0, 16));
        ore(builder, RESOURCES, "plateDenseSteel", 32);
        builder.addInput(RESOURCES, item(AEBlocks.CONTROLLER.item(), 0, 1));
        builder.addOutput(RESOURCES, item(BlockEStorageController.L4, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "extendable_digital_storage_subsystem_l4");

        builder = new RecipeBuilder(id("machine_arm/extendable_digital_storage_subsystem_l6_controller"), 9600);
        builder.energy(ENERGY, 0, 512000, 0, 0);
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T2.genericStack(6));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T2.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(16));
        builder.addInput(RESOURCES, item(ItemName.advanced_heat_vent.getInstance(), 0, 12));
        builder.addInput(RESOURCES, item(ItemName.component_heat_vent.getInstance(), 0, 24));
        builder.addInput(RESOURCES, item(AEItems.COLORED_LUMEN_PAINT_BALL.item(AEColor.LIGHT_GRAY), 0, 16));
        ore(builder, RESOURCES, "plateDenseSteel", 32);
        builder.addInput(RESOURCES, item(AEBlocks.CONTROLLER.item(), 0, 1));
        builder.addOutput(RESOURCES, item(BlockEStorageController.L6, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "extendable_digital_storage_subsystem_l6");

        builder = new RecipeBuilder(id("machine_arm/controller_y6"), 4800);
        builder.energy(ENERGY, 0, 1536000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(48));
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V3.genericStack(96));
        builder.addInput(RESOURCES, RegistryPackItems.CHARGING_CRYSTAL.genericStack(64));
        builder.addInput(RESOURCES, item(ItemName.iridium_reflector.getInstance(), 0, 16));
        ore(builder, RESOURCES, "ingotCrystalMatrix", 16);
        builder.addInput(RESOURCES, item(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 37, 12));
        builder.addOutput(RESOURCES, item(PackMachineItems.ECO_Y6_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "eco_y6");

        builder = new RecipeBuilder(id("machine_arm/illum_pool_controller"), 2400);
        builder.energy(ENERGY, 0, 512000, 0, 0);
        builder.addInput(RESOURCES, fluid("astralsorcery.liquidstarlight", 20000));
        builder.addInput(RESOURCES, item(ItemsAS.craftingComponent, 4, 16));
        builder.addInput(RESOURCES, item(ModBlocks.pool, 3, 9));
        builder.addInput(RESOURCES, item(BlocksAS.starlightInfuser, 0, 3));
        builder.addInput(RESOURCES, item(vazkii.botania.common.item.ModItems.manaResource, 1, 16));
        builder.addInput(RESOURCES, item(ModBlocks.shimmerrock, 0, 16));
        builder.addInput(RESOURCES, item(ModBlocks.shimmerwoodPlanks, 0, 32));
        builder.addInput(RESOURCES, item(ItemsAS.useableDust, 0, 64));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.ILLUM_POOL_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "illum_pool");

        builder = new RecipeBuilder(id("machine_arm/purpur_smelting_plant_controller"), 2400);
        builder.energy(ENERGY, 0, 2048000, 0, 0);
        builder.addInput(RESOURCES, fluid("osram_fluid", 432));
        builder.addInput(RESOURCES, item(PackMachineItems.PURPUR_FURANCE_CONTROLLER, 0, 2));
        builder.addInput(RESOURCES, item(PackMachineItems.HIGH_TEMP_MELTING_FACTORY_CONTROLLER, 0, 1));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V2.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V2.genericStack(6));
        builder.addInput(RESOURCES, RegistryPackItems.ENGINEERING_BATTERY_V2.genericStack(4));
        builder.addOutput(RESOURCES, item(PackMachineItems.PURPUR_SMELTING_PLANT_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "purpur_smelting_plant");

        builder = new RecipeBuilder(id("machine_arm/chemical_complex_controller"), 1200);
        builder.energy(ENERGY, 0, 96000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(8));
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V2.genericStack(8));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V1.genericStack(16));
        builder.addInput(RESOURCES, taggedItem(MekanismBlocks.Transmitter, 2, 16, tag -> tag.setInteger("tier", 3)));
        builder.addInput(RESOURCES, item(IEContent.blockMetalDevice0, 5, 4));
        builder.addInput(RESOURCES, item(ItemName.rotor_carbon.getInstance(), 0, 1));
        builder.addInput(RESOURCES, item(ItemName.rotor_carbon.getInstance(), 0, 1));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.CHEMICAL_COMPLEX_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "chemical_complex");

        builder = new RecipeBuilder(id("machine_arm/fluix_factory_controller"), 1200);
        builder.energy(ENERGY, 0, 96000, 0, 0);
        builder.addInput(RESOURCES, item(ConduitObject.item_liquid_conduit.getItem(), 2, 16));
        builder.addInput(RESOURCES, item(EndergyObject.itemEndergyConduit.getItem(), 10, 8));
        builder.addInput(RESOURCES, item(ConduitObject.item_item_conduit.getItem(), 0, 8));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T2.genericStack(4));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V2.genericStack(5));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(5));
        builder.addInput(RESOURCES, RegistryPackItems.ENGINEERING_BATTERY_V2.genericStack(5));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(5));
        builder.addInput(RESOURCES, item(AEBlocks.GROWTH_ACCELERATOR.item(), 0, 10));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.FLUIX_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "fluix_factory");

        builder = new RecipeBuilder(id("machine_arm/large_electrolyzer_controller"), 1200);
        builder.energy(ENERGY, 0, 64000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(8));
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V2.genericStack(8));
        builder.addInput(RESOURCES, taggedItem(MekanismBlocks.Transmitter, 2, 16, tag -> tag.setInteger("tier", 3)));
        builder.addInput(RESOURCES, item(ConduitObject.item_liquid_conduit.getItem(), 2, 16));
        builder.addInput(RESOURCES, item(ItemCraftingManager.superconducting_cable, 0, 16));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.LARGE_ELECTROLYZER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "large_electrolyzer");

        if (Loader.isModLoaded("super_solar_panels")) {
            builder = new RecipeBuilder(id("machine_arm/large_metallurgical_complex_controller"), 1200);
            builder.energy(ENERGY, 0, 96000, 0, 0);
            builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(8));
            builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V2.genericStack(8));
            builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V1.genericStack(16));
            builder.addInput(RESOURCES, taggedItem(MekanismBlocks.Transmitter, 2, 16, tag -> tag.setInteger("tier", 3)));
            builder.addInput(RESOURCES, item(ConduitObject.item_liquid_conduit.getItem(), 2, 16));
            builder.addInput(RESOURCES, taggedItem(IEContent.blockConveyor, 0, 8, tag -> tag.setString("conveyorType", "immersiveengineering:conveyor")));
            builder.addInput(RESOURCES, item("super_solar_panels:rotor_carbon2", 0, 1));
            builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
            builder.addOutput(RESOURCES, item(PackMachineItems.LARGE_METALLURGICAL_COMPLEX_CONTROLLER, 0, 1));
            recipe = builder.build();
            recipes.add(recipe);
            research(event, recipe, "large_metallurgical_complex");
        }

        builder = new RecipeBuilder(id("machine_arm/neutron_accretion_plate_controller"), 3600);
        builder.energy(ENERGY, 0, 1024000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(12));
        builder.addInput(RESOURCES, item(morph.avaritia.init.ModBlocks.neutron_collector, 0, 16));
        builder.addInput(RESOURCES, item(ItemCraftingManager.niobium_titanium_plate, 0, 64));
        builder.addInput(RESOURCES, item(ItemCraftingManager.niobium_titanium_plate, 0, 64));
        builder.addInput(RESOURCES, item(ItemCraftingManager.neutron_plate, 0, 48));
        builder.addInput(RESOURCES, item(ItemCraftingManager.super_iridium_compress_plate, 0, 8));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.NEUTRON_ACCRETION_PLATE_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "neutron_accretion_plate");

        builder = new RecipeBuilder(id("machine_arm/phase_planet_traction_tower_controller"), 7200);
        builder.energy(ENERGY, 0, 720000, 0, 0);
        builder.addInput(RESOURCES, item(AEItems.METEORITE_COMPASS.item(), 0, 7));
        builder.addInput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(11));
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V3.genericStack(2));
        builder.addInput(RESOURCES, item(GS_Items.CRAFTING.getInstance(), 4, 16));
        dynamicInputs(builder, RESOURCES,
            oreGroup("blockElectricalSteel", 7),
            oreGroup("blockSkyStone", 60),
            oreGroup("blockObsidiorite", 60));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.PHASE_PLANET_TRACTION_TOWER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "phase_planet_traction_tower");

        builder = new RecipeBuilder(id("machine_arm/soul_fabrication_ritual_builder_controller"), 2400);
        builder.energy(ENERGY, 0, 512000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(32));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicItems.ACTIVATION_CRYSTAL, 1, 1));
        builder.addInput(RESOURCES, item(DEFeatures.mobSoul, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.mobSoul, 0, 1));
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotSentientMetal", 11),
            oreGroup("ingotBoundMetal", 45));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicItems.BLOOD_SHARD, 0, 14));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicItems.SENTIENT_SWORD, 0, 1));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicBlocks.DEMON_CRYSTAL, 1, 1));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicBlocks.DEMON_CRYSTAL, 2, 1));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicBlocks.DEMON_CRYSTAL, 3, 1));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicBlocks.DEMON_CRYSTAL, 4, 1));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.SOUL_FABRICATION_RITUAL_BUILDER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "soul_fabrication_ritual_builder");

        if (Loader.isModLoaded("super_solar_panels")) {
            builder = new RecipeBuilder(id("machine_arm/ion_generator_controller"), 1200);
            builder.energy(ENERGY, 0, 128000, 0, 0);
            builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_GPU_T1.genericStack(16));
            ore(builder, RESOURCES, "circuitUltimate", 16);
            builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V1.genericStack(12));
            builder.addInput(RESOURCES, item("super_solar_panels:machines", 25, 4));
            builder.addInput(RESOURCES, item("super_solar_panels:crafting", 0, 2));
            builder.addInput(RESOURCES, item("super_solar_panels:crafting", 13, 1));
            builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
            builder.addOutput(RESOURCES, item(PackMachineItems.ION_GENERATOR_CONTROLLER, 0, 1));
            recipe = builder.build();
            recipes.add(recipe);
            research(event, recipe, "ion_generator");
        }

        builder = new RecipeBuilder(id("machine_arm/di_ci_controller"), 3200);
        builder.energy(ENERGY, 0, 768000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(32));
        builder.addInput(RESOURCES, item(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 21, 16));
        builder.addInput(RESOURCES, item(BlockManager.geomagneticPedestal, 0, 64));
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V3.genericStack(24));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.DI_CI_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "di_ci");

        if (Loader.isModLoaded("super_solar_panels")) {
            builder = new RecipeBuilder(id("machine_arm/solar_panel_1_controller"), 1600);
            builder.energy(ENERGY, 0, 128000, 0, 0);
            builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V1.genericStack(8));
            builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(32));
            ore(builder, RESOURCES, "gemBoronArsenide", 48);
            builder.addInput(RESOURCES, item("super_solar_panels:crafting", 17, 48));
            builder.addInput(RESOURCES, item(PackMachineItems.SOLAR_PANEL_0_CONTROLLER, 0, 1));
            builder.addOutput(RESOURCES, item(PackMachineItems.SOLAR_PANEL_1_CONTROLLER, 0, 1));
            recipe = builder.build();
            recipes.add(recipe);
            research(event, recipe, "solar_panel_1");
        }

        builder = new RecipeBuilder(id("machine_arm/controller_neutron_activator"), 2400);
        builder.energy(ENERGY, 0, 256000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V1.genericStack(16));
        dynamicInputs(builder, RESOURCES,
            oreGroup("sheetHDPE", 32),
            oreGroup("blockCopper", 32));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.NEUTRON_ACTIVATOR_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "neutron_activator");

        builder = new RecipeBuilder(id("machine_arm/ALCM_controller"), 3200);
        builder.energy(ENERGY, 0, 768000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(48));
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V3.genericStack(32));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(16));
        builder.addInput(RESOURCES, item(MachineObject.block_solar_panel.getBlock(), 6, 10));
        builder.addInput(RESOURCES, item(MekanismBlocks.BasicBlock, 8, 32));
        builder.addOutput(RESOURCES, item(PackMachineItems.ADVANCED_LIQUID_CONVERSION_MACHINE_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "advanced_liquid_conversion_machine");

        if (Loader.isModLoaded("super_solar_panels")) {
            builder = new RecipeBuilder(id("machine_arm/material_isomers_controller"), 3600);
            builder.energy(ENERGY, 0, 128000, 0, 0);
            builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(24));
            builder.addInput(RESOURCES, RegistryPackItems.COIL_V3.genericStack(12));
            ore(builder, RESOURCES, "ingotBlueAlloy", 6);
            builder.addInput(RESOURCES, item("super_solar_panels:crafting", 34, 1));
            builder.addInput(RESOURCES, item(PackMachineItems.MATERIAL_ENTROPY_CONVERTER_CONTROLLER, 0, 1));
            builder.addOutput(RESOURCES, item(PackMachineItems.MATERIAL_ISOMERS_CONTROLLER, 0, 1));
            recipe = builder.build();
            recipes.add(recipe);
            research(event, recipe, "material_isomers");
        }

        builder = new RecipeBuilder(id("machine_arm/life_extracts_altar_controller"), 2400);
        builder.energy(ENERGY, 0, 512000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(16));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicBlocks.BLOOD_RUNE, 0, 256));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicItems.ACTIVATION_CRYSTAL, 0, 1));
        builder.addInput(RESOURCES, item(Items.NETHER_STAR, 0, 4));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicBlocks.DECORATIVE_BRICK, 0, 64));
        builder.addInput(RESOURCES, item(ModItems.resource, 1, 4));
        builder.addOutput(RESOURCES, item(PackMachineItems.LIFE_EXTRACTS_ALTAR_CONTROLLER, 0, 1));
        builder.addInput(RESOURCES, taggedItem(RegistrarBloodMagicBlocks.BLOOD_TANK, 4, 1, tag -> {
            var fluid = new NBTTagCompound();
            fluid.setString("FluidName", "lifeessence");
            fluid.setInteger("Amount", 256000);
            tag.setTag("Fluid", fluid);
        }));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "life_extracts_altar");

        builder = new RecipeBuilder(id("machine_arm/energy_converter"), 3200);
        builder.energy(ENERGY, 0, 768000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(6));
        builder.addInput(RESOURCES, item(DEFeatures.draconicEnergyCore, 0, 6));
        builder.addInput(RESOURCES, item(AEItems.ANNIHILATION_CORE.item(), 0, 32));
        ore(builder, RESOURCES, "ingotEnergium", 32);
        builder.addInput(RESOURCES, item(morph.avaritia.init.ModBlocks.resource, 2, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.ENERGY_CONVERTER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "energy_converter");

        builder = new RecipeBuilder(id("machine_arm/tiny_energy_converter"), 1200);
        builder.energy(ENERGY, 0, 768000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(4));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(2));
        builder.addInput(RESOURCES, item(DEFeatures.draconicEnergyCore, 0, 2));
        builder.addInput(RESOURCES, item(AEItems.ANNIHILATION_CORE.item(), 0, 8));
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotEnergium", 8),
            oreGroup("ingotCrystalMatrix", 2));
        builder.addOutput(RESOURCES, item(PackMachineItems.TINY_ENERGY_CONVERTER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "energy_converter");

        builder = new RecipeBuilder(id("machine_arm/energy_liquefier"), 3200);
        builder.energy(ENERGY, 0, 768_000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(6));
        builder.addInput(RESOURCES, item(DEFeatures.draconicEnergyCore, 0, 6));
        builder.addInput(RESOURCES, item(AEItems.FORMATION_CORE.item(), 0, 32));
        ore(builder, RESOURCES, "ingotEnergium", 32);
        builder.addInput(RESOURCES, item(morph.avaritia.init.ModBlocks.resource, 2, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.ENERGY_LIQUEFIER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "energy_converter");

        builder = new RecipeBuilder(id("machine_arm/weather_generator_controller"), 800);
        builder.energy(ENERGY, 0, 96_000, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("itemVibrantCrystal", 24),
            oreGroup("gemCrystalFlux", 16));
        builder.addInput(RESOURCES, item(WizardryItems.magic_crystal, 3, 8));
        builder.addInput(RESOURCES, item(PackMachineItems.SOLAR_PANEL_0_CONTROLLER, 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.WEATHER_GENERATOR_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "weather_generator");

        builder = new RecipeBuilder(id("machine_arm/zhuixing"), 800);
        builder.energy(ENERGY, 0, 512_000, 0, 0);
        builder.addInput(RESOURCES, fluid("lifeessence", 256_000));
        builder.addInput(RESOURCES, RegistryPackItems.CXYUNSHI.genericStack(1));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicBlocks.RITUAL_STONE, 0, 108));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicBlocks.RITUAL_CONTROLLER, 0, 1));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicItems.ACTIVATION_CRYSTAL, 1, 1));
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(16));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicBlocks.DECORATIVE_BRICK, 0, 64));
        builder.addOutput(RESOURCES, item(PackMachineItems.FALLING_STAR_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "zhuixing");

        builder = new RecipeBuilder(id("machine_arm/alfheim_portal_controller"), 3_600);
        builder.energy(ENERGY, 0, 512_000, 0, 0);
        builder.addInput(RESOURCES, item(ModBlocks.alfPortal, 0, 12));
        builder.addInput(RESOURCES, item(ModBlocks.livingwood, 5, 64));
        builder.addInput(RESOURCES, item(BotaniaCompat.gaiaBlock, 0, 6));
        builder.addInput(RESOURCES, item(ModBlocks.storage, 1, 6));
        builder.addInput(RESOURCES, item(com.meteor.extrabotany.common.block.ModBlocks.quantummanabuffer, 0, 1));
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(24));
        builder.addInput(RESOURCES, item(PackMachineItems.MANA_COLLECTOR_CONTROLLER, 0, 1));
        builder.addInput(RESOURCES, item(com.meteor.extrabotany.common.item.ModItems.lens, 6, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.ALFHEIM_PORTAL_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "alfheim_portal");

        builder = new RecipeBuilder(id("machine_arm/controller_precision_assembler"), 2_400);
        builder.energy(ENERGY, 0, 768_000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V2.genericStack(20));
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V2.genericStack(20));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V1.genericStack(12));
        dynamicInputs(builder, RESOURCES,
            oreGroup("circuitUltimate", 30),
            oreGroup("plateWillowalloy", 30));
        builder.addInput(RESOURCES, item(ModItems.resource, 1, 8));
        builder.addOutput(RESOURCES, item(PackMachineItems.PRECISION_ASSEMBLER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "precision_assembler");

        builder = new RecipeBuilder(id("machine_arm/molten_casting"), 1_200);
        builder.energy(ENERGY, 0, 96_000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(8));
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V2.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V1.genericStack(16));
        builder.addInput(RESOURCES, item(ConduitObject.item_liquid_conduit.getItem(), 2, 16));
        builder.addInput(RESOURCES, item(TEItems.itemAugment, 304, 64));
        builder.addInput(RESOURCES, item(TinkerSmeltery.smelteryController, 0, 1));
        builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.MOLTEN_CASTING_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "large_metallurgical_complex");

        for (int tier = 1; tier <= 2; tier++) {
            builder = new RecipeBuilder(id("machine_arm/reactor_ic2_2_controller_t" + tier + "_cpu"), 800);
            builder.energy(ENERGY, 0, 64_000, 0, 0);
            builder.addInput(RESOURCES, item(tier == 1 ? RegistryNetworkItems.HYPERNET_CPU_T1 : RegistryNetworkItems.HYPERNET_CPU_T2, 0, tier == 1 ? 5 : 1));
            builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(tier == 1 ? 12 : 4));
            builder.addInput(RESOURCES, item(ItemName.advanced_heat_vent.getInstance(), 0, 8));
            builder.addInput(RESOURCES, item(ItemName.component_heat_vent.getInstance(), 0, 24));
            builder.addInput(RESOURCES, item(ItemName.containment_plating.getInstance(), 0, 24));
            builder.addInput(RESOURCES, item(BlockName.te.getInstance(), 134, 1));
            builder.addInput(RESOURCES, item(BlockName.te.getInstance(), 22, 1));
            builder.addInput(RESOURCES, item(DecorativeBlocks.all()[0], 0, 1));
            builder.addOutput(RESOURCES, item(PackMachineItems.REACTOR_IC2_2_CONTROLLER, 0, 1));
            recipe = builder.build();
            recipes.add(recipe);
            research(event, recipe, "reactor_ic2_2");
        }

        builder = new RecipeBuilder(id("machine_arm/dyson_cloud_energy_receiver_controller"), 7_200);
        builder.energy(ENERGY, 0, 6_144_000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V3.genericStack(4));
        builder.addInput(RESOURCES, item(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 21, 4));
        builder.addInput(RESOURCES, item(BlockManager.geomagneticAntenna, 0, 8));
        builder.addInput(RESOURCES, item(CFNItems.sourceflowCrystal, 0, 32));
        builder.addInput(RESOURCES, RegistryPackItems.CHARGING_CRYSTAL.genericStack(1));
        builder.addOutput(RESOURCES, item(PackMachineItems.DYSON_CLOUD_ENERGY_RECEIVER_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "theory_of_dyson_cloud");

        register(event, new DefaultRecipePool(IndustrialMechanicalArmMachine.POOL_ID, "tile.novaeng_core.machine_arm.name", recipes));
    }

    private static ResourceRequirement conditionalInput(String name, GenericStack display,
                                                        Predicate<NBTTagCompound> condition) {
        var expected = (AEItemKey) display.what();
        var matcher = new NamedResourceMatcher(id("machine_arm/" + name), (candidate, _) -> {
            if (!(candidate instanceof AEItemKey item) || item.getItem() != expected.getItem()
                || item.getReadOnlyStack().getMetadata() != expected.getReadOnlyStack().getMetadata()) return false;
            var tag = item.getReadOnlyStack().getTagCompound();
            return tag != null && condition.test(tag);
        });
        var group = new DynamicInputGroup(matcher, expected, display.amount(), ObjectLists.singleton(expected), Integer.MAX_VALUE);
        return new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
            ObjectLists.emptyList(), false, ResourceChance.ALWAYS, null,
            ObjectLists.emptyList(), ObjectLists.singleton(group));
    }
}
