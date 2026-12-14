package github.kasuminova.novaeng.common.integration.recipes;

import ae2.core.definitions.AEBlocks;
import ae2.core.definitions.AEItems;
import cn.davidma.tinymobfarm.common.TinyMobFarm;
import cn.davidma.tinymobfarm.core.EnumMobFarm;
import cofh.thermalexpansion.init.TEItems;
import cofh.thermalfoundation.init.TFItems;
import com.brandon3055.draconicevolution.DEFeatures;
import com.chocohead.gravisuite.GS_Items;
import com.pam.harvestcraft.blocks.FruitRegistry;
import com.pam.harvestcraft.item.ItemRegistry;
import com.xinyihl.functionalstoragelegacy.misc.RegistrationHandler;
import crazypants.enderio.base.init.ModObject;
import crazypants.enderio.endergy.init.EndergyObject;
import fi.dy.masa.enderutilities.registry.EnderUtilitiesItems;
import github.kasuminova.novaeng.common.item.estorage.ItemBlockEStorageEnergyCell;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryPackBlocks;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import ic2.core.block.TeBlockRegistry;
import ic2.core.ref.BlockName;
import ic2.core.ref.ItemName;
import jackyy.avaritiatweaks.compat.botania.BotaniaCompat;
import jackyy.avaritiatweaks.tweaks.ModTweaks;
import mekanism.common.MekanismBlocks;
import mekanism.common.MekanismItems;
import morph.avaritia.compat.bloodmagic.BloodMagic;
import morph.avaritia.init.ModBlocks;
import morph.avaritia.init.ModItems;
import morph.avaritia.recipe.AvaritiaRecipeManager;
import morph.avaritia.recipe.extreme.ExtremeRecipeManager;
import morph.avaritia.recipe.extreme.ExtremeShapedRecipe;
import morph.avaritia.recipe.extreme.ExtremeShapelessRecipe;
import mustapelto.deepmoblearning.common.DMLRegistry;
import nc.init.NCItems;
import net.foxmcloud.draconicadditions.DAFeatures;
import net.lrsoft.mets.block.MetsBlockWithTileEntity;
import net.lrsoft.mets.item.crafting.ItemCraftingManager;
import net.lrsoft.mets.item.reactor.ReactorItemManager;
import net.lrsoft.mets.manager.ItemManager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.fml.common.Loader;
import singulariteam.eternalsingularity.item.EternalSingularityItem;
import slimeknights.tconstruct.shared.TinkerCommons;
import thundr.redstonerepository.init.RedstoneRepositoryBlocks;
import thundr.redstonerepository.init.RedstoneRepositoryItems;
import xyz.phanta.tconevo.init.TconEvoItems;

import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.filledBucket;
import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.ingredient;
import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.stack;
import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.tagged;

public final class AdditionalAvaritiaRecipes {
    private AdditionalAvaritiaRecipes() {
    }

