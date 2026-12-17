package github.kasuminova.novaeng.common.integration.recipes;

import WayofTime.bloodmagic.core.RegistrarBloodMagicBlocks;
import cofh.thermalexpansion.util.managers.machine.CrucibleManager;
import cofh.thermalexpansion.util.managers.machine.PulverizerManager;
import cofh.thermalexpansion.util.managers.machine.SmelterManager;
import cofh.thermalfoundation.init.TFBlocks;
import cofh.thermalfoundation.init.TFItems;
import com.blakebr0.extendedcrafting.item.ModItems;
import com.brandon3055.draconicevolution.DEFeatures;
import com.brandon3055.draconicevolution.api.fusioncrafting.FusionRecipeAPI;
import com.brandon3055.draconicevolution.api.fusioncrafting.SimpleFusionRecipe;
import crazypants.enderio.base.init.ModObject;
import de.ellpeck.actuallyadditions.api.ActuallyAdditionsAPI;
import electroblob.wizardry.registry.WizardryBlocks;
import electroblob.wizardry.registry.WizardryItems;
import fi.dy.masa.enderutilities.registry.EnderUtilitiesItems;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import ic2.api.recipe.Recipes;
import mekanism.api.gas.GasRegistry;
import mekanism.api.gas.GasStack;
import mekanism.api.infuse.InfuseRegistry;
import mekanism.common.MekanismItems;
import mekanism.common.recipe.RecipeHandler;
import morph.avaritia.init.ModBlocks;
import mustapelto.deepmoblearning.common.DMLRegistry;
import nc.recipe.NCRecipes;
import net.foxmcloud.draconicadditions.DAFeatures;
import net.lrsoft.mets.item.crafting.ItemCraftingManager;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.OreIngredient;
import techguns.TGBlocks;
import techguns.TGItems;
import techguns.tileentities.operation.BlastFurnaceRecipes;
import vazkii.botania.api.BotaniaAPI;
import xy177.farmersfuturedelight.common.registry.FFDItems;
import zmaster587.advancedRocketry.api.AdvancedRocketryItems;
import zmaster587.advancedRocketry.tile.multiblock.machine.TileCrystallizer;
import zmaster587.advancedRocketry.tile.multiblock.machine.TileCuttingMachine;
import zmaster587.libVulpes.api.material.AllowedProducts;
import zmaster587.libVulpes.api.material.MaterialRegistry;
import zmaster587.libVulpes.recipe.RecipesMachine;

import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.ingredient;
import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.stack;
import static net.minecraft.item.ItemStack.areItemsEqual;

public final class PackProcessorEdits {
    private PackProcessorEdits() {
    }

    public static void register() {
        nuclearCraft();
        thermalExpansion();
        mekanism();
        if (Loader.isModLoaded("techguns")) Techguns.register();
        if (Loader.isModLoaded("super_solar_panels")) industrialCraft();
        botania();
        fusion();
        empowerer();
        rocketry();
    }

    private static void nuclearCraft() {
        alloy(stack(ModItems.itemMaterial, 36, 4), stack(ModItems.itemMaterial, 40), stack(ModItems.itemMaterial, 48), 2, 4);
        alloy(stack(EnderUtilitiesItems.ENDER_PART, 1, 2), DMLRegistry.getLivingMatter("extraterrestrial"),
            stack(ModItems.itemMaterial, 36, 2), 2, 4);
        alloy(stack(ModObject.itemMaterial.getItem(), 38, 2), stack(ModObject.itemMaterial.getItem(), 38), stack(ModObject.itemMaterial.getItem(), 3), 0.5, 1);
        alloy(stack(ModObject.itemAlloyIngot.getItem(), 2), stack(ModObject.itemMaterial.getItem(), 36), stack(EnderUtilitiesItems.ENDER_PART), 1, 1);
        alloy(stack("jaopca:item_dustwillowalloy"), stack(TFItems.itemMaterial, 167), stack(EnderUtilitiesItems.ENDER_PART, 1), 1, 1);
        alloy(DMLRegistry.getPristineMatter("enderman"), stack(ModItems.itemMaterial, 48), stack(EnderUtilitiesItems.ENDER_PART, 2), 1, 1);
        alloy(stack(Items.IRON_INGOT), stack(com.sosnitzka.taiga.Items.obsidioriteIngot), stack(ModItems.itemMaterial, 0, 2), 1, 1);
        alloy(stack(Items.GLOWSTONE_DUST), stack(Items.CLAY_BALL), stack(ModObject.itemMaterial.getItem(), 76, 2), 1, 1);

        var enderium = FluidRegistry.getFluidStack("enderium", 288);
        var material = stack(ModItems.itemMaterial, 40);
        if (enderium != null) NCRecipes.infuser.addRecipe("netherStar", enderium, material, 4.0, 8.0);
        var scrap = stack(FFDItems.NETHERITE_SCRAP);
        var debris = FluidRegistry.getFluidStack("ancient_debris", 144);
        if (debris != null) {
            NCRecipes.ingot_former.addRecipe(debris, scrap, 1.0, 1.0);
            NCRecipes.melter.addRecipe(scrap, debris, 1.25, 1.5);
        }
        var silicon = MaterialRegistry.getItemStackFromMaterialAndType("Silicon", AllowedProducts.getProductByName("INGOT"));
        var recipes = NCRecipes.manufactory.getRecipeList();
        for (int index = recipes.size() - 1; index >= 0; index--) {
            var recipe = recipes.get(index);
            if (recipe.getItemProducts().stream().anyMatch(product -> areItemsEqual(product.getStack(), silicon))) {
                NCRecipes.manufactory.removeRecipe(recipe);
            }
        }
    }

