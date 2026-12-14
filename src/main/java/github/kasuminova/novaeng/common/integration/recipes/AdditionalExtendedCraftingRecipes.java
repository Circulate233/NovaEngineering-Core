package github.kasuminova.novaeng.common.integration.recipes;

import cn.davidma.tinymobfarm.common.TinyMobFarm;
import cn.davidma.tinymobfarm.core.EnumMobFarm;
import cofh.thermalexpansion.init.TEItems;
import cofh.thermalfoundation.init.TFBlocks;
import com.blakebr0.extendedcrafting.crafting.endercrafter.EnderCrafterRecipeManager;
import com.blakebr0.extendedcrafting.crafting.table.TableRecipeManager;
import com.blakebr0.extendedcrafting.item.ModItems;
import com.brandon3055.draconicevolution.DEFeatures;
import com.chocohead.gravisuite.GS_Items;
import com.gripe.megacells.definition.MEGAItems;
import crazypants.enderio.base.init.ModObject;
import crazypants.enderio.machines.init.MachineObject;
import fi.dy.masa.enderutilities.registry.EnderUtilitiesItems;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import ic2.core.ref.BlockName;
import jackyy.avaritiatweaks.tweaks.ModTweaks;
import mekanism.common.MekanismBlocks;
import mekanism.generators.common.GeneratorsBlocks;
import morph.avaritia.init.ModBlocks;
import mustapelto.deepmoblearning.common.DMLRegistry;
import net.foxmcloud.draconicadditions.DAFeatures;
import net.lrsoft.mets.item.crafting.ItemCraftingManager;
import net.lrsoft.mets.item.reactor.ReactorItemManager;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.NonNullList;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.fml.common.Loader;

import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.ingredient;
import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.stack;
import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.tagged;

public final class AdditionalExtendedCraftingRecipes {
    private AdditionalExtendedCraftingRecipes() {
    }

