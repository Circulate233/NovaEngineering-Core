package github.kasuminova.novaeng.common.integration.recipes;

import WayofTime.bloodmagic.core.RegistrarBloodMagicBlocks;
import ae2.core.definitions.AEBlocks;
import ae2.core.definitions.AEItems;
import c4.conarm.common.ConstructsRegistry;
import cn.davidma.tinymobfarm.common.TinyMobFarm;
import cn.davidma.tinymobfarm.core.EnumMobFarm;
import cofh.thermaldynamics.init.TDBlocks;
import cofh.thermalexpansion.init.TEBlocks;
import com.blakebr0.extendedcrafting.block.ModBlocks;
import com.brandon3055.draconicevolution.DEFeatures;
import com.chocohead.gravisuite.GS_Items;
import com.glodblock.github.dmeblood.common.Registry;
import com.kamefrede.rpsideas.items.RPSItems;
import com.mrcrayfish.furniture.init.FurnitureBlocks;
import com.mrcrayfish.furniture.init.FurnitureItems;
import com.pam.harvestcraft.blocks.BlockRegistry;
import com.tfar.avaritiaio.AvaritiaIO;
import com.valkyrieofnight.em.m_basalt.features.BBlocks;
import com.valkyrieofnight.et.m_multiblocks.features.ETMBItems;
import com.valkyrieofnight.et.m_multiblocks.m_voidminer.m_ore.features.OBlocks;
import com.valkyrieofnight.et.m_resources.features.ETRItems;
import com.xinyihl.functionalstoragelegacy.misc.RegistrationHandler;
import crazypants.enderio.machines.init.MachineObject;
import fi.dy.masa.enderutilities.registry.EnderUtilitiesItems;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import hellfirepvp.astralsorcery.common.lib.BlocksAS;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import ic2.core.block.TeBlockRegistry;
import ic2.core.ref.BlockName;
import ic2.core.ref.ItemName;
import mcjty.rftools.blocks.builder.BuilderSetup;
import me.desht.modularrouters.core.RegistrarMR;
import mekanism.common.MekanismBlocks;
import mekanism.common.MekanismItems;
import mekanism.generators.common.GeneratorsBlocks;
import mekanism.generators.common.GeneratorsItems;
import mekanism.multiblockmachine.common.registries.MultiblockMachineBlocks;
import mekanism.multiblockmachine.common.registries.MultiblockMachineItems;
import morph.avaritia.init.ModItems;
import mustapelto.deepmoblearning.common.DMLRegistry;
import nc.init.NCItems;
import net.lrsoft.mets.block.MetsBlockWithTileEntity;
import net.lrsoft.mets.item.bauble.ItemBaublesManager;
import net.lrsoft.mets.item.crafting.ItemCraftingManager;
import net.lrsoft.mets.manager.BlockManager;
import net.lrsoft.mets.manager.ItemManager;
import net.minecraftforge.fml.common.Loader;
import singulariteam.eternalsingularity.item.EternalSingularityItem;
import techguns.TGBlocks;
import wanion.avaritiaddons.block.chest.BlockAvaritiaddonsChest;
import wanion.avaritiaddons.block.infinitycompressor.BlockInfinityCompressor;
import zettasword.zettaigrimoires.register.ItemsRegistry;
import zmaster587.libVulpes.api.material.MaterialRegistry;
import zmaster587.libVulpes.api.material.AllowedProducts;

final class PackCraftingRemovalData {
    private PackCraftingRemovalData() {
    }