    static void refreshNuclearCraft() {
        NCRecipes.alloy_furnace.postReload();
        NCRecipes.infuser.postReload();
        NCRecipes.ingot_former.postReload();
        NCRecipes.melter.postReload();
        NCRecipes.manufactory.postReload();
    }

    private static void alloy(ItemStack first, ItemStack second, ItemStack output, double time, double power) {
        NCRecipes.alloy_furnace.addRecipe(first, second, output, time, power);
    }

    private static void thermalExpansion() {
        var magma = new ItemStack(Blocks.MAGMA);
        var moltenMagma = FluidRegistry.getFluidStack("magma_fluid", 288);
        if (moltenMagma != null) {
            CrucibleManager.removeRecipe(magma);
            CrucibleManager.addRecipe(12_213, magma, moltenMagma);
        }
        smeltGlass(102, TFBlocks.blockGlassAlloy, 6);
        smeltGlass(103, TFBlocks.blockGlassAlloy, 7);
        smeltGlass(70, TFBlocks.blockGlass, 6);
        smeltGlass(101, TFBlocks.blockGlassAlloy, 5);
        smeltGlass(66, TFBlocks.blockGlass, 2);
        for (int color = 0; color < 16; color++) {
            PulverizerManager.addRecipe(1000, stack(vazkii.botania.common.item.ModItems.petal, color), stack(vazkii.botania.common.item.ModItems.dye, color, 2));
        }
    }

    private static void smeltGlass(int metal, Block glass, int meta) {
        var quartz = stack(ModObject.blockFusedQuartz.getItem(), 0, 2);
        SmelterManager.addRecipe(6000, stack(TFItems.itemMaterial, metal),
            quartz, stack(glass, meta, 2), stack(TFItems.itemMaterial, 865), 15);
    }

    private static void mekanism() {
        MekanismItems.FilterUpgrade.setMaxStackSize(64);
        var yellowcake = stack(MekanismItems.YellowCakeUranium, 0, 2);
        var uranium = stack(MekanismItems.Ingot, 8);
        RecipeHandler.addEnrichmentChamberRecipe(uranium, yellowcake);
        var antimatter = stack(MekanismItems.AntimatterPellet);
        var crystallizer = RecipeHandler.Recipe.CHEMICAL_CRYSTALLIZER;
        for (var recipe : crystallizer.get().values().stream().filter(
            recipe -> areItemsEqual(recipe.getOutput().output, antimatter)).toList()) {
            RecipeHandler.removeRecipe(crystallizer, recipe);
        }
        var enriched = stack(MekanismItems.EnrichedAlloy);
        var steel = stack(TFItems.itemMaterial, 160);
        var infuser = RecipeHandler.Recipe.METALLURGIC_INFUSER;
        for (var recipe : infuser.get().values().stream().filter(recipe ->
            areItemsEqual(recipe.getInput().inputStack, steel) && areItemsEqual(recipe.getOutput().output, enriched)).toList()) {
            RecipeHandler.removeRecipe(infuser, recipe);
        }
        var carbon = InfuseRegistry.get("CARBON");
        for (var iron : OreDictionary.getOres("rawOreIron", false)) {
            var input = iron.copy();
            input.setCount(4);
            RecipeHandler.addMetallurgicInfuserRecipe(carbon, 80, input, new ItemStack(Blocks.IRON_ORE));
        }
        ambient(5, "unstabledimensional", 0.2);
        ambient(43, "unstabledimensional", 0.2);
        ambient(100, "brine", 0.5);
    }

