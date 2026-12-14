package github.kasuminova.novaeng.common.integration.recipes;

import WayofTime.bloodmagic.core.RegistrarBloodMagicItems;
import ae2.core.definitions.AEBlocks;
import cn.davidma.tinymobfarm.common.TinyMobFarm;
import cn.davidma.tinymobfarm.core.EnumMobFarm;
import cofh.thermalfoundation.init.TFItems;
import com.brandon3055.draconicevolution.DEFeatures;
import com.chocohead.gravisuite.GS_Items;
import com.pam.harvestcraft.item.ItemRegistry;
import crazypants.enderio.base.init.ModObject;
import crazypants.enderio.conduits.init.ConduitObject;
import crazypants.enderio.endergy.init.EndergyObject;
import crazypants.enderio.machines.init.MachineObject;
import github.kasuminova.novaeng.common.integration.recipes.ArtisanPackRecipes.Extra;
import github.kasuminova.novaeng.common.integration.recipes.ArtisanPackRecipes.Tool;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import ic2.core.block.TeBlockRegistry;
import ic2.core.ref.BlockName;
import ic2.core.ref.ItemName;
import mekanism.common.MekanismBlocks;
import mekanism.common.MekanismItems;
import mekanism.generators.common.GeneratorsBlocks;
import mekanism.generators.common.GeneratorsItems;
import mustapelto.deepmoblearning.common.DMLRegistry;
import net.lrsoft.mets.block.MetsBlockWithTileEntity;
import net.lrsoft.mets.item.crafting.ItemCraftingManager;
import net.lrsoft.mets.manager.BlockManager;
import net.lrsoft.mets.manager.ItemManager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fml.common.Loader;
import thundr.redstonerepository.init.RedstoneRepositoryItems;
import vazkii.botania.common.item.ModItems;

import static github.kasuminova.novaeng.common.integration.recipes.ArtisanPackRecipes.shaped;
import static github.kasuminova.novaeng.common.integration.recipes.ArtisanPackRecipes.shapeless;
import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.ingredient;
import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.stack;
import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.tagged;

public final class AdditionalArtisanRecipes {
    private AdditionalArtisanRecipes() {
    }