    static void configure(PackCraftingEdits edits) {
        edits.removeOutput(AEItems.ADVANCED_MEMORY_CARD.asItem(), 0);
        edits.removeOutput(AEItems.CELL_COMPONENT_16K.asItem(), 0);
        edits.removeOutput(AEItems.CELL_COMPONENT_1K.asItem(), 0);
        edits.removeOutput(AEItems.CELL_COMPONENT_4K.asItem(), 0);
        edits.removeOutput(AEBlocks.INSCRIBER.asItem(), 0);
        edits.removeOutput(BlocksAS.blockAltar, 0);
        edits.removeOutput(ItemsAS.wand, 0);
        edits.removeOutput(morph.avaritia.init.ModBlocks.extremeCraftingTable, 0);
        edits.removeOutput(ModItems.ultimate_stew, 0);
        if (Loader.isModLoaded("avaritiaddons")) Avaritiaddons.configure(edits);
        edits.removeOutput(AvaritiaIO.ModItems.GRINDINGBALLINFINITY, 0);
        edits.removeOutput(RegistrarBloodMagicBlocks.DECORATIVE_BRICK, 0);
        edits.removeOutput(RegistrarBloodMagicBlocks.TELEPOSER, 0);
        edits.removeOutput(vazkii.botania.common.item.ModItems.blackHoleTalisman, 0);
        edits.removeOutput(vazkii.botania.common.item.ModItems.enderHand, 0);
        edits.removeOutput(vazkii.botania.common.item.ModItems.lens, 7);
        edits.removeOutput(vazkii.botania.common.block.ModBlocks.redStringRelay, 0);
        edits.removeOutput(vazkii.botania.common.block.ModBlocks.spreader, 0, 1, 2, 3);
        if (Loader.isModLoaded("cfm")) Furniture.configure(edits);

        if (Loader.isModLoaded("conarm")) ConstructsArmory.configure(edits);
        if (Loader.isModLoaded("cookingforblockheads")) CookingForBlockheads.configure(edits);

        edits.removeOutput(DMLRegistry.ITEM_DATA_MODEL_BLANK, 0);
        edits.removeOutput(DMLRegistry.getDataModel("blaze").getItem(), 0);
        edits.removeOutput(DMLRegistry.getDataModel("chaosguardian").getItem(), 0);
        edits.removeOutput(DMLRegistry.getDataModel("creeper").getItem(), 0);
        edits.removeOutput(DMLRegistry.getDataModel("dragon").getItem(), 0);
        edits.removeOutput(DMLRegistry.getDataModel("enderman").getItem(), 0);
        edits.removeOutput(DMLRegistry.getDataModel("ghast").getItem(), 0);
        edits.removeOutput(DMLRegistry.getDataModel("glitch").getItem(), 0);
        edits.removeOutput(DMLRegistry.getDataModel("guardian").getItem(), 0);
        edits.removeOutput(DMLRegistry.getDataModel("inf7yentr60py").getItem(), 0);
        edits.removeOutput(DMLRegistry.getDataModel("shulker").getItem(), 0);
        edits.removeOutput(DMLRegistry.getDataModel("skeleton").getItem(), 0);
        edits.removeOutput(DMLRegistry.getDataModel("slime").getItem(), 0);
        edits.removeOutput(DMLRegistry.getDataModel("spider").getItem(), 0);
        edits.removeOutput(DMLRegistry.getDataModel("thermal_elemental").getItem(), 0);
        edits.removeOutput(DMLRegistry.getDataModel("tinker_slime").getItem(), 0);
        edits.removeOutput(DMLRegistry.getDataModel("witch").getItem(), 0);
        edits.removeOutput(DMLRegistry.getDataModel("wither").getItem(), 0);
        edits.removeOutput(DMLRegistry.getDataModel("wither_skeleton").getItem(), 0);
        edits.removeOutput(DMLRegistry.getDataModel("zombie").getItem(), 0);
        edits.removeOutput(DMLRegistry.BLOCK_LOOT_FABRICATOR, 0);
        edits.removeOutput(DMLRegistry.ITEM_POLYMER_CLAY, 0);
        edits.removeOutput(DMLRegistry.BLOCK_SIMULATION_CHAMBER, 0);
        edits.removeOutput(DMLRegistry.BLOCK_TRIAL_KEYSTONE, 0);
        edits.removeOutput(Registry.blockDigitalWillInjectorItem, 0);
        edits.removeOutput(DEFeatures.craftingInjector, 0);
        edits.removeOutput(DEFeatures.wyvernAxe, 0);
        edits.removeOutput(DEFeatures.wyvernBoots, 0);
        edits.removeOutput(DEFeatures.wyvernBow, 0);
        edits.removeOutput(DEFeatures.wyvernChest, 0);
        edits.removeOutput(DEFeatures.wyvernHelm, 0);
        edits.removeOutput(DEFeatures.wyvernLegs, 0);
        edits.removeOutput(DEFeatures.wyvernPick, 0);
        edits.removeOutput(DEFeatures.wyvernShovel, 0);
        edits.removeOutput(DEFeatures.wyvernSword, 0);
        edits.removeOutput(MachineObject.block_crafter.getBlock(), 0);
        edits.removeOutput(MachineObject.block_reservoir.getBlock(), 0);
        edits.removeOutput(MachineObject.block_simple_crafter.getBlock(), 0);
        edits.removeOutput(EnderUtilitiesItems.BUILDERS_WAND, 0);
        edits.removeOutput(EnderUtilitiesItems.ENDER_PART, 0, 1, 2, 81);
        edits.removeOutput(EnderUtilitiesItems.HANDY_BAG, 0, 1);
        edits.removeOutput(ETRItems.LITHERITE_CRYSTAL, 0);
        edits.removeOutput(ETMBItems.tool_multiblock_assembler, 0);
        edits.removeOutput(OBlocks.VOID_ORE_MINER_1, 0);
        edits.removeOutput(OBlocks.VOID_ORE_MINER_2, 0);
        edits.removeOutput(OBlocks.VOID_ORE_MINER_3, 0);
        edits.removeOutput(OBlocks.VOID_ORE_MINER_4, 0);
        edits.removeOutput(OBlocks.VOID_ORE_MINER_5, 0);
        edits.removeOutput(OBlocks.VOID_ORE_MINER_6, 0);
        edits.removeOutput(EternalSingularityItem.instance, 0);
        edits.removeOutput(ModBlocks.blockCompressor, 0);
        edits.removeOutput(ModBlocks.blockEnderAlternator, 0);
        edits.removeOutput(ModBlocks.blockEnderCrafter, 0);
        edits.removeOutput(com.blakebr0.extendedcrafting.item.ModItems.itemMaterial, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 129);
        edits.removeOutput(com.meteor.extrabotany.common.item.ModItems.masterhandbag, 0);
        if (Loader.isModLoaded("functionalstoragelegacy")) FunctionalStorage.configure(edits);
        edits.removeOutput(GS_Items.VAJRA.getInstance(), 0);
        edits.removeOutput(BlockRegistry.marketItemBlock, 0);
        edits.removeOutput(ItemName.containment_box.getInstance(), 0);
        edits.removeOutput(ItemName.crafting.getInstance(), 5);
        edits.removeOutput(ItemName.hex_heat_storage.getInstance(), 0);
        edits.removeOutput(ItemName.lapotron_crystal.getInstance(), 0);
        edits.removeOutput(BlockName.te.getInstance(), 1, 2, 40, 52, 61, 62, 63, 67, 77, 78, 79, 80);
        edits.removeOutput(ItemName.tri_heat_storage.getInstance(), 0);
        edits.removeOutput(ItemName.upgrade.getInstance(), 0, 2);
        var siliconNugget = MaterialRegistry.getItemStackFromMaterialAndType("Silicon", AllowedProducts.getProductByName("NUGGET"));
        edits.removeOutput(siliconNugget.getItem(), siliconNugget.getMetadata());
        edits.removeOutput(MekanismBlocks.BasicBlock, 6);
        edits.removeOutput(MekanismItems.ControlCircuit, 2, 3);
        edits.removeOutput(MekanismBlocks.MachineBlock, 2, 3, 10);
        edits.removeOutput(MekanismBlocks.MachineBlock2, 0, 1);
        edits.removeOutput(MekanismBlocks.MachineBlock3, 3, 5);
        edits.removeOutput(MekanismBlocks.MachineBlock4, 10);
        edits.removeOutput(MekanismBlocks.Transmitter, 3, 4);
        edits.removeOutput(GeneratorsBlocks.Generator, 1, 6, 8);
        edits.removeOutput(GeneratorsBlocks.Reactor, 0);
        edits.removeOutput(GeneratorsItems.SolarPanel, 0);
        if (Loader.isModLoaded("mekanismmultiblockmachine")) MekanismMultiblock.configure(edits);
        edits.removeOutput(ItemManager.advancedElectricSubmachineGun, 0);
        edits.removeOutput(ItemManager.advancedIridiumSword, 0);
        edits.removeOutput(ItemManager.advancedLithiumBattery, 0);
        edits.removeOutput(ItemManager.electricFirstAidLifeSupport, 0);
        edits.removeOutput(ItemBaublesManager.electricFlightRing, 0);
        edits.removeOutput(ItemManager.electricForceFieldGenerator, 0);
        edits.removeOutput(ItemBaublesManager.electricLifeSupportRing, 0);
        edits.removeOutput(ItemManager.electricNutritionSupply, 0);
        edits.removeOutput(ItemManager.electricPlasmaGun, 0);
        edits.removeOutput(ItemManager.electricSubmachineGun, 0);
        edits.removeOutput(BlockManager.geomagneticAntenna, 0);
        edits.removeOutput(BlockManager.geomagneticPedestal, 0);
        edits.removeOutput(ItemCraftingManager.lens, 0);
        edits.removeOutput(ItemManager.lithiumBattery, 0);
        edits.removeOutput(ItemCraftingManager.living_circuit, 0);
        edits.removeOutput(ItemManager.nanoBow, 0);
        edits.removeOutput(ItemCraftingManager.super_circuit, 0);
        edits.removeOutput(ItemCraftingManager.superconducting_cable, 0);
        edits.removeOutput(ItemManager.tachyonDisruptor, 0);
        edits.removeOutput(ItemManager.tacticalLaserSubmachineGun, 0);
        edits.removeOutput(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 6, 7, 17, 18, 20, 21, 22, 23, 27, 28, 29, 30, 31, 33, 34, 41);
        edits.removeOutput(ItemCraftingManager.titanium_iron_rotor_blade, 0);
        if (Loader.isModLoaded("modularrouters")) ModularRouters.configure(edits);
        edits.removeOutput("moreplates:awakened_draconium_plate", 0);
        edits.removeOutput("moreplates:crystal_matrix_plate", 0);
        edits.removeOutput("moreplates:infinity_plate", 0);
        edits.removeOutput("moreplates:neutronium_plate", 0);
        edits.removeOutput(RegistryPackItems.FIELD_GENERATOR_V1.item(), 0);
        edits.removeOutput(NCItems.compound, 2);
        edits.removeOutput(NCItems.lithium_ion_cell, 0);
        edits.removeOutput("orevisualdetector:scanner", 0);
        edits.removeOutput(RPSItems.battlecaster, 0);
        edits.removeOutput("super_solar_panels:crafting", 3, 14, 25, 30, 31, 32, 33, 44, 48, 49, 50);
        edits.removeOutput("super_solar_panels:machines", 6, 7, 8, 9, 11, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 48, 50);
        if (Loader.isModLoaded("techguns")) Techguns.configure(edits);

        edits.removeOutput(TDBlocks.blockDuct[0], 0, 1, 2, 3, 4, 5, 6, 7, 8, 9);
        edits.removeOutput(TEBlocks.blockCache, 0);
        if (Loader.isModLoaded("tinymobfarm")) TinyMobFarmRules.configure(edits);
        if (Loader.isModLoaded("zettaigrimoires")) ZettaiGrimoires.configure(edits);
        edits.removeShaped(BBlocks.BASALT_BLOCK, 0);
        edits.removeShaped(BuilderSetup.shapeCardItem, 2);
        edits.removeShapeless(ItemCraftingManager.niobium_titanium_dust, 0);
        edits.removeId("ae2:network/blocks/inscribers");
        edits.removeId("ae2:network/cells/item_storage_components_cell_16k_part");
        edits.removeId("ae2:network/cells/item_storage_components_cell_1k_part");
        edits.removeId("ae2:network/cells/item_storage_components_cell_4k_part");
        edits.removeId("ae2:tools/advanced_memory_card");
        edits.removeId("avaritia:blocks/crafting/extreme_crafting_table");
        edits.removeId("avaritiaio:infinitygrindingball");
        edits.removeId("bloodmagic:decorative_brick_bloodstone_tile");
        edits.removeId("bloodmagic:teleposer");
        edits.removeId("botania:blackholetalisman_0");
        edits.removeId("botania:enderhand");
        edits.removeId("botania:garden_of_glass/spreader_0");
        edits.removeId("botania:lens_7");
        edits.removeId("botania:redstringrelay");
        edits.removeId("botania:spreader_0");
        edits.removeId("botania:spreader_1");
        edits.removeId("botania:spreader_2");
        edits.removeId("botania:spreader_3");
        edits.removeId("cfm:computer");
        edits.removeId("cfm:item_envelope");
        edits.removeId("cfm:item_package");
        edits.removeId("cfm:present_white");
        edits.removeId("conarm:travel_belt");
        edits.removeId("conarm:travel_sack");
        edits.removeId("cookingforblockheads:fridge");
        edits.removeId("cookingforblockheads:fruit_basket");
        edits.removeId("deepmoblearning:machines/extraction_chamber");
        edits.removeId("deepmoblearning:machines/simulation_chamber");
        edits.removeId("deepmoblearning:machines/trial_keystone");
        edits.removeId("deepmoblearning:misc/data_model_blank");
        edits.removeId("deepmoblearning:misc/polymer_clay");
        edits.removeId("deepmoblearningbm:recipe3_digital_will_injector");
        edits.removeId("enderutilities:builders_wand_old");
        edits.removeId("enderutilities:ender_part_ender_alloy_advanced");
        edits.removeId("enderutilities:ender_part_ender_alloy_basic");
        edits.removeId("enderutilities:ender_part_ender_alloy_enhanced");
        edits.removeId("enderutilities:handy_bag_basic");
        edits.removeId("enderutilities:handy_bag_large");
        edits.removeId("environmentalmaterials:m_basalt/bricks/bricks_to_normal");
        edits.removeId("environmentalmaterials:m_basalt/normal/c_block");
        edits.removeId("environmentalmaterials:m_basalt/normal/slabs/slabs_tb");
        edits.removeId("environmentalmaterials:m_basalt/normal/stairs/stairs_tb");
        edits.removeId("environmentalmaterials:m_basalt/normal/walls/hardened_stone_wall_uc");
        edits.removeId("environmentalmaterials:m_basalt/pavers/paver_to_normal");
        edits.removeId("environmentalmaterials:m_basalt/tiles/tiles_to_normal");
        edits.removeId("environmentaltech:m_multiblocks/assembler");
        edits.removeId("environmentaltech:m_multiblocks/m_void/m_ore/void_ore_miner_cont_1");
        edits.removeId("environmentaltech:m_multiblocks/m_void/m_ore/void_ore_miner_cont_2");
        edits.removeId("environmentaltech:m_multiblocks/m_void/m_ore/void_ore_miner_cont_3");
        edits.removeId("environmentaltech:m_multiblocks/m_void/m_ore/void_ore_miner_cont_4");
        edits.removeId("environmentaltech:m_multiblocks/m_void/m_ore/void_ore_miner_cont_5");
        edits.removeId("environmentaltech:m_multiblocks/m_void/m_ore/void_ore_miner_cont_6");
        edits.removeId("environmentaltech:m_resources/litherite/litherite_crystal");
        edits.removeId("environmentaltech:m_resources/litherite/normal/dc_block");
        edits.removeId("extendedcrafting:black_iron_ingot");
        edits.removeId("extendedcrafting:catalyst_ultimate");
        edits.removeId("extendedcrafting:component_ultimate");
        edits.removeId("extendedcrafting:compressor");
        edits.removeId("extendedcrafting:crafting_catalyst_crystaltine");
        edits.removeId("extendedcrafting:crafting_catalyst_elite");
        edits.removeId("extendedcrafting:crafting_catalyst_ultimate");
        edits.removeId("extendedcrafting:crafting_component_advanced");
        edits.removeId("extendedcrafting:crafting_component_basic");
        edits.removeId("extendedcrafting:crafting_component_crystaltine");
        edits.removeId("extendedcrafting:crafting_component_elite");
        edits.removeId("extendedcrafting:crafting_component_ultimate");
        edits.removeId("extendedcrafting:diamond_nugget_from");
        edits.removeId("extendedcrafting:ender_alternator");
        edits.removeId("extendedcrafting:ender_crafter");
        edits.removeId("harvestcraft:market");
        edits.removeId("mekanism:basicblock_6");
        edits.removeId("mekanism:basicblock_6_1");
        edits.removeId("mekanism:basicblock_6_2");
        edits.removeId("mekanism:basicblock_6_3");
        edits.removeId("mekanism:controlcircuit_2");
        edits.removeId("mekanism:controlcircuit_3");
        edits.removeId("mekanism:machineblock2_0");
        edits.removeId("mekanism:machineblock2_1");
        edits.removeId("mekanism:machineblock3_3");
        edits.removeId("mekanism:machineblock3_5");
        edits.removeId("mekanism:machineblock4_10");
        edits.removeId("mekanism:machineblock_10");
        edits.removeId("mekanism:machineblock_2");
        edits.removeId("mekanism:machineblock_3");
        edits.removeId("mekanism:transmitter_3");
        edits.removeId("mekanism:transmitter_3_1");
        edits.removeId("mekanism:transmitter_3_2");
        edits.removeId("mekanism:transmitter_3_3");
        edits.removeId("mekanism:transmitter_4");
        edits.removeId("mekanismgenerators:generator_1");
        edits.removeId("mekanismgenerators:generator_6");
        edits.removeId("mekanismgenerators:generator_8");
        edits.removeId("mekanismgenerators:reactor_0");
        edits.removeId("mekanismgenerators:solarpanel");
        edits.removeId("mekanismmultiblockmachine:gas_adsorption_fractionation_module");
        edits.removeId("mekanismmultiblockmachine:high_frequency_fusion_molding_module");
        edits.removeId("mekanismmultiblockmachine:largewindgenerator");
        edits.removeId("mekanismmultiblockmachine:laserlenses");
        edits.removeId("modularrouters:module/distributor_module");
        edits.removeId("modularrouters:module/sender1_module");
        edits.removeId("modularrouters:module/sender2_module");
        edits.removeId("modularrouters:module/sender3_module");
        edits.removeId("moreplates:avaritia/crystal_matrix_plate");
        edits.removeId("moreplates:avaritia/infinity_plate");
        edits.removeId("moreplates:avaritia/neutronium_plate");
        edits.removeId("moreplates:draconicevolution/awakened_draconium_plate");
        edits.removeId("packageddraconic:marked_basic_injector_uncraft");
        edits.removeId("rpsideas:battlecaster");
        edits.removeId("techguns:explosive_charge_0_tnt");
        edits.removeId("techguns:explosive_charge_1_advanced");
        edits.removeId("techguns:itemshared_65_circuitboard");
        edits.removeId("techguns:itemshared_66_circuitboardelite");
        edits.removeId("tinymobfarm:diamond_farm");
        edits.removeId("tinymobfarm:emerald_farm");
        edits.removeId("tinymobfarm:gold_farm");
        edits.removeId("tinymobfarm:inferno_farm");
        edits.removeId("tinymobfarm:ultimate_farm");
        edits.removeId("zettaigrimoires:zettai_grimoire");
    }

