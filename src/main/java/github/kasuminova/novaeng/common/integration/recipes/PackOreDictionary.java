package github.kasuminova.novaeng.common.integration.recipes;

import ae2.core.definitions.AEBlocks;
import ae2.core.definitions.AEItems;
import ae2.core.definitions.AEParts;
import arcaios26.astraladditions.init.BlockInit;
import cofh.thermalfoundation.init.TFItems;
import com.brandon3055.draconicevolution.DEFeatures;
import com.windanesz.ancientspellcraft.registry.ASBlocks;
import com.windanesz.ancientspellcraft.registry.ASItems;
import crazypants.enderio.base.init.ModObject;
import de.ellpeck.actuallyadditions.mod.blocks.InitBlocks;
import electroblob.wizardry.registry.WizardryItems;
import ic2.core.ref.ItemName;
import mcjty.rftools.blocks.ModBlocks;
import mcjty.rftools.items.ModItems;
import nc.init.NCItems;
import net.lrsoft.mets.item.crafting.ItemCraftingManager;
import net.lrsoft.mets.manager.BlockManager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.oredict.OreDictionary;

import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.stack;
import static net.minecraftforge.oredict.OreDictionary.registerOre;

public final class PackOreDictionary {
    private static final String[] DYE_COLORS = {
        "dyeRed", "dyePurple", "dyeCyan", "dyeLightGray", "dyeGray", "dyePink",
        "dyeLime", "dyeYellow", "dyeLightBlue", "dyeMagenta", "dyeOrange"
    };

    private PackOreDictionary() {
    }

    public static void register() {
        registerOre("gemChargedCertusQuartz", stack(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED.asItem()));
        registerOre("itemIlluminatedPanel", stack(AEParts.MONITOR.asItem()));
        registerOre("itemIlluminatedPanel", stack(AEParts.SEMI_DARK_MONITOR.asItem()));
        registerOre("itemIlluminatedPanel", stack(AEParts.DARK_MONITOR.asItem()));
        if (ItemName.wrench.hasInstance()) registerOre("itemWrench", stack(ItemName.wrench.getInstance()));
        if (ItemName.wrench_new.hasInstance()) registerOre("itemWrench", stack(ItemName.wrench_new.getInstance()));
        registerOre("itemWrench", stack(DEFeatures.crystalBinder));
        registerOre("itemWrench", stack(ModItems.smartWrenchItem));
        registerOre("itemWrench", stack(ModObject.itemYetaWrench.getItem()));
        registerOre("itemWrench", stack(TFItems.itemWrench));
        registerOre("gui", stack(AEItems.SILICON_PRESS.asItem()));
        registerOre("jin", stack(AEItems.LOGIC_PROCESSOR_PRESS.asItem()));
        registerOre("zuanshi", stack(AEItems.ENGINEERING_PROCESSOR_PRESS.asItem()));
        registerOre("gcsts", stack(AEItems.CALCULATION_PROCESSOR_PRESS.asItem()));
        registerOre("flyks", stack(AEBlocks.FLUIX_BLOCK.asItem()));
        registerOre("haimian", stack(Blocks.SPONGE));
        registerOre("oreNiobium", stack(BlockManager.niobiumOre));
        if (Loader.isModLoaded("super_solar_panels")) {
            registerOre("oreIridium", stack("super_solar_panels:iridium_ore"));
            registerOre("orePlatinum", stack("super_solar_panels:platium_ore"));
            registerOre("blockPlatinum", stack("super_solar_panels:platium_block"));
            registerOre("blockIridium", stack("super_solar_panels:iridium_block"));
        }
        registerOre("oreDilithium", stack(com.sosnitzka.taiga.Blocks.dilithiumOre));
        if (Loader.isModLoaded("techguns")) {
            registerOre("oreTitanium", stack(PackProcessorEdits.Techguns.ORE, 3));
            remove("circuitBasic", stack(PackProcessorEdits.Techguns.SHARED_ITEM, 65));
            remove("circuitElite", stack(PackProcessorEdits.Techguns.SHARED_ITEM, 66));
        }
        registerOre("oreDevoritium", stack(ASBlocks.DEVORITIUM_ORE));
        registerOre("blockDevoritium", stack(ASBlocks.DEVORITIUM_BLOCK));
        registerOre("ingotDevoritium", stack(ASItems.devoritium_ingot));
        registerOre("nuggetDevoritium", stack(ASItems.devoritium_nugget));
        registerOre("barsDevoritium", stack(ASBlocks.DEVORITIUM_BARS));
        registerOre("oreTitanium", stack(BlockManager.titaniumOre));
        registerOre("oreDimensionalShard", stack(ModBlocks.dimensionalShardBlock));
        registerOre("oreDimensionalShard", stack(ModBlocks.dimensionalShardBlock, 1));
        registerOre("oreDimensionalShard", stack(ModBlocks.dimensionalShardBlock, 2));
        registerOre("dustNiobium", stack(ItemCraftingManager.niobium_dust));
        registerOre("oreQuartzBlack", stack(InitBlocks.blockMisc, 3));
        registerOre("plateTitanium", stack(ItemCraftingManager.titanium_plate));
        registerOre("ingotTitanium", stack(ItemCraftingManager.titanium_ingot));
        registerOre("blockTitanium", stack(BlockManager.titaniumBlock));
        registerOre("nuggetTitanium", stack(ItemCraftingManager.titanium_nugget));
        registerOre("dustTitanium", stack(ItemCraftingManager.titanium_dust));
        registerOre("dustCobalt", stack(ModObject.itemMaterial.getItem(), 31));
        registerOre("dustArdite", stack(ModObject.itemMaterial.getItem(), 30));
        registerOre("blockAstralStarmetal", stack(BlockInit.BLOCK_STARMETAL));
        for (var entry : ForgeRegistries.ITEMS.getEntries()) {
            var id = entry.getKey();
            var item = entry.getValue();
            var path = id.getPath();
            switch (id.getNamespace()) {
                case "taiga" -> {
                    if (path.endsWith("_ore"))
                        registerOre("ore" + upperFirst(path.substring(0, path.length() - 4)), new ItemStack(item));
                    if (path.endsWith("_block"))
                        registerOre("block" + upperFirst(path.substring(0, path.length() - 6)), new ItemStack(item));
                }
                case "deepmoblearning" -> {
                    if (path.startsWith("living_matter")) registerOre("livingMatter", new ItemStack(item));
                    else if (path.startsWith("pristine_matter")) registerOre("pristine", new ItemStack(item));
                    else if (path.startsWith("data_model") && !path.endsWith("blank"))
                        registerOre("dataModel", new ItemStack(item));
                }
                case "ancientspellcraft" -> {
                    if (path.startsWith("crystal_ore_"))
                        registerCrystal(path.substring("crystal_ore_".length()), new ItemStack(item));
                }
                default -> {
                }
            }
        }
    }

