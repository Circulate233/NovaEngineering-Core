package github.kasuminova.novaeng.common.integration.recipes;

import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import blusunrize.immersiveengineering.api.tool.ExcavatorHandler;
import blusunrize.immersiveengineering.api.tool.ExcavatorHandler.MineralMix;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import net.minecraft.item.Item;
import net.minecraftforge.oredict.OreDictionary;

import java.util.Collection;
import java.util.Locale;

import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.stack;

public final class ImmersiveMineralDefinitions {
    private static final ObjectSet<String> REPLACED = ObjectSet.of(
        "iron", "silver", "quartzite", "cassiterite", "magnetite", "platinum", "uranium", "pyrite",
        "coal", "bauxite", "silt", "cinnabar", "galena", "lapis", "lead", "copper", "gold", "nickel");
    private static final Object2ObjectLinkedOpenHashMap<String, MineralMix> DEPOSITS = new Object2ObjectLinkedOpenHashMap<>();
    private ImmersiveMineralDefinitions() {
    }

    public static void register() {
        ArcFurnaceRecipe.recipeList.removeIf(recipe -> recipe.output != null
            && recipe.output.getItem() == RegistryExtended.INGOT_BLUE_ALLOY.asItem());
        ExcavatorHandler.mineralList.keySet().removeIf(mix -> REPLACED.contains(mix.name.toLowerCase(Locale.ROOT)));
        register("osmium", 25, 0F, new int[]{0, 5, 43},
            new String[]{"oreOsmium"},
            new float[]{1F});
        register("sulfide_copper", 50, 0F, new int[]{0, 5, 43},
            new String[]{"oreCopper", "oreIron", "dustSulfur"},
            new float[]{0.6F, 0.3F, 0.1F});
        register("nether_quartz", 100, 0F, new int[]{-1},
            new String[]{"oreQuartz"},
            new float[]{1F});
        register("wreck_mineral_site", 10, 0F, new int[]{-1},
            new String[]{"oreAncientDebris", "oreQuartz", "oreClathrateGlowstone", "dustGlowstone", "oreCobalt", "oreArdite", "obsidian", "netherrack", "soulSand", "blockMagma"},
            new float[]{0.005F, 0.10F, 0.04F, 0.12F, 0.09F, 0.09F, 0.15F, 0.15F, 0.13F, 0.125F});
        register("manyullyn", 25, 0F, new int[]{-1},
            new String[]{"oreCobalt", "oreArdite", "netherrack", "blockManyullyn"},
            new float[]{0.3F, 0.3F, 0.39F, 0.01F});
        register("resonant_ender", 50, 0F, new int[]{1},
            new String[]{"endstone", "oreClathrateEnder", "blockObsidiorite"},
            new float[]{0.5F, 0.4F, 0.1F});
        register("magnet", 50, 0F, new int[]{0, 5, 43},
            new String[]{"oreGold", "oreIron"},
            new float[]{0.4F, 0.6F});
        register("diamond", 25, 0F, new int[]{0, 5, 43},
            new String[]{"oreCoal", "oreDiamond"},
            new float[]{64F, 1F});
        register("vanilla", 60, 0F, new int[]{0, 5, 43},
            new String[]{"oreEmerald", "oreRedstone", "oreLapis"},
            new float[]{0.2F, 0.4F, 0.4F});
        register("strange", 30, 0F, new int[]{0, -1, 5, 43},
            new String[]{"oreWillowalloy", "oreAquamarine", "oreDraconium", "oreDiamond"},
            new float[]{0.03F, 0.5F, 0.4F, 0.07F});
        register("met", 20, 0F, new int[]{0, 5, 43},
            new String[]{"oreTitanium", "oreNiobium", "oreThorium"},
            new float[]{3F, 1F, 6F});
        register("platinum", 30, 0F, new int[]{0, 5, 43},
            new String[]{"orePlatinum", "oreIridium", "oreNickel"},
            new float[]{0.3F, 0.2F, 0.5F});
        register("cassiterite", 50, 0F, new int[]{0, 5, 43},
            new String[]{"oreCopper", "oreTin"},
            new float[]{0.2F, 0.8F});
        register("nc", 50, 0F, new int[]{0, 5, 43},
            new String[]{"oreLithium", "oreMagnesium", "oreBoron"},
            new float[]{1F, 1F, 1F});
        register("uranium", 40, 0F, new int[]{0, 5, 43},
            new String[]{"oreUranium", "oreLead"},
            new float[]{0.7F, 0.3F});
        register("destabilized_aluminum", 20, 0F, new int[]{0, 5, 43},
            new String[]{"oreSilver", "oreAluminum", "oreClathrateRedstone", "oreLead"},
            new float[]{0.4F, 0.2F, 0.1F, 0.3F});
        register("taiga", 20, 0F, new int[]{0, 5, 43},
            new String[]{"oreDilithium", "blockBasalt", "oreJauxum", "oreVibranium", "oreOvium", "oreKarmesine", "stone"},
            new float[]{1F, 1F, 1F, 0.2F, 1F, 1F, 25F});
        register("more_gems", 15, 0F, new int[]{0, 5, 43},
            new String[]{"oreAmber", "oreSapphire", "oreMalachite", "oreTanzanite", "oreTopaz", "oreRuby", "oreAmethyst", "orePeridot"},
            new float[]{1F, 1F, 1F, 1F, 1F, 1F, 1F, 1F});
        register("alien", 4, 0F, new int[]{0, 5, 43},
            new String[]{"angel", "gui", "jin", "zuanshi", "gcsts", "blockSkyStone", "flyks"},
            new float[]{0.01F, 0.0001F, 0.0001F, 0.0001F, 0.0001F, 0.78F, 0.1096F});
        register("sky_sea", 20, 0F, new int[]{0, 5, 43},
            new String[]{"oreDimensionalShard", "blockPrismarineBrick", "haimian"},
            new float[]{1F, 1F, 1F});
        register("glow", 20, 0F, new int[]{-1},
            new String[]{"dustGlowstone"},
            new float[]{1F});
        register("alfheim", 0, 0.95F, new int[]{6666},
            new String[]{"dreamwood", "ingotElvenElementium", "elvenDragonstone"},
            new float[]{60F, 30F, 10F});
        register("taigan", 20, 0F, new int[]{-1},
            new String[]{"orePrometheum", "oreValyrium", "oreEezo", "oreTiberium", "oreOsram", "netherrack"},
            new float[]{1F, 1F, 1F, 1F, 1F, 27F});
        register("taigae", 20, 0F, new int[]{1},
            new String[]{"oreAurorium", "oreAbyssum", "orePalladium", "oreDuranite", "oreUru", "endstone"},
            new float[]{1F, 1F, 1F, 1F, 1F, 27F});
        registerExcavator(PackMachineItems.SMALL_ORE_DRILL_CONTROLLER);
        registerExcavator(PackMachineItems.MINERAL_EXTRACTOR_CONTROLLER);
        registerExcavator(PackMachineItems.VOID_MINER_CONTROLLER);
        registerExcavator(PackMachineItems.DIFFERENT_WORLD_CONTROLLER);
        registerExcavator(PackMachineItems.MANA_ORE_DRILL_CONTROLLER);
        registerExcavator(PackMachineItems.ORICHALCOS_DRILL_CONTROLLER);
        ExcavatorHandler.recalculateChances(false);
    }

    public static Collection<MineralMix> deposits() {
        return DEPOSITS.values();
    }

    private static void register(String name, int weight, float failure, int[] dimensions, String[] ores, float[] chances) {
        var deposit = ExcavatorHandler.addMineral(name, weight, failure, ores, chances);
        deposit.dimensionWhitelist = dimensions;
        DEPOSITS.put(name, deposit);
    }

    private static void registerExcavator(Item item) {
        OreDictionary.registerOre("excavator", item);
    }
}