    // Separate classes keep absent optional mod types out of the base recipe verifier.
    private static final class Avaritiaddons {
        private static void configure(PackCraftingEdits edits) {
            edits.removeOutput(BlockAvaritiaddonsChest.INSTANCE, 1);
            edits.removeOutput(BlockInfinityCompressor.INSTANCE, 0);
        }
    }

    private static final class Furniture {
        private static void configure(PackCraftingEdits edits) {
            edits.removeOutput(FurnitureBlocks.COMPUTER, 0);
            edits.removeOutput(FurnitureItems.ENVELOPE, 0);
            edits.removeOutput(FurnitureItems.PACKAGE, 0);
            edits.removeOutput(FurnitureBlocks.PRESENT, 0);
        }
    }

    private static final class ConstructsArmory {
        private static void configure(PackCraftingEdits edits) {
            edits.removeOutput(ConstructsRegistry.travelBelt, 0);
            edits.removeOutput(ConstructsRegistry.travelSack, 0);
        }
    }

    private static final class CookingForBlockheads {
        private static void configure(PackCraftingEdits edits) {
            edits.removeOutput(net.blay09.mods.cookingforblockheads.block.ModBlocks.fridge, 0);
            edits.removeOutput(net.blay09.mods.cookingforblockheads.block.ModBlocks.fruitBasket, 0);
        }
    }