    public static void register() {
        shaped("engineer", "artisan/002", stack(BlockName.te.getInstance(), 63),
            null, null, new Tool[]{new Tool("artisansSpanner", 120), new Tool("artisansDriver", 65), new Tool("artisansSolderer", 90)}, Extra.NONE,
            "ABCBA",
            "DEFED",
            "GHIHG",
            "DJKJD",
            "ALMNA",
            'A', stack(BlockName.resource.getInstance(), 11),
            'B', stack(ModObject.itemAlloyEndergyIngot.getItem(), 3),
            'C', stack(EndergyObject.itemCapacitorStellar.getItem()),
            'D', "plateDenseSteel",
            'E', stack(BlockName.resource.getInstance(), 13),
            'F', stack(com.meteor.extrabotany.common.item.ModItems.material, 1),
            'G', stack(ItemCraftingManager.niobium_titanium_plate),
            'H', "circuitElite",
            'I', stack(RegistryPackItems.ENGINEERING_BATTERY_V3),
            'J', "plateWillowalloy",
            'K', stack(ItemName.iridium_reflector.getInstance()),
            'L', stack(TFItems.itemMaterial, 326),
            'M', ingredient(tagged(stack(RegistrarBloodMagicItems.BLOOD_ORB), "orb", "bloodmagic:archmage")),
            'N', stack(TFItems.itemMaterial, 358));

        if (Loader.isModLoaded("super_solar_panels")) {
            shaped("engineer", "artisan/003", stack(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 22),
                null, FluidRegistry.getFluidStack("ic2uu_matter", 4000), new Tool[]{new Tool("artisansSpanner", 200), new Tool("artisansSolderer", 140)}, Extra.NONE,
                "ABCBA",
                "DEFED",
                "GHIHG",
                "DEJED",
                "AKCLA",
                'A', stack(BlockName.resource.getInstance(), 13),
                'B', stack(com.meteor.extrabotany.common.item.ModItems.material, 1),
                'C', stack(RegistryPackItems.FIELD_GENERATOR_V1),
                'D', stack(ItemName.crafting.getInstance(), 4),
                'E', stack(Blocks.GLOWSTONE),
                'F', stack(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 2),
                'G', stack(ItemCraftingManager.living_circuit),
                'H', stack(ItemCraftingManager.super_iridium_compress_plate),
                'I', stack(ModObject.blockAlloyEndergy.getItem(), 3),
                'J', stack("super_solar_panels:crafting", 44),
                'K', ingredient(tagged(stack(MekanismBlocks.BasicBlock2, 3), "tier", 2)),
                'L', ingredient(tagged(stack(MekanismBlocks.BasicBlock2, 4), "tier", 2)));
        }

        shaped("engineer", "artisan/005", tagged(stack(ItemManager.electricFirstAidLifeSupport), "charge", 1000000.0),
            null, null, new Tool[]{new Tool("artisansSpanner", 160)}, Extra.NONE,
            "ABABA",
            "CDEDC",
            "ABABA",
            'A', stack(ItemCraftingManager.neutron_plate),
            'B', stack(ItemName.crafting.getInstance(), 4),
            'C', stack(GS_Items.CRAFTING.getInstance(), 1),
            'D', stack(RegistryPackItems.INDUSTRIAL_CIRCUIT_V3),
            'E', stack(RegistryPackItems.ENGINEERING_BATTERY_V2));

        if (Loader.isModLoaded("super_solar_panels")) {
            shaped("engineer", "artisan/006", tagged(stack(ItemManager.electricForceFieldGenerator), "charge", 1000000.0),
                null, null, new Tool[]{new Tool("artisansSpanner", 240)}, Extra.NONE,
                "ABCBA",
                "DEFED",
                "ABCBA",
                'A', stack(ItemName.crafting.getInstance(), 4),
                'B', stack(ItemCraftingManager.neutron_plate),
                'C', stack(RegistryPackItems.INDUSTRIAL_CIRCUIT_V2),
                'D', stack(ModObject.itemAlloyEndergyIngot.getItem(), 3),
                'E', stack(RegistryPackItems.ENGINEERING_BATTERY_V2),
                'F', stack("super_solar_panels:crafting", 15));
        }

        shapeless("chef", "artisan/013", stack(ItemRegistry.oysterrawItem), new Tool[]{new Tool("artisansCuttingBoard", 1)}, Extra.NONE,
            "listAllfishfresh");

        shaped("blacksmith", "artisan/014", stack(ItemManager.nanoBow),
            null, null, new Tool[]{new Tool("artisansCutters", 100), new Tool("artisansSpanner", 50)}, Extra.NONE,
            "  AAB",
            " C  D",
            "A  D ",
            "A D  ",
            "ED   ",
            'A', stack(ItemCraftingManager.nano_living_metal),
            'B', stack(ItemName.crafting.getInstance(), 6),
            'C', stack(RegistryPackItems.FIELD_GENERATOR_V1),
            'D', stack(ModItems.manaResource, 16),
            'E', stack(RegistryPackItems.ENGINEERING_BATTERY_V2));

        shaped("engineer", "artisan/022", stack(GeneratorsBlocks.Generator, 6),
            new Object[]{stack(ItemName.crafting.getInstance(), 32, 3)}, null, new Tool[]{new Tool("artisansSpanner", 6), new Tool("artisansSolderer", 12)}, new Extra[]{new Extra(0, stack(Items.IRON_INGOT, 0, 3), 0.5F), new Extra(1, stack(Items.IRON_INGOT, 0, 3), 0.25F), new Extra(2, stack(Items.IRON_INGOT, 0, 3), 0.1F)},
            "ABA",
            "ACA",
            "DED",
            'A', stack(MekanismItems.Ingot, 1),
            'B', "circuitBasic",
            'C', stack(MekanismItems.ControlCircuit),
            'D', stack(MekanismItems.EnrichedAlloy),
            'E', stack(MekanismItems.EnergyTablet));

        shapeless("blacksmith", "artisan/023", stack(TFItems.itemMaterial, 32), new Tool[]{new Tool("artisansHammer", 1)}, Extra.NONE,
            stack(Items.IRON_INGOT));

        shapeless("blacksmith", "artisan/024", stack(TFItems.itemMaterial, 33), new Tool[]{new Tool("artisansHammer", 1)}, Extra.NONE,
            stack(Items.GOLD_INGOT));

        shapeless("blacksmith", "artisan/025", stack(TFItems.itemMaterial, 321), new Tool[]{new Tool("artisansHammer", 1)}, Extra.NONE,
            "ingotTin");

        shapeless("blacksmith", "artisan/026", stack(TFItems.itemMaterial, 320), new Tool[]{new Tool("artisansHammer", 1)}, Extra.NONE,
            "ingotCopper");

        shapeless("blacksmith", "artisan/027", stack(TFItems.itemMaterial, 322), new Tool[]{new Tool("artisansHammer", 1)}, Extra.NONE,
            "ingotSilver");

        shapeless("blacksmith", "artisan/028", stack(TFItems.itemMaterial, 323), new Tool[]{new Tool("artisansHammer", 1)}, Extra.NONE,
            "ingotLead");

        shapeless("blacksmith", "artisan/029", stack(TFItems.itemMaterial, 324), new Tool[]{new Tool("artisansHammer", 1)}, Extra.NONE,
            "ingotAluminum");

        shapeless("blacksmith", "artisan/030", stack(TFItems.itemMaterial, 325), new Tool[]{new Tool("artisansHammer", 1)}, Extra.NONE,
            "ingotNickel");

        shapeless("blacksmith", "artisan/031", stack(TFItems.itemMaterial, 326), new Tool[]{new Tool("artisansHammer", 1)}, Extra.NONE,
            "ingotPlatinum");

        shapeless("blacksmith", "artisan/032", stack(TFItems.itemMaterial, 327), new Tool[]{new Tool("artisansHammer", 1)}, Extra.NONE,
            "ingotIridium");

        shapeless("blacksmith", "artisan/033", stack(TFItems.itemMaterial, 352), new Tool[]{new Tool("artisansHammer", 1)}, Extra.NONE,
            "ingotSteel");

        shapeless("blacksmith", "artisan/034", stack(TFItems.itemMaterial, 353), new Tool[]{new Tool("artisansHammer", 2)}, Extra.NONE,
            "ingotElectrum");

        shapeless("blacksmith", "artisan/035", stack(TFItems.itemMaterial, 354), new Tool[]{new Tool("artisansHammer", 2)}, Extra.NONE,
            "ingotInvar");

        shapeless("blacksmith", "artisan/036", stack(TFItems.itemMaterial, 355), new Tool[]{new Tool("artisansHammer", 2)}, Extra.NONE,
            "ingotBronze");

        shapeless("blacksmith", "artisan/037", stack(TFItems.itemMaterial, 356), new Tool[]{new Tool("artisansHammer", 2)}, Extra.NONE,
            "ingotConstantan");

        shapeless("blacksmith", "artisan/038", stack(TFItems.itemMaterial, 357), new Tool[]{new Tool("artisansHammer", 3)}, Extra.NONE,
            "ingotSignalum");

        shapeless("blacksmith", "artisan/039", stack(TFItems.itemMaterial, 358), new Tool[]{new Tool("artisansHammer", 3)}, Extra.NONE,
            "ingotLumium");

        shapeless("blacksmith", "artisan/040", stack(TFItems.itemMaterial, 359), new Tool[]{new Tool("artisansHammer", 4)}, Extra.NONE,
            "ingotEnderium");

        shaped("blacksmith", "artisan/041", stack(ItemName.plate.getInstance(), 9),
            null, null, new Tool[]{new Tool("artisansHammer", 15)}, Extra.NONE,
            "AAA",
            "AAA",
            "AAA",
            'A', "ingotBronze");

        shaped("blacksmith", "artisan/042", stack(ItemName.plate.getInstance(), 10),
            null, null, new Tool[]{new Tool("artisansHammer", 9)}, Extra.NONE,
            "AAA",
            "AAA",
            "AAA",
            'A', "ingotCopper");

        shaped("blacksmith", "artisan/043", stack(ItemName.plate.getInstance(), 11),
            null, null, new Tool[]{new Tool("artisansHammer", 9)}, Extra.NONE,
            "AAA",
            "AAA",
            "AAA",
            'A', stack(Items.GOLD_INGOT));

        shaped("blacksmith", "artisan/044", stack(ItemName.plate.getInstance(), 12),
            null, null, new Tool[]{new Tool("artisansHammer", 9)}, Extra.NONE,
            "AAA",
            "AAA",
            "AAA",
            'A', stack(Items.IRON_INGOT));

        shaped("blacksmith", "artisan/045", stack(ItemName.plate.getInstance(), 13),
            null, null, new Tool[]{new Tool("artisansHammer", 18)}, Extra.NONE,
            "AAA",
            "AAA",
            "AAA",
            'A', stack(Items.DYE, 4));

        shaped("blacksmith", "artisan/046", stack(ItemName.plate.getInstance(), 14),
            null, null, new Tool[]{new Tool("artisansHammer", 9)}, Extra.NONE,
            "AAA",
            "AAA",
            "AAA",
            'A', "ingotLead");

        shaped("blacksmith", "artisan/047", stack(ItemName.plate.getInstance(), 15),
            null, null, new Tool[]{new Tool("artisansHammer", 27)}, Extra.NONE,
            "AAA",
            "AAA",
            "AAA",
            'A', stack(Blocks.OBSIDIAN));

        shaped("blacksmith", "artisan/048", stack(ItemName.plate.getInstance(), 16),
            null, null, new Tool[]{new Tool("artisansHammer", 18)}, Extra.NONE,
            "AAA",
            "AAA",
            "AAA",
            'A', "ingotSteel");

        shaped("blacksmith", "artisan/049", stack(ItemName.plate.getInstance(), 17),
            null, null, new Tool[]{new Tool("artisansHammer", 9)}, Extra.NONE,
            "AAA",
            "AAA",
            "AAA",
            'A', "ingotTin");

        shaped("engineer", "artisan/056", stack(ItemName.upgrade.getInstance(), 0, 6),
            null, FluidRegistry.getFluidStack("ic2coolant", 6000), new Tool[]{new Tool("artisansSolderer", 6)}, Extra.NONE,
            "AAA",
            "BCB",
            "AAA",
            'A', stack(ItemName.fluid_cell.getInstance()),
            'B', "circuitBasic",
            'C', "plateSteel");

        shaped("engineer", "artisan/057", stack(ItemName.upgrade.getInstance(), 0, 16),
            null, FluidRegistry.getFluidStack("cryotheum", 8000), new Tool[]{new Tool("artisansSolderer", 16)}, Extra.NONE,
            "AABAA",
            "CDBDC",
            "AABAA",
            'A', stack(ItemName.fluid_cell.getInstance()),
            'B', "plateSteel",
            'C', "circuitBasic",
            'D', "circuitAdvanced");

        shaped("engineer", "artisan/065", stack(GeneratorsItems.SolarPanel, 0, 3),
            null, null, new Tool[]{new Tool("artisansSpanner", 3), new Tool("artisansSolderer", 9)}, Extra.NONE,
            "AAAAA",
            "BCDCB",
            "EDEDE",
            'A', "blockGlass",
            'B', stack(MekanismItems.EnrichedAlloy),
            'C', "circuitBasic",
            'D', stack(ModObject.itemMaterial.getItem(), 38),
            'E', stack(MekanismItems.Ingot, 1));

        shaped("engineer", "artisan/066", stack(GeneratorsBlocks.Generator, 1),
            null, null, new Tool[]{new Tool("artisansSpanner", 8)}, new Extra[]{new Extra(0, stack(GeneratorsBlocks.Generator, 1), 1.0F)},
            "ABABA",
            "CDEDC",
            "ECFCE",
            'A', stack(GeneratorsItems.SolarPanel),
            'B', stack(ModObject.itemMaterial.getItem(), 38),
            'C', stack(MekanismItems.Dust, 2),
            'D', stack(MekanismItems.EnrichedAlloy),
            'E', "circuitBasic",
            'F', stack(MekanismItems.EnergyTablet));

        shaped("engineer", "artisan/067", stack(MachineObject.block_solar_panel.getItem(), 4),
            null, null, new Tool[]{new Tool("artisansSpanner", 25)}, new Extra[]{new Extra(0, stack(MachineObject.block_solar_panel.getItem(), 4), 0.20F)},
            "AABAA",
            "CDDDC",
            "CECEC",
            "EFFFE",
            'A', stack(ModObject.itemMaterial.getItem(), 3),
            'B', stack(MachineObject.block_solar_panel.getItem(), 3),
            'C', stack(ModObject.itemAlloyEndergyIngot.getItem(), 1),
            'D', "enlightenedFusedQuartz",
            'E', stack(EndergyObject.itemCapacitorCrystalline.getItem()),
            'F', stack(Blocks.DAYLIGHT_DETECTOR));

        shaped("engineer", "artisan/068", stack(MachineObject.block_solar_panel.getItem(), 5),
            null, null, new Tool[]{new Tool("artisansSpanner", 50)}, new Extra[]{new Extra(0, stack(MachineObject.block_solar_panel.getItem(), 5), 0.15F)},
            "ABCBA",
            "DEEED",
            "FGDGF",
            'A', stack(ModObject.itemMaterial.getItem(), 3),
            'B', stack(MachineObject.block_solar_panel.getItem(), 3),
            'C', stack(MachineObject.block_solar_panel.getItem(), 4),
            'D', stack(ModObject.itemAlloyEndergyIngot.getItem(), 2),
            'E', "enlightenedFusedQuartz",
            'F', stack(EndergyObject.itemCapacitorMelodic.getItem()),
            'G', stack(Blocks.DAYLIGHT_DETECTOR));

        shaped("engineer", "artisan/069", stack(MachineObject.block_solar_panel.getItem(), 6),
            null, null, new Tool[]{new Tool("artisansSpanner", 75)}, new Extra[]{new Extra(0, stack(MachineObject.block_solar_panel.getItem(), 6), 0.10F)},
            "ABCBA",
            "DEFED",
            "FGHGF",
            'A', stack(MachineObject.block_solar_panel.getItem(), 3),
            'B', stack(MachineObject.block_solar_panel.getItem(), 4),
            'C', stack(MachineObject.block_solar_panel.getItem(), 5),
            'D', stack(EndergyObject.itemCapacitorStellar.getItem()),
            'E', "enlightenedFusedQuartz",
            'F', stack(ModObject.itemAlloyEndergyIngot.getItem(), 3),
            'G', stack(Blocks.DAYLIGHT_DETECTOR),
            'H', stack(ModObject.itemAlloyEndergyIngot.getItem(), 2));

        shaped("mason", "artisan/070", stack(BlockName.resource.getInstance(), 11, 4),
            null, FluidRegistry.getFluidStack("water", 1000), new Tool[]{new Tool("artisansTrowel", 4)}, Extra.NONE,
            "AAA",
            "ABC",
            "CCC",
            'A', stack(BlockName.scaffold.getInstance(), 2),
            'B', stack(ItemName.crafting.getInstance(), 25),
            'C', "sand");

        shaped("engineer", "artisan/071", stack(BlockName.te.getInstance(), 61, 4),
            null, null, new Tool[]{new Tool("artisansSpanner", 40), new Tool("artisansSolderer", 35)}, Extra.NONE,
            "ABCBA",
            "DEFEG",
            "CHIHC",
            "JEFEK",
            "ABCBA",
            'A', stack(ItemName.plate.getInstance(), 16),
            'B', stack(BlockName.resource.getInstance(), 13),
            'C', stack(Blocks.GLOWSTONE),
            'D', stack(TFItems.itemMaterial, 263),
            'E', "circuitUltimate",
            'F', stack(ItemName.thick_neutron_reflector.getInstance()),
            'G', stack(TFItems.itemMaterial, 326),
            'H', stack(MekanismItems.Ingot),
            'I', "ingotAlloyT1",
            'J', stack(TFItems.itemMaterial, 262),
            'K', stack(TFItems.itemMaterial, 327));

        shaped("basic", "artisan/072", stack(ItemName.crafting.getInstance(), 5),
            null, null, new Tool[]{new Tool("artisansCutters", 4), new Tool("artisansBurner", 4)}, Extra.NONE,
            "AAA",
            "ABA",
            "AAA",
            'A', stack(ItemName.casing.getInstance(), 1),
            'B', stack(Items.IRON_INGOT));

        shaped("engineer", "artisan/073", stack(BlockName.te.getInstance(), 77),
            null, null, new Tool[]{new Tool("artisansSpanner", 3)}, Extra.NONE,
            "ABA",
            "ACA",
            "ADA",
            'A', "plankWood",
            'B', stack(EndergyObject.itemEndergyConduit.getItem(), 3),
            'C', stack(ItemName.crafting.getInstance(), 5),
            'D', stack(ConduitObject.item_power_conduit.getItem()));

        shaped("engineer", "artisan/074", stack(BlockName.te.getInstance(), 78),
            null, null, new Tool[]{new Tool("artisansSpanner", 6)}, Extra.NONE,
            "A",
            "B",
            "C",
            'A', stack(ConduitObject.item_power_conduit.getItem()),
            'B', stack(BlockName.resource.getInstance(), 12),
            'C', stack(EndergyObject.itemEndergyConduit.getItem(), 6));

        shaped("engineer", "artisan/075", stack(BlockName.te.getInstance(), 79),
            null, null, new Tool[]{new Tool("artisansSpanner", 9)}, Extra.NONE,
            "ABA",
            "CDC",
            "EBE",
            'A', stack(EndergyObject.itemEndergyConduit.getItem(), 6),
            'B', "circuitBasic",
            'C', "battery",
            'D', stack(BlockName.resource.getInstance(), 12),
            'E', stack(EndergyObject.itemEndergyConduit.getItem(), 7));

        shaped("engineer", "artisan/076", stack(BlockName.te.getInstance(), 80),
            null, null, new Tool[]{new Tool("artisansSpanner", 12)}, Extra.NONE,
            "ABC",
            "DEF",
            "ABC",
            'A', stack(EndergyObject.itemEndergyConduit.getItem(), 7),
            'B', "circuitAdvanced",
            'C', stack(EndergyObject.itemEndergyConduit.getItem(), 8),
            'D', stack(ModObject.itemBasicCapacitor.getItem(), 2),
            'E', stack(BlockName.resource.getInstance(), 13),
            'F', stack(EndergyObject.itemCapacitorCrystalline.getItem()));

        shaped("engineer", "artisan/077", stack(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 33),
            null, null, new Tool[]{new Tool("artisansSpanner", 15)}, Extra.NONE,
            "ABC",
            "ADE",
            "CBE",
            'A', stack(EndergyObject.itemEndergyConduit.getItem(), 8),
            'B', "circuitElite",
            'C', stack(BlockName.resource.getInstance(), 13),
            'D', stack(EndergyObject.itemCapacitorMelodic.getItem()),
            'E', stack(EndergyObject.itemEndergyConduit.getItem(), 10));

        shaped("engineer", "artisan/078", stack(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 34),
            null, null, new Tool[]{new Tool("artisansSpanner", 18)}, Extra.NONE,
            "ABCA",
            "DBED",
            "DFGD",
            "ACGA",
            'A', stack(BlockName.resource.getInstance(), 13),
            'B', stack(EndergyObject.itemEndergyConduit.getItem(), 10),
            'C', "circuitUltimate",
            'D', stack(ItemCraftingManager.nano_living_metal),
            'E', stack(EndergyObject.itemCapacitorStellar.getItem()),
            'F', stack(EndergyObject.itemCapacitorMelodic.getItem()),
            'G', stack(EndergyObject.itemEndergyConduit.getItem(), 11));

        shaped("engineer", "artisan/079", tagged(stack(ItemManager.electricSubmachineGun), "charge", 0.0),
            null, null, new Tool[]{new Tool("artisansSpanner", 12), new Tool("artisansSolderer", 8)}, Extra.NONE,
            "AB   ",
            "CDB  ",
            " CEB ",
            "  CFB",
            "   CG",
            'A', stack(ItemCraftingManager.lens),
            'B', "plateIron",
            'C', "plateSteel",
            'D', stack(ItemName.neutron_reflector.getInstance()),
            'E', stack(MekanismItems.ControlCircuit),
            'F', stack(RegistryPackItems.ENGINEERING_BATTERY_V1),
            'G', stack(ItemName.crafting.getInstance(), 12));

        shaped("engineer", "artisan/080", tagged(stack(ItemManager.advancedElectricSubmachineGun), "charge", 5000000.0),
            null, null, new Tool[]{new Tool("artisansSpanner", 24), new Tool("artisansSolderer", 16)}, Extra.NONE,
            "AB   ",
            "CDB  ",
            " CEB ",
            "  CFB",
            "   CG",
            'A', stack(ItemCraftingManager.diamond_lens),
            'B', "plateSteel",
            'C', stack(ItemCraftingManager.niobium_titanium_plate),
            'D', stack(ItemName.thick_neutron_reflector.getInstance()),
            'E', stack(ItemManager.electricSubmachineGun),
            'F', stack(RegistryPackItems.ENGINEERING_BATTERY_V2),
            'G', "circuitElite");

        shaped("engineer", "artisan/081", tagged(stack(ItemManager.electricPlasmaGun), "charge", 1000000.0),
            null, null, new Tool[]{new Tool("artisansSpanner", 48), new Tool("artisansSolderer", 32)}, Extra.NONE,
            " AB  ",
            "AAAB ",
            "CADEB",
            " CEFG",
            "  CGH",
            'A', stack(ItemName.crafting.getInstance(), 5),
            'B', "plateSteel",
            'C', stack(ItemCraftingManager.niobium_titanium_plate),
            'D', ingredient(tagged(stack(ItemManager.electricSubmachineGun), "charge", 50000.0)),
            'E', "dustSulfur",
            'F', "circuitElite",
            'G', "circuitAdvanced",
            'H', stack(RegistryPackItems.ENGINEERING_BATTERY_V2));

        shaped("engineer", "artisan/082", tagged(stack(ItemManager.tacticalLaserSubmachineGun), "charge", 1.0E8),
            new Object[]{tagged(stack(ModItems.manaRingGreater), "mana", 2000000)}, null, new Tool[]{new Tool("artisansSpanner", 96), new Tool("artisansSolderer", 64)}, new Extra[]{new Extra(0, tagged(stack(ModItems.manaRingGreater), "mana", 0), 1.0F)},
            "AB   ",
            "CDB  ",
            " CEB ",
            "  CFB",
            "   CG",
            'A', stack(ItemManager.advancedIridiumSword),
            'B', stack(ItemName.crafting.getInstance(), 3),
            'C', stack(ItemCraftingManager.super_iridium_compress_plate),
            'D', stack(com.meteor.extrabotany.common.item.ModItems.lens, 6),
            'E', stack(ItemManager.advancedElectricSubmachineGun),
            'F', stack(RegistryPackItems.ENGINEERING_BATTERY_V3),
            'G', "circuitUltimate");

        shaped("engineer", "artisan/083", tagged(stack(ItemManager.advancedIridiumSword), "charge", 1.0E7),
            new Object[]{stack(Blocks.ANVIL)}, null, new Tool[]{new Tool("artisansSpanner", 30), new Tool("artisansHammer", 150), new Tool("artisansSolderer", 50)}, new Extra[]{new Extra(0, stack(Blocks.ANVIL), 1.0F)},
            "   AB",
            "  ABA",
            "CABA ",
            " DA  ",
            "E C  ",
            'A', stack(ItemName.casing.getInstance(), 5),
            'B', stack(ItemName.crafting.getInstance(), 4),
            'C', stack(ItemCraftingManager.niobium_titanium_plate),
            'D', stack(RegistryPackItems.ENGINEERING_BATTERY_V2),
            'E', stack(ItemName.crafting.getInstance(), 29));

        shaped("engineer", "artisan/084", tagged(stack(ItemManager.advancedIridiumSword), "charge", 1.0E7),
            new Object[]{stack(Blocks.ANVIL)}, null, new Tool[]{new Tool("artisansSpanner", 30), new Tool("artisansHammer", 125), new Tool("artisansSolderer", 40)}, new Extra[]{new Extra(0, stack(Blocks.ANVIL), 1.0F)},
            "   AB",
            "  ABA",
            "CADA ",
            " EA  ",
            "F C  ",
            'A', stack(ItemName.casing.getInstance(), 5),
            'B', stack(ItemName.crafting.getInstance(), 4),
            'C', stack(ItemCraftingManager.niobium_titanium_plate),
            'D', stack(ItemName.nano_saber.getInstance(), 26),
            'E', stack(RegistryPackItems.ENGINEERING_BATTERY_V2),
            'F', stack(ItemName.crafting.getInstance(), 29));

        shaped("engineer", "artisan/086", stack(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 21, 2),
            null, null, new Tool[]{new Tool("artisansSpanner", 40), new Tool("artisansSolderer", 20)}, Extra.NONE,
            "ABBBA",
            "CDEDC",
            "CFGFC",
            "CDHDC",
            "ABBBA",
            'A', stack(ItemCraftingManager.nano_living_metal),
            'B', stack(ItemCraftingManager.titanium_plate),
            'C', "circuitElite",
            'D', stack(BlockName.te.getInstance(), 5),
            'E', stack(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 2),
            'F', stack(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 3),
            'G', stack(morph.avaritia.init.ModItems.resource),
            'H', stack(BlockManager.geomagneticAntenna));

        shaped("engineer", "artisan/087", stack(BlockManager.geomagneticPedestal, 0, 5),
            null, null, new Tool[]{new Tool("artisansSpanner", 50), new Tool("artisansSolderer", 25)}, Extra.NONE,
            " ABA ",
            " ACA ",
            " ACA ",
            " ADA ",
            "EEEEE",
            'A', stack(BlockName.te.getInstance(), 4),
            'B', "circuitElite",
            'C', stack(ItemCraftingManager.nano_living_metal),
            'D', "circuitUltimate",
            'E', stack(BlockManager.titaniumBlock));

        shaped("engineer", "artisan/088", stack(BlockManager.geomagneticAntenna, 0, 3),
            null, null, new Tool[]{new Tool("artisansSpanner", 30), new Tool("artisansSolderer", 15)}, Extra.NONE,
            " ABA ",
            " ABA ",
            " ABA ",
            " ABA ",
            "CCCCC",
            'A', stack(ItemCraftingManager.superconducting_cable),
            'B', stack(BlockName.te.getInstance(), 41),
            'C', stack(ItemCraftingManager.nano_living_metal));

        shaped("engineer", "artisan/089", stack(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 7),
            null, null, new Tool[]{new Tool("artisansSpanner", 10), new Tool("artisansSolderer", 5)}, Extra.NONE,
            "ABCBA",
            "ADEDA",
            "ABCBA",
            'A', stack(ItemCraftingManager.titanium_plate),
            'B', "plateSteel",
            'C', stack(Blocks.PISTON),
            'D', "circuitElite",
            'E', stack(BlockName.te.getInstance(), 43));

        shaped("engineer", "artisan/090", stack(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 6),
            null, null, new Tool[]{new Tool("artisansSpanner", 10), new Tool("artisansSolderer", 5)}, Extra.NONE,
            "ABCBA",
            "ADEDA",
            "ABCBA",
            'A', stack(ItemCraftingManager.titanium_plate),
            'B', stack(Items.DIAMOND),
            'C', stack(Items.FLINT),
            'D', "circuitElite",
            'E', stack(BlockName.te.getInstance(), 47));

        shaped("engineer", "artisan/091", stack(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 23),
            null, null, new Tool[]{new Tool("artisansSpanner", 30), new Tool("artisansSolderer", 15)}, Extra.NONE,
            "ABCBA",
            "ADEDA",
            "FGHGF",
            "ADEDA",
            "ABCBA",
            'A', stack(ItemCraftingManager.neutron_plate),
            'B', stack(ItemName.crafting.getInstance(), 4),
            'C', stack(ItemName.advanced_heat_exchanger.getInstance()),
            'D', stack(ItemName.plate.getInstance(), 16),
            'E', "circuitUltimate",
            'F', stack(RegistryPackItems.FIELD_GENERATOR_V1),
            'G', stack(BlockName.te.getInstance(), 12),
            'H', stack(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 5));

        shaped("engineer", "artisan/092", stack(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 17),
            null, null, new Tool[]{new Tool("artisansSpanner", 8), new Tool("artisansSolderer", 4)}, Extra.NONE,
            "ABA",
            "CDC",
            "EFE",
            'A', "plateCarbon",
            'B', stack(ModObject.itemMaterial.getItem(), 3),
            'C', stack(BlockName.te.getInstance(), 8),
            'D', stack(Blocks.DAYLIGHT_DETECTOR),
            'E', "circuitElite",
            'F', stack(ItemManager.advancedLithiumBattery));

        shaped("engineer", "artisan/093", stack(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 18),
            null, null, new Tool[]{new Tool("artisansSpanner", 20), new Tool("artisansSolderer", 10)}, Extra.NONE,
            "ABABA",
            "CDDDC",
            "EFGFE",
            "CEHEC",
            "IJIJI",
            'A', stack(ModObject.itemMaterial.getItem(), 3),
            'B', stack(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 17),
            'C', stack(ItemName.crafting.getInstance(), 4),
            'D', "enlightenedFusedQuartz",
            'E', "circuitElite",
            'F', stack(Blocks.DAYLIGHT_DETECTOR),
            'G', stack(ItemCraftingManager.super_iridium_compress_plate),
            'H', stack(RegistryPackItems.ENGINEERING_BATTERY_V2),
            'I', "circuitUltimate",
            'J', stack(ItemName.neutron_reflector.getInstance()));

        shaped("engineer", "artisan/094", stack(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 20),
            null, null, new Tool[]{new Tool("artisansSpanner", 60), new Tool("artisansSolderer", 30)}, Extra.NONE,
            "ABABA",
            "CDDDC",
            "EFCFE",
            "GHEHG",
            "IJIJI",
            'A', stack(MachineObject.block_solar_panel.getItem(), 3),
            'B', stack(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 18),
            'C', stack(ItemName.crafting.getInstance(), 4),
            'D', "enlightenedFusedQuartz",
            'E', "circuitUltimate",
            'F', stack(Blocks.DAYLIGHT_DETECTOR),
            'G', stack(ItemCraftingManager.super_iridium_compress_plate),
            'H', stack(RegistryPackItems.ENGINEERING_BATTERY_V2),
            'I', stack(ItemCraftingManager.living_circuit),
            'J', stack(ItemName.thick_neutron_reflector.getInstance()));

        if (Loader.isModLoaded("tinymobfarm")) TinyMobFarmRecipes.register0();

        shaped("engineer", "artisan/157", stack(DEFeatures.craftingInjector),
            null, null, new Tool[]{new Tool("artisansSpanner", 30), new Tool("artisansDriver", 60)}, Extra.NONE,
            "A B A",
            "CDEDC",
            "CFGFC",
            "CHIHC",
            'A', stack(DEFeatures.draconiumIngot),
            'B', stack(DEFeatures.draconicCore),
            'C', stack(AEBlocks.SMOOTH_SKY_STONE_BLOCK.asItem()),
            'D', "gearWillowalloy",
            'E', stack(ModItems.manaResource, 7),
            'F', stack(ModObject.itemAlloyIngot.getItem(), 2),
            'G', "ingotPsiAlloy",
            'H', stack(RedstoneRepositoryItems.itemMaterial, 1),
            'I', "blockDiamond");

        if (Loader.isModLoaded("super_solar_panels")) {
            shaped("engineer", "artisan/160", stack("super_solar_panels:machines", 25),
                null, null, new Tool[]{new Tool("artisansSpanner", 45), new Tool("artisansDriver", 25)}, Extra.NONE,
                "ABCBA",
                " DED ",
                " FGF ",
                " DED ",
                "ABHBA",
                'A', stack(BlockName.resource.getInstance(), 11),
                'B', stack(BlockName.resource.getInstance(), 13),
                'C', stack(EndergyObject.itemCapacitorMelodic.getItem()),
                'D', stack("super_solar_panels:crafting", 9),
                'E', stack(ItemName.nuclear.getInstance(), 3),
                'F', "platePlatinum",
                'G', "circuitElite",
                'H', stack(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 33));

            shaped("engineer", "artisan/161", stack(DMLRegistry.BLOCK_TRIAL_KEYSTONE),
                null, null, new Tool[]{new Tool("artisansSpanner", 120)}, Extra.NONE,
                "  A  ",
                "  B  ",
                "C D C",
                "EFGFE",
                "HIJIH",
                'A', stack(DMLRegistry.ITEM_TRIAL_KEY),
                'B', stack(RegistryPackItems.FIELD_GENERATOR_V1),
                'C', stack("super_solar_panels:crafting", 44),
                'D', stack(DMLRegistry.BLOCK_MACHINE_CASING),
                'E', "circuitUltimate",
                'F', stack(ItemCraftingManager.nano_living_metal),
                'G', stack(ItemCraftingManager.living_circuit),
                'H', stack(ItemName.crafting.getInstance(), 4),
                'I', "gearDimensionalShard",
                'J', stack(BlockName.resource.getInstance(), 13));
        }

        shaped("engineer", "artisan/162", stack(DMLRegistry.BLOCK_LOOT_FABRICATOR),
            null, null, new Tool[]{new Tool("artisansSpanner", 100)}, Extra.NONE,
            "ABCBD",
            "E F E",
            "GHIHG",
            "E F E",
            "DBCBA",
            'A', DMLRegistry.getLivingMatter("overworldian"),
            'B', "plateSignalum",
            'C', DMLRegistry.getLivingMatter("hellish"),
            'D', DMLRegistry.getLivingMatter("extraterrestrial"),
            'E', stack(ItemName.crafting.getInstance(), 4),
            'F', "ingotFallenStarAlloy",
            'G', stack(BlockName.resource.getInstance(), 13),
            'H', "circuitUltimate",
            'I', stack(DMLRegistry.BLOCK_MACHINE_CASING));

        if (Loader.isModLoaded("tinymobfarm")) TinyMobFarmRecipes.register1();

        shaped("engineer", "artisan/164", stack(ItemManager.nanoBow),
            null, null, new Tool[]{new Tool("artisansSpanner", 48), new Tool("artisansSolderer", 22)}, Extra.NONE,
            "  AAB",
            " C  D",
            "A  D ",
            "A D  ",
            "BD   ",
            'A', stack(ItemCraftingManager.nano_living_metal),
            'B', stack(ItemName.crafting.getInstance(), 6),
            'C', stack(RegistryPackItems.ENGINEERING_BATTERY_V2),
            'D', stack(ModItems.manaResource, 16));
    }