    public static void register() {
        ExtremeRecipeManager.removeExtremeRecipe(stack(ModBlocks.neutron_collector));
        ExtremeRecipeManager.removeExtremeRecipe(stack(EternalSingularityItem.instance));
        ExtremeRecipeManager.removeExtremeRecipe(stack(ModItems.resource, 5));
        ExtremeRecipeManager.removeExtremeRecipe(stack(ModItems.ultimate_stew));
        ExtremeRecipeManager.removeExtremeRecipe(stack(ModItems.cosmic_meatballs));
        ExtremeRecipeManager.removeExtremeRecipe(stack(ModItems.infinity_sword));
        ExtremeRecipeManager.removeExtremeRecipe(stack(BloodMagic.armok_orb));
        ExtremeRecipeManager.removeExtremeRecipe(stack("avaritiaio:infinitecapacitor"));

        shaped("avaultimate_stew", stack(ModItems.ultimate_stew, 0, 64),
            "         ",
            " ABBBBBA ",
            "ABCBDBEBA",
            "AFBGHIJBA",
            "AKBLMNOBA",
            "APBQRSBPA",
            "ATUVWXYZA",
            " AabcdeA ",
            "f AAAAA f",
            'A', stack(ModItems.resource, 4),
            'B', stack(ItemRegistry.epicbaconItem),
            'C', stack(Blocks.MELON_BLOCK),
            'D', stack(Items.CHORUS_FRUIT),
            'E', stack(Blocks.PUMPKIN),
            'F', stack(Items.CARROT),
            'G', stack(Items.SPIDER_EYE),
            'H', stack(Items.POTATO),
            'I', stack(Items.BEETROOT),
            'J', stack(ItemRegistry.fishdinnerItem),
            'K', stack(ItemRegistry.applejuiceItem),
            'L', stack(ItemRegistry.friedeggItem),
            'M', stack(ItemRegistry.carrotjuiceItem),
            'N', stack(ItemRegistry.boiledeggItem),
            'O', stack(ItemRegistry.melonjuiceItem),
            'P', stack(FruitRegistry.getFood(FruitRegistry.MAPLE)),
            'Q', stack(ItemRegistry.pumpkincheesecakeItem),
            'R', stack(ItemRegistry.redvelvetcakeItem),
            'S', stack(ItemRegistry.pineappleupsidedowncakeItem),
            'T', stack(ItemRegistry.carrotcakeItem),
            'U', stack(ItemRegistry.cheesecakeItem),
            'V', stack(ItemRegistry.cherrycheesecakeItem),
            'W', stack(ItemRegistry.chocolatesprinklecakeItem),
            'X', stack(ItemRegistry.holidaycakeItem),
            'Y', stack(ItemRegistry.lamingtonItem),
            'Z', stack(ItemRegistry.pavlovaItem),
            'a', stack(ItemRegistry.glisteningsaladItem),
            'b', stack(ItemRegistry.netherstartoastItem),
            'c', stack(ItemRegistry.friedfeastItem),
            'd', stack(ItemRegistry.epicbltItem),
            'e', stack(ItemRegistry.minerstewItem),
            'f', stack(ModItems.resource, 3));

        shapeless("eseternal_singularity", stack(EternalSingularityItem.instance, 0, 1),
            stack(ModItems.singularity, 0), stack(ModItems.singularity, 1),
            stack(ModItems.singularity, 2), stack(ModItems.singularity, 3),
            stack(ModItems.singularity, 4), stack(ModItems.singularity, 5),
            stack(ModItems.singularity, 6), stack(ModItems.singularity, 7),
            stack(ModItems.singularity, 8), stack(ModItems.singularity, 9),
            stack(ModItems.singularity, 10), stack(ModItems.singularity, 11),
            stack(ModItems.singularity, 12), stack(ModItems.singularity, 13),
            stack(ModItems.singularity, 14), stack(RegistryPackItems.YUNSHI));

        shaped("metstachyon_disruptor", stack(ItemManager.tachyonDisruptor, 0, 1),
            "AA       ",
            "BCA      ",
            "ABDA     ",
            " ABEF    ",
            "  AGHF   ",
            "   AIJF  ",
            "    FKLA ",
            "     FMNA",
            "      AAD",
            'A', stack(ItemCraftingManager.nano_living_metal),
            'B', stack(ItemCraftingManager.neutron_plate),
            'C', stack(RegistryPackItems.FIELD_GENERATOR_V4),
            'D', stack(ModItems.resource, 5),
            'E', stack(ReactorItemManager.advHeatVent),
            'F', stack(ItemCraftingManager.super_iridium_compress_plate),
            'G', stack(ItemCraftingManager.living_circuit),
            'H', stack(ModBlocks.resource, 1),
            'I', stack(TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 34),
            'J', stack(RegistryPackItems.ENGINEERING_BATTERY_V4),
            'K', stack(ItemManager.tacticalLaserSubmachineGun),
            'L', stack(ReactorItemManager.advOCHeatVent),
            'M', stack(MekanismBlocks.BasicBlock, 2),
            'N', stack(com.meteor.extrabotany.common.block.ModBlocks.orichalcosblock));

        shaped("avaneutron_collector", stack(ModBlocks.neutron_collector, 0, 4),
            "ABAB BABA",
            "CDEDFDEDC",
            "C  GHG  C",
            "C  GFG  C",
            " I BJB I ",
            "C  KLK  C",
            "C KLMLK C",
            "CKLMBMLKC",
            "ANNN NNNA",
            'A', stack(BlockName.resource.getInstance(), 13),
            'B', stack(Blocks.REDSTONE_BLOCK),
            'C', stack(Blocks.QUARTZ_BLOCK, 0),
            'D', stack(TFItems.itemMaterial, 359),
            'E', stack(MekanismItems.ControlCircuit, 3),
            'F', stack(Blocks.HOPPER),
            'G', stack(ItemCraftingManager.nano_living_metal),
            'H', stack(TFItems.itemMaterial, 295),
            'I', stack(ModBlocks.resource, 2),
            'J', stack(BlockName.te.getInstance(), 115),
            'K', stack(ItemCraftingManager.niobium_titanium_plate),
            'L', stack(ItemName.plate.getInstance(), 16),
            'M', stack(TEItems.itemFrame, 0),
            'N', stack(Blocks.IRON_BLOCK));

        shaped("avaresource5_2", stack(ModItems.resource, 5, 9),
            "         ",
            " A  B  C ",
            "  D E F  ",
            "   GHG   ",
            " IEJKJEI ",
            "   GHG   ",
            "  L E D  ",
            " C  B  A ",
            "         ",
            'A', stack(ModItems.endest_pearl),
            'B', stack(TconEvoItems.METAL, 5),
            'C', stack(RegistryPackItems.FIELD_GENERATOR_V1),
            'D', stack(ModBlocks.resource, 2),
            'E', stack(EternalSingularityItem.instance),
            'F', "blockGelidCrystal",
            'G', stack(RegistryPackItems.CHARGING_CRYSTAL_BLOCK),
            'H', stack(RegistryPackItems.UNIVERSALALLOYT2),
            'I', "ingotCosmicNeutronium",
            'J', stack(RegistryPackItems.CRYSTALPURPLE),
            'K', stack(ModItems.resource, 5),
            'L', "blockGelidEnderium");

        shaped("avaresource5", stack(ModItems.resource, 5, 2),
            "         ",
            " A  B  C ",
            "  D E F  ",
            "   GHI   ",
            " JKLMNOP ",
            "   QRS   ",
            "  T U V  ",
            " W  X  Y ",
            "         ",
            'A', stack(ModItems.resource, 2),
            'B', "blockElectrumFlux",
            'C', stack(TconEvoItems.METAL, 30),
            'D', stack(ModItems.resource, 3),
            'E', stack(TinkerCommons.blockMetal, 2),
            'F', stack(ModItems.resource, 1),
            'G', stack(ModItems.resource, 4),
            'H', stack(RegistryPackItems.FIELD_GENERATOR_V1),
            'I', stack(RegistryExtended.INGOT_FALLEN_STAR_ALLOY),
            'J', stack(RedstoneRepositoryBlocks.blockStorage, 0),
            'K', stack(RedstoneRepositoryBlocks.blockStorage, 1),
            'L', stack(ModItems.endest_pearl),
            'M', stack(EternalSingularityItem.instance),
            'N', stack(RegistryPackItems.CHARGING_CRYSTAL_BLOCK),
            'O', stack(DEFeatures.draconicBlock),
            'P', stack("jaopca:block_blockwillowalloy"),
            'Q', stack(ModItems.ultimate_stew),
            'R', stack(AEItems.SINGULARITY.asItem()),
            'S', stack(RegistryExtended.INGOT_PSI_ALLOY),
            'T', stack(ModItems.cosmic_meatballs),
            'U', stack("jaopca:block_blockdimensionalshard"),
            'V', stack(TconEvoItems.METAL, 5),
            'W', stack(ModItems.resource, 7),
            'X', stack(ModObject.blockAlloyEndergy.getItem(), 3),
            'Y', stack(TconEvoItems.METAL, 25));

        shaped("avainf_sword", stack(ModItems.infinity_sword, 0, 1),
            "       AA",
            "      ABA",
            "     ABA ",
            "    ABA  ",
            " C ABA   ",
            "  CDA    ",
            "  EC     ",
            " E  C    ",
            "F        ",
            'A', stack(ModItems.resource, 6),
            'B', stack(RegistryExtended.INGOT_ARK),
            'C', stack(RegistryExtended.INGOT_FALLEN_STAR_ALLOY),
            'D', stack(RegistryPackItems.UNIVERSALALLOYT3),
            'E', stack(ModItems.resource, 4),
            'F', stack(ModItems.resource, 5));

        shaped("avacosmicmeatballs", stack(ModItems.cosmic_meatballs, 0, 4),
            "AAAABBCCD",
            "DEEFFGGHH",
            "II       ",
            "         ",
            "         ",
            "         ",
            "         ",
            "         ",
            "         ",
            'A', stack(ModItems.resource, 3),
            'B', stack(Items.RABBIT),
            'C', stack(Items.MUTTON),
            'D', stack(TinkerCommons.edibles, 10),
            'E', stack(ItemRegistry.venisonrawItem),
            'F', stack(ItemRegistry.turkeyrawItem),
            'G', stack(Items.FISH, 0),
            'H', stack(ItemRegistry.duckrawItem),
            'I', stack(Items.CHICKEN));

        shaped("ae2creative_energy_cell", stack(AEBlocks.CREATIVE_ENERGY_CELL.asItem(), 0, 1),
            "ABBBCBBBA",
            "A  DED  A",
            "ADE F EDA",
            "AEF   FEA",
            "GH  I  HG",
            "AEF   FEA",
            "ADE F EDA",
            "A  DED  A",
            "ABBBCBBBA",
            'A', stack(ModItems.resource, 4),
            'B', stack(ModItems.resource, 1),
            'C', "ingotInfinity",
            'D', stack(ItemBlockEStorageEnergyCell.L9),
            'E', stack(AEItems.SINGULARITY.asItem()),
            'F', "ingotUltimate",
            'G', stack(ModBlocks.resource, 0),
            'H', stack(RegistryPackItems.CHARGING_CRYSTAL_BLOCK),
            'I', stack(RegistryPackBlocks.UNIVERSALFORCEFIELDCONTROLBLOCK));

        if (Loader.isModLoaded("tinymobfarm")) TinyMobFarmRecipes.register0();

        if (Loader.isModLoaded("super_solar_panels")) {
            shaped("sspmachines9", stack("super_solar_panels:machines", 9, 2),
                "ABABABABA",
                "CDEFGFEDC",
                "HIJKLKJIH",
                "MNOPQPONM",
                "IRRSTSRRI",
                "MNOPQPONM",
                "HIUDLDUIH",
                "CVEVFVEVC",
                "CCHWWWHCC",
                'A', stack(RedstoneRepositoryItems.itemMaterial, 4),
                'B', stack("super_solar_panels:crafting", 33),
                'C', stack(RegistryPackBlocks.EXTREMEMACHINEBLOCK, 0),
                'D', stack(ModBlocks.resource, 2),
                'E', stack(RegistryExtended.INGOT_ARK),
                'F', stack(GS_Items.CRAFTING.getInstance(), 2),
                'G', stack(com.meteor.extrabotany.common.block.ModBlocks.orichalcosblock),
                'H', stack(ModObject.blockAlloyEndergy.getItem(), 3),
                'I', stack(RegistryExtended.CIRCUIT_EXTREME),
                'J', stack(DEFeatures.chaoticCore),
                'K', stack(ModBlocks.resource, 0),
                'L', stack(ModTweaks.enhancementCrystal),
                'M', ingredient(tagged(stack(MekanismBlocks.Transmitter, 0), "tier", 3)),
                'N', stack("super_solar_panels:crafting", 44),
                'O', stack(RegistryPackItems.FIELD_GENERATOR_V3),
                'P', stack(RegistryPackItems.INDUSTRIAL_CIRCUIT_V3),
                'Q', stack("super_solar_panels:crafting", 30),
                'R', stack(GS_Items.CRAFTING.getInstance(), 1),
                'S', stack("super_solar_panels:machines", 8),
                'T', stack("avaritiaio:infinitecapacitor"),
                'U', stack(DAFeatures.chaoticEnergyCore),
                'V', stack(ItemCraftingManager.neutron_plate),
                'W', stack(ItemCraftingManager.super_iridium_compress_plate));

            shaped("sspmachines11", stack("super_solar_panels:machines", 11, 2),
                "ABABABABA",
                "CDEFGFEDC",
                "HIJKLKJIH",
                "MNEFOFENM",
                "IPPQRQPPI",
                "MNEFOFENM",
                "HIJKLKJIH",
                "CDEFGFEDC",
                "CCSSSSSCC",
                'A', stack("super_solar_panels:crafting", 33),
                'B', filledBucket("crystalloid"),
                'C', stack(RegistryPackBlocks.ARKMACHINEBLOCK, 0),
                'D', stack(RegistryPackItems.FIELD_GENERATOR_V1),
                'E', stack("super_solar_panels:crafting", 43),
                'F', stack(ItemCraftingManager.neutron_plate),
                'G', stack(RegistryExtended.PHOTON_CORE_VARIANT),
                'H', stack(ModObject.blockAlloyEndergy.getItem(), 3),
                'I', stack(RegistryExtended.CIRCUIT_ARK),
                'J', stack(RegistryExtended.INGOT_ARK),
                'K', stack(DEFeatures.chaoticCore),
                'L', stack(RegistryPackItems.UNIVERSALALLOYT3),
                'M', stack(EndergyObject.itemEndergyConduit.getItem(), 11),
                'N', stack(RegistryExtended.CIRCUIT_EXTREME),
                'O', stack("super_solar_panels:crafting", 25),
                'P', stack(GS_Items.CRAFTING.getInstance(), 1),
                'Q', stack("super_solar_panels:machines", 9),
                'R', stack("super_solar_panels:crafting", 29),
                'S', stack(NCItems.part, 3));
        }

        shaped("exccompressor", stack(com.blakebr0.extendedcrafting.block.ModBlocks.blockCompressor, 0, 2),
            "AABCDCBAA",
            "AE  F  EA",
            "GH  F  HG",
            "IJ  F  JI",
            "KL  F  LK",
            "IJ MNM JI",
            "GH     HG",
            "AEOOOOOEA",
            "AAEPDPEAA",
            'A', stack(BlockName.resource.getInstance(), 11),
            'B', stack(MekanismItems.EnergyTablet),
            'C', stack(TFItems.itemMaterial, 513),
            'D', stack(ModBlocks.resource, 2),
            'E', stack(com.blakebr0.extendedcrafting.block.ModBlocks.blockFrame),
            'F', stack(ModObject.itemMaterial.getItem(), 71),
            'G', stack(com.blakebr0.extendedcrafting.item.ModItems.itemMaterial, 0),
            'H', stack(ModItems.resource, 4),
            'I', stack(RegistryExtended.INGOT_WILLOWALLOY),
            'J', stack(TFItems.itemMaterial, 514),
            'K', stack(ModBlocks.neutronium_compressor),
            'L', stack(ModItems.resource, 1),
            'M', stack(TconEvoItems.METAL, 13),
            'N', stack(com.blakebr0.extendedcrafting.item.ModItems.itemMaterial, 13),
            'O', stack(com.blakebr0.extendedcrafting.item.ModItems.itemMaterial, 2),
            'P', stack(com.blakebr0.extendedcrafting.item.ModItems.itemMaterial, 19));

        shaped("enderuhandybag1", stack(EnderUtilitiesItems.HANDY_BAG, 1, 1),
            " ABABABA ",
            " CD   DC ",
            " E F F E ",
            " EG H GE ",
            "  IJKJI  ",
            " EG H GE ",
            " E F F E ",
            " CL   LC ",
            " MNMNMNM ",
            'A', stack(ModItems.resource, 1),
            'B', stack(ItemsAS.useableDust, 0),
            'C', stack(vazkii.botania.common.item.ModItems.manaResource, 14),
            'D', stack(ItemsAS.perkGem, 2),
            'E', stack(EnderUtilitiesItems.ENDER_PART, 2),
            'F', stack(RegistryPackItems.FIELD_GENERATOR_V1),
            'G', stack(TconEvoItems.METAL, 8),
            'H', stack(EnderUtilitiesItems.ENDER_PART, 17),
            'I', stack(RegistryExtended.INGOT_TERRA_ALLOY),
            'J', stack(AEItems.SINGULARITY.asItem()),
            'K', stack(EnderUtilitiesItems.HANDY_BAG, 0),
            'L', stack(ItemsAS.perkGem, 0),
            'M', stack(ModItems.resource, 4),
            'N', stack(ItemsAS.useableDust, 1));

        if (Loader.isModLoaded("functionalstoragelegacy")) FunctionalStorageRecipes.register0();

        shaped("infinitecapacitor", stack("avaritiaio:infinitecapacitor", 0, 1),
            " AABAAAA ",
            " ACBCCCA ",
            " ACBCCCA ",
            " ACBCCCA ",
            " ACBCCCA ",
            " ACBCCCA ",
            " AABAAAA ",
            "  D   D  ",
            "  D   D  ",
            'A', stack(ModItems.resource, 6),
            'B', stack(ModItems.resource, 5),
            'C', stack(ModItems.resource, 1),
            'D', stack(ModItems.resource, 4));
    }