    private static void registerCrystal(String element, ItemStack ore) {
        int crystal = switch (element) {
            case "fire" -> 1;
            case "ice" -> 2;
            case "lightning" -> 3;
            case "necromancy" -> 4;
            case "earth" -> 5;
            case "sorcery" -> 6;
            case "healing" -> 7;
            default -> -1;
        };
        if (crystal < 0) return;
        var suffix = upperFirst(element);
        registerOre("ore" + suffix, ore);
        registerOre("gem" + suffix, stack(WizardryItems.magic_crystal, crystal));
    }

    static void adjustDyes() {
        removeDye("dyeBlack", stack(Items.DYE));
        removeDye("dyeBlack", stack(ModObject.itemMaterial.getItem(), 50));
        removeDye("dyeGreen", stack(ModObject.itemMaterial.getItem(), 48));
        removeDye("dyeBrown", stack(Items.DYE, 3));
        removeDye("dyeBrown", stack(ModObject.itemMaterial.getItem(), 49));
        removeDye("dyeBrown", stack(NCItems.cocoa_solids));
        removeDye("dyeBlue", stack(Items.DYE, 4));
        removeDye("dyeWhite", stack(Items.DYE, 15));
        for (var color : DYE_COLORS) {
            for (var dye : OreDictionary.getOres(color, false)) registerOre("dye", dye);
        }
    }

    private static void removeDye(String color, ItemStack dye) {
        remove(color, dye);
        remove("dye", dye);
    }

    private static void remove(String name, ItemStack item) {
        OreDictionary.getOres(name, false).removeIf(candidate -> ItemStack.areItemsEqual(candidate, item));
    }

    private static String upperFirst(String name) {
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }
}