    private static void ambient(int dimension, String gasName, double chance) {
        var gas = GasRegistry.getGas(gasName);
        if (gas != null) RecipeHandler.addAmbientGas(dimension, new GasStack(gas, 1), chance);
    }

    private static void industrialCraft() {
        var plate = stack("super_solar_panels:crafting", 41);
        Recipes.compressor.addRecipe(Recipes.inputFactory.forOreDict("ingotIridium", 9), null, false, plate);
    }

    private static void botania() {
        BotaniaAPI.registerPureDaisyRecipe(Blocks.DIRT.getDefaultState(), ModBlocks.resource.getStateFromMeta(1), 30);
    }

    private static void fusion() {
        var module = stack(MekanismItems.ModuleBase);
        for (var recipe : FusionRecipeAPI.getRecipes().stream().filter(
            recipe -> areItemsEqual(recipe.getRecipeOutput(ItemStack.EMPTY), module)).toList()) {
            FusionRecipeAPI.removeRecipe(recipe);
        }
        var heart = stack(DAFeatures.chaosHeart);
        var brick = stack(RegistrarBloodMagicBlocks.DECORATIVE_BRICK, 2);
        var hxs = stack(RegistryPackItems.HXS);
        var shard = stack(DEFeatures.chaosShard);
        var core = stack(DEFeatures.chaoticCore);
        FusionRecipeAPI.addRecipe(new SimpleFusionRecipe(heart, stack(DEFeatures.dragonHeart), 5_400_000_000L, 3,
            brick, hxs, hxs, "Antimatter", "Antimatter", shard, shard, core,
            core, shard, shard, "Antimatter", "Antimatter", hxs, hxs, brick));
    }

    private static void empowerer() {
        ActuallyAdditionsAPI.EMPOWERER_RECIPES.removeIf(recipe -> {
            var name = recipe.getOutput().getItem().getRegistryName();
            return name.getNamespace().equals("moreplates") && switch (name.getPath()) {
                case "empowered_restonia_plate", "empowered_restonia_gear", "empowered_void_gear",
                     "empowered_void_plate",
                     "empowered_palis_plate", "empowered_palis_gear", "empowered_enori_plate", "empowered_enori_gear",
                     "empowered_emeradic_plate", "empowered_emeradic_gear", "empowered_diamatine_plate",
                     "empowered_diamatine_gear" -> true;
                default -> false;
            };
        });
        var output = stack(WizardryItems.grand_crystal);
        var input = stack(WizardryBlocks.crystal_block);
        ActuallyAdditionsAPI.addEmpowererRecipe(ingredient(input), output,
            new OreIngredient("blockLitherite"), new OreIngredient("blockErodium"),
            new OreIngredient("blockKyronite"), new OreIngredient("blockPladium"), 320_000, 900, new float[]{0.5f, 0.7f, 0.3f});
    }

    private static void rocketry() {
        var boule = MaterialRegistry.getItemStackFromMaterialAndType("Silicon", AllowedProducts.getProductByName("BOULE"));
        var wafer = stack(AdvancedRocketryItems.itemWafer);
        var machines = RecipesMachine.getInstance();
        machines.getRecipes(TileCrystallizer.class).removeIf(recipe ->
            recipe.getOutput().stream().anyMatch(output -> areItemsEqual(output, boule)));
        machines.getRecipes(TileCuttingMachine.class).removeIf(recipe ->
            recipe.getOutput().stream().anyMatch(output -> areItemsEqual(output, wafer)));
    }

    public static final class Techguns {
        public static final Item SHARED_ITEM = TGItems.SHARED_ITEM;
        static final Block ORE = TGBlocks.TG_ORE;

        private static void register() {
            var steel = stack(TFItems.itemMaterial, 160, 4);
            BlastFurnaceRecipes.addRecipe(stack(Items.IRON_INGOT, 0, 4), "rawOreGemCoal", 1, steel, 100, 800);
            var dust = stack(ItemCraftingManager.niobium_titanium_dust, 0, 4);
            var ingot = stack(ItemCraftingManager.niobium_titanium_ingot, 0, 4);
            BlastFurnaceRecipes.addRecipe(dust, stack(Items.COAL, OreDictionary.WILDCARD_VALUE), ingot, 500, 800);
            BlastFurnaceRecipes.addRecipe(dust, "rawOreGemCoal", 1, ingot, 500, 800);
        }
    }
}