    private static final class FunctionalStorage {
        private static void configure(PackCraftingEdits edits) {
            edits.removeOutput(RegistrationHandler.MAX_STORAGE_UPGRADE, 0);
        }
    }

    private static final class MekanismMultiblock {
        private static void configure(PackCraftingEdits edits) {
            edits.removeOutput(MultiblockMachineItems.gas_adsorption_fractionation_module, 0);
            edits.removeOutput(MultiblockMachineItems.high_frequency_fusion_molding_module, 0);
            edits.removeOutput(MultiblockMachineBlocks.LargeWindGenerator, 0);
            edits.removeOutput(MultiblockMachineItems.LaserLenses, 0);
        }
    }

    private static final class ModularRouters {
        private static void configure(PackCraftingEdits edits) {
            edits.removeOutput(RegistrarMR.MODULE, 5, 6, 7, 17);
        }
    }

    private static final class Techguns {
        private static void configure(PackCraftingEdits edits) {
            edits.removeOutput(TGBlocks.EXPLOSIVE_CHARGE, 0, 1);
            edits.removeOutput(PackProcessorEdits.Techguns.SHARED_ITEM, 65, 66);
        }
    }

    private static final class TinyMobFarmRules {
        private static void configure(PackCraftingEdits edits) {
            edits.removeOutput(TinyMobFarm.itemBlockMobFarms.get(EnumMobFarm.DIAMOND.ordinal()), 0);
            edits.removeOutput(TinyMobFarm.itemBlockMobFarms.get(EnumMobFarm.EMERALD.ordinal()), 0);
            edits.removeOutput(TinyMobFarm.itemBlockMobFarms.get(EnumMobFarm.GOLD.ordinal()), 0);
            edits.removeOutput(TinyMobFarm.itemBlockMobFarms.get(EnumMobFarm.INFERNAL.ordinal()), 0);
            edits.removeOutput(TinyMobFarm.itemBlockMobFarms.get(EnumMobFarm.ULTIMATE.ordinal()), 0);
        }
    }

    private static final class ZettaiGrimoires {
        private static void configure(PackCraftingEdits edits) {
            edits.removeOutput(ItemsRegistry.ZETTAI_GRIMOIRE, 0);
        }
    }
}