    private static void shaped(String name, ItemStack result, Object... definition) {
        var shape = CraftingHelper.parseShaped(definition);
        shape.mirrored = false;
        var recipe = new ExtremeShapedRecipe(result, shape);
        var id = new ResourceLocation(Tags.MOD_ID, "extreme/" + name);
        AvaritiaRecipeManager.EXTREME_RECIPES.put(id, recipe.setRegistryName(id));
    }

    private static void shapeless(String name, ItemStack result, Object... inputs) {
        var ingredients = NonNullList.<Ingredient>create();
        for (var input : inputs) ingredients.add(ingredient(input));
        var recipe = new ExtremeShapelessRecipe(ingredients, result);
        var id = new ResourceLocation(Tags.MOD_ID, "extreme/" + name);
        AvaritiaRecipeManager.EXTREME_RECIPES.put(id, recipe.setRegistryName(id));
    }

    private static final class TinyMobFarmRecipes {
        private static void register0() {
            shaped("mobfarm_ultimate", stack(TinyMobFarm.blockMobFarms.get(EnumMobFarm.ULTIMATE.ordinal()), 0, 1),
                "AAAAAAAAA",
                "ABC   DEA",
                "AFGHGHGIA",
                "A HJKLH A",
                "A GMNMG A",
                "A HOKPH A",
                "AQGHGHGRA",
                "AST   UVA",
                "WXWXWXWXW",
                'A', stack(ModObject.blockHolyFusedQuartz.getBlock(), 0),
                'B', DMLRegistry.getPristineMatter("spider"),
                'C', DMLRegistry.getPristineMatter("slime"),
                'D', DMLRegistry.getPristineMatter("thermal_elemental"),
                'E', DMLRegistry.getPristineMatter("blaze"),
                'F', DMLRegistry.getPristineMatter("creeper"),
                'G', stack(RegistryExtended.CIRCUIT_ARK),
                'H', stack(DMLRegistry.ITEM_GLITCH_INGOT),
                'I', DMLRegistry.getPristineMatter("ghast"),
                'J', DMLRegistry.getPristineMatter("shulker"),
                'K', stack(RegistryPackItems.UNIVERSALALLOYT2),
                'L', DMLRegistry.getPristineMatter("enderman"),
                'M', stack(TinyMobFarm.blockMobFarms.get(EnumMobFarm.INFERNAL.ordinal())),
                'N', stack(RegistryPackItems.SOUL_CORE),
                'O', DMLRegistry.getPristineMatter("dragon"),
                'P', DMLRegistry.getPristineMatter("wither"),
                'Q', DMLRegistry.getPristineMatter("skeleton"),
                'R', DMLRegistry.getPristineMatter("wither_skeleton"),
                'S', DMLRegistry.getPristineMatter("zombie"),
                'T', DMLRegistry.getPristineMatter("guardian"),
                'U', DMLRegistry.getPristineMatter("tinker_slime"),
                'V', DMLRegistry.getPristineMatter("witch"),
                'W', stack(BotaniaCompat.gaiaBlock),
                'X', stack(ModBlocks.resource, 2));
        }
    }

    private static final class FunctionalStorageRecipes {
        private static void register0() {
            shaped("functionalstoragemaxstorageupgrade", stack(RegistrationHandler.MAX_STORAGE_UPGRADE),
                "         ",
                "         ",
                " AA   AA ",
                "A  A A  A",
                "A  BCB  A",
                "A  A A  A",
                " AA   AA ",
                "         ",
                "         ",
                'A', stack(ModItems.resource, 3),
                'B', stack(ModItems.resource, 1),
                'C', stack(RegistrationHandler.NETHERITE_UPGRADE));
        }
    }
}