    public static void register() {
        EnderCrafterRecipeManager.getInstance().removeRecipes(stack(ModItems.itemMaterial, 40));
        EnderCrafterRecipeManager.getInstance().removeRecipes(stack(ModItems.itemMaterial, 48));

        if (Loader.isModLoaded("super_solar_panels")) {
            shapeless(stack(ModItems.itemMaterial, 32, 60),
                stack(ModItems.itemMaterial, 48), "ingotCrystaltine", "ingotIron", "ingotGold",
                "ingotElvenElementium", "ingotManasteel", "ingotDarkSteel", "ingotPulsatingIron",
                "ingotConductiveIron", "ingotRedstoneAlloy", "ingotVibrantAlloy", "ingotEnergeticAlloy",
                "ingotElectricalSteel", "ingotDraconium", "ingotSoularium", "ingotEndSteel",
                "ingotMelodicAlloy", "ingotCrystallineAlloy", "ingotEnergeticSilver", "ingotVividAlloy",
                "ingotBlackIron", stack("super_solar_panels:crafting", 4),
                stack(ItemCraftingManager.niobium_titanium_ingot), stack(RegistryExtended.INGOT_MODULARIUM),
                "ingotRefinedGlowstone", "ingotOsmium", "ingotPhotonium", "ingotShadowium",
                "ingotSkySteel", "ingotSignalum", "ingotLumium", "ingotAlloyT1", "ingotAlloyT2",
                "ingotPsiAlloy", "ingotBlueAlloy", "ingotEnderium", "ingotWillowalloy", "ingotNetherite",
                "ingotDraconiumAwakened", "ingotStellarAlloy", "ingotManyullyn", "ingotEnergium",
                "ingotUUMatter", "ingotSolarium", "ingotBoundMetal", "ingotSentientMetal",
                "ingotCosmicNeutronium", stack(DMLRegistry.ITEM_GLITCH_INGOT),
                "ingotCrystalMatrix", "ingotTerrasteel", "gaiaIngot", "ingotOrichalcos", "ingotTerraAlloy",
                "ingotFallenStarAlloy", "ingotWyvernMetal", "ingotDraconicMetal", "ingotChaoticMetal");
        }

        shaped(0, stack(EnderUtilitiesItems.HANDY_BAG),
            "AB   BA",
            "AB   BA",
            "CDDEDDC",
            "AFG GFA",
            " H I H ",
            "AFG GFA",
            "AACJCAA",
            'A', "plateEnderium",
            'B', "manaPearl",
            'C', stack(morph.avaritia.init.ModItems.resource),
            'D', stack(EnderUtilitiesItems.ENDER_PART, 50),
            'E', "compressed2xDustBedrock",
            'F', stack(EnderUtilitiesItems.ENDER_PART, 1),
            'G', stack(ItemsAS.craftingComponent, 4),
            'H', "ingotBlueAlloy",
            'I', stack(TEItems.itemSatchel, 4),
            'J', stack(ItemCraftingManager.nano_living_metal));

        shaped(0, stack(GeneratorsBlocks.Reactor),
            "ABCCCBA",
            "BD D DB",
            "E FGF E",
            "HHHFHHH",
            "E IFI E",
            "BDJ JDB",
            "ABI IBA",
            'A', stack(BlockName.resource.getInstance(), 11),
            'B', stack(GeneratorsBlocks.Reactor, 1),
            'C', "itemIlluminatedPanel",
            'D', "alloyUltimate",
            'E', stack(GeneratorsBlocks.ReactorGlass),
            'F', stack(RegistryPackItems.FIELD_GENERATOR_V1),
            'G', ingredient(tagged(stack(MekanismBlocks.GasTank), "tier", 0)),
            'H', stack(ItemCraftingManager.superconducting_cable),
            'I', "circuitUltimate",
            'J', "circuitElite");

        if (Loader.isModLoaded("super_solar_panels")) {
            shaped(0, stack("super_solar_panels:machines", 8, 1),
                "ABABABABA",
                "CDEFGFEDC",
                "CHIHJHIHC",
                "CKLMNMLKC",
                "OGOPQPOGO",
                "RKSTNTSKR",
                "RHIHJHIHR",
                "UDVWGXVDU",
                "UUYYYYYUU",
                'A', "solarsplitter",
                'B', stack("super_solar_panels:crafting", 7),
                'C', stack(ModObject.itemMaterial.getItem(), 54),
                'D', stack(ModBlocks.resource, 0),
                'E', stack(vazkii.botania.common.block.ModBlocks.storage, 1),
                'F', stack(com.meteor.extrabotany.common.block.ModBlocks.orichalcosblock),
                'G', stack(ModBlocks.resource, 2),
                'H', stack(ItemCraftingManager.superconducting_cable),
                'I', stack(GS_Items.CRAFTING.getInstance(), 2),
                'J', stack(RegistryPackItems.FIELD_GENERATOR_V1),
                'K', stack(ItemCraftingManager.living_circuit),
                'L', MEGAItems.ACCUMULATION_PROCESSOR_PRINT.stack(),
                'M', stack(DEFeatures.chaoticCore),
                'N', stack("super_solar_panels:machines", 7),
                'O', stack(GS_Items.CRAFTING.getInstance(), 1),
                'P', stack("super_solar_panels:crafting", 34),
                'Q', stack(ModTweaks.enhancementCrystal),
                'R', stack(ModObject.blockAlloyEndergy.getItem(), 3),
                'S', stack(TFBlocks.blockStorageAlloy, 7),
                'T', stack(DAFeatures.chaoticEnergyCore),
                'U', stack(BlockName.resource.getInstance(), 13),
                'V', stack(ItemCraftingManager.super_iridium_compress_plate),
                'W', stack(ReactorItemManager.advOCHeatVent),
                'X', stack(ReactorItemManager.advHeatVent),
                'Y', stack(ItemCraftingManager.neutron_plate));

            shaped(0, stack("super_solar_panels:machines", 7, 1),
                "ABABABA",
                "CDEFEDC",
                "CGHIHGC",
                "JEKLKEJ",
                "CGHIHGC",
                "CDEFEDC",
                "MNNONNM",
                'A', "itemPlatePhotovoltaic",
                'B', stack(MachineObject.block_solar_panel.getItem(), 6),
                'C', "ingotAlloyT2",
                'D', stack(ModItems.itemMaterial, 11),
                'E', "plateGelidEnderium",
                'F', stack(DEFeatures.draconicEnergyCore),
                'G', "circuitUltimate",
                'H', stack(DEFeatures.awakenedCore),
                'I', "blockCrystalMatrix",
                'J', stack("super_solar_panels:machines", 6),
                'K', stack("super_solar_panels:crafting", 44),
                'L', stack("super_solar_panels:crafting", 35),
                'M', stack(BlockName.resource.getInstance(), 13),
                'N', stack(BlockName.resource.getInstance(), 11),
                'O', "blockCosmicNeutronium");
        }

        shaped(0, stack(ModItems.itemMaterial, 13, 6),
            "      A  ",
            "      A  ",
            "AAABCBA  ",
            "  BDEDB  ",
            "  CFGFC  ",
            "  BDEDB  ",
            "  ABCBAAA",
            "  A      ",
            "  A      ",
            'A', stack(ModItems.itemMaterial, 19),
            'B', "ingotAlloyT1",
            'C', "ingotCosmicNeutronium",
            'D', stack(ItemCraftingManager.neutron_plate),
            'E', "ingotTerraAlloy",
            'F', "ingotFallenStarAlloy",
            'G', "ingotAlloyT2");

        shaped(0, stack(ModItems.itemMaterial, 12, 4),
            "     A ",
            "AABCBA ",
            " BDEDB ",
            " CFGFC ",
            " BDEDB ",
            " ABCBAA",
            " A     ",
            'A', stack(ModItems.itemMaterial, 18),
            'B', "ingotCrystalMatrix",
            'C', "ingotTerrasteel",
            'D', "ingotCosmicNeutronium",
            'E', "ingotDraconicMetal",
            'F', "ingotTerraAlloy",
            'G', "ingotFallenStarAlloy");

        shaped(0, stack(ModItems.itemMaterial, 11, 4),
            "     A ",
            "AABBBA ",
            " BCDCB ",
            " BDEDB ",
            " BCDCB ",
            " ABBBAA",
            " A     ",
            'A', stack(ModItems.itemMaterial, 17),
            'B', "nuggetCosmicNeutronium",
            'C', stack(ModItems.itemMaterial, 2),
            'D', "ingotCrystalMatrix",
            'E', "ingotTerraAlloy");

        shaped(0, stack(ModItems.itemMaterial, 10, 4),
            "   A ",
            "ABCB ",
            " CDC ",
            " BCBA",
            " A   ",
            'A', stack(ModItems.itemMaterial, 16),
            'B', stack(ModItems.itemMaterial, 2),
            'C', "ingotBlueAlloy",
            'D', "ingotTerrasteel");

        shaped(0, stack(ModItems.itemMaterial, 19, 16),
            "         ",
            "     A   ",
            " BBBBAB  ",
            "AAAAAAAA ",
            " BBBBAB  ",
            " CCCBAB  ",
            " CCCBAB  ",
            " CCCBAB  ",
            "     A   ",
            'A', "ingotUltimate",
            'B', stack(ModItems.itemMaterial, 18),
            'C', stack(ModItems.itemMaterial, 2));

        shaped(0, stack(ModItems.itemMaterial, 18, 4),
            "    A  ",
            " BBBAB ",
            "AAAAAAA",
            " CCCAB ",
            " CCCAB ",
            " CCCAB ",
            "    A  ",
            'A', "ingotCrystaltine",
            'B', stack(ModItems.itemMaterial, 17),
            'C', stack(ModItems.itemMaterial, 2));

        shaped(0, stack(ModItems.itemMaterial, 17, 4),
            "    A  ",
            " BBBAB ",
            "AAAAAAA",
            " CCCAB ",
            " DDCAB ",
            " DDCAB ",
            "    A  ",
            'A', "ingotVibrantAlloy",
            'B', "ingotDarkSteel",
            'C', stack(ModItems.itemMaterial, 2),
            'D', stack(ModItems.itemMaterial, 16));

        shaped(0, stack(ModItems.itemMaterial, 16, 6),
            " AABA",
            "BBBBB",
            " CCBA",
            " CCBA",
            "   B ",
            'A', stack(ModItems.itemMaterial, 2),
            'B', "ingotPlatinum",
            'C', stack(ModItems.itemMaterial, 15));

        if (Loader.isModLoaded("tinymobfarm")) TinyMobFarmRecipes.register0();
    }