    private static final class TinyMobFarmRecipes {
        private static void register0() {
            shaped("engineer", "artisan/123", stack(TinyMobFarm.blockMobFarms.get(EnumMobFarm.GOLD.ordinal())),
                null, null, new Tool[]{new Tool("artisansSpanner", 50), new Tool("artisansDriver", 50)}, Extra.NONE,
                "AAAAA",
                "A B A",
                "A C A",
                "A B A",
                "DDDDD",
                'A', "holyFusedQuartz",
                'B', "circuitElite",
                'C', stack(TinyMobFarm.blockMobFarms.get(EnumMobFarm.IRON.ordinal())),
                'D', "blockGold");

            shaped("engineer", "artisan/124", stack(TinyMobFarm.blockMobFarms.get(EnumMobFarm.DIAMOND.ordinal())),
                null, null, new Tool[]{new Tool("artisansSpanner", 100), new Tool("artisansDriver", 100)}, Extra.NONE,
                "AAAAA",
                "A B A",
                "A C A",
                "A B A",
                "DDEDD",
                'A', "holyFusedQuartz",
                'B', stack(MekanismItems.ControlCircuit, 3),
                'C', stack(TinyMobFarm.blockMobFarms.get(EnumMobFarm.GOLD.ordinal())),
                'D', "blockDiamond",
                'E', "blockWillowalloy");
        }

        private static void register1() {
            shaped("engineer", "artisan/163", stack(DMLRegistry.BLOCK_SIMULATION_CHAMBER),
                null, null, new Tool[]{new Tool("artisansSpanner", 100)}, Extra.NONE,
                "AAAAB",
                "ACDCB",
                "AEFEB",
                "ACDCB",
                "ABBBB",
                'A', "plateEmerald",
                'B', "plateDimensionalShard",
                'C', "circuitElite",
                'D', stack(DMLRegistry.BLOCK_MACHINE_CASING),
                'E', stack(ItemCraftingManager.living_circuit),
                'F', stack(TinyMobFarm.blockMobFarms.get(EnumMobFarm.DIAMOND.ordinal())));
        }
    }
}