    private static void shaped(int tier, ItemStack result, Object... definition) {
        var shape = CraftingHelper.parseShaped(definition);
        shape.mirrored = false;
        if (tier == 0) TableRecipeManager.getInstance().addShaped(result, shape);
        else TableRecipeManager.getInstance().addShaped(tier, result, shape);
    }

    private static void shapeless(ItemStack result, Object... inputs) {
        var ingredients = NonNullList.<Ingredient>create();
        for (var input : inputs) ingredients.add(ingredient(input));
        TableRecipeManager.getInstance().addShapeless(result, ingredients);
    }

    private static final class TinyMobFarmRecipes {
        private static void register0() {
            shaped(0, stack(TinyMobFarm.blockMobFarms.get(EnumMobFarm.EMERALD.ordinal())),
                "AAAAAAA",
                "A  B  A",
                "A  B  A",
                "ACDEDCA",
                "A  B  A",
                "A  B  A",
                "FGFGFGF",
                'A', "holyFusedQuartz",
                'B', "circuitElite",
                'C', "circuitUltimate",
                'D', "ingotBlueAlloy",
                'E', stack(TinyMobFarm.blockMobFarms.get(EnumMobFarm.DIAMOND.ordinal())),
                'F', "blockEmerald",
                'G', "blockWillowalloy");

            shaped(0, stack(TinyMobFarm.blockMobFarms.get(EnumMobFarm.INFERNAL.ordinal())),
                "AAAAAAAAA",
                "A   B   A",
                "A   C   A",
                "A   B   A",
                "ADEDFDEDA",
                "A   B   A",
                "A   C   A",
                "A   B   A",
                "GHGHGHGHG",
                'A', "holyFusedQuartz",
                'B', "circuitUltimate",
                'C', "ingotTerraAlloy",
                'D', "circuitExtreme",
                'E', "ingotFallenStarAlloy",
                'F', stack(TinyMobFarm.blockMobFarms.get(EnumMobFarm.EMERALD.ordinal())),
                'G', "blockCrystalMatrix",
                'H', "blockWillowalloy");
        }
    }
}
