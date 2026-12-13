package github.kasuminova.novaeng.common.registry;

import ae2.core.definitions.AEBlocks;
import ae2.core.definitions.ItemDefinition;
import github.kasuminova.novaeng.NovaEngineeringCore;
import github.kasuminova.novaeng.common.block.BlockAngel;
import github.kasuminova.novaeng.common.block.BlockExtendedFacing;
import github.kasuminova.novaeng.common.block.BlockExtendedOre;
import github.kasuminova.novaeng.common.block.BlockExtendedSubstrate;
import github.kasuminova.novaeng.common.entity.EntityExtendedArrow;
import github.kasuminova.novaeng.common.entity.EntityManaPoolOutputItem;
import github.kasuminova.novaeng.common.item.ItemBasic;
import github.kasuminova.novaeng.common.item.ItemBlockExtended;
import github.kasuminova.novaeng.common.item.ItemExtendedArrow;
import github.kasuminova.novaeng.common.item.ItemExtendedFood;
import github.kasuminova.novaeng.common.item.ItemExtendedMultiTool;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectList;
import morph.avaritia.init.ModItems;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.oredict.OreDictionary;
import singulariteam.eternalsingularity.item.EternalSingularityItem;
import vazkii.botania.common.lib.LibOreDict;

import java.util.UUID;

import static github.kasuminova.novaeng.common.registry.RegistryItems.define;

/**
 * 原 Additions 模组 `novaextended` 与 `pie` 两个扩展包内容的注册入口。
 *
 * <p>这些内容原以数据包形式定义，现改由本模组实现。注册名已规范化为
 * `类型_材料` 形式，但矿物词典名保持原样，以避免改动大量既有脚本。
 */
public final class RegistryExtended {

    public static final ItemDefinition<ItemBasic> MAGIC_BREAKING_STONE = define("magic_breaking_stone", new ItemBasic());
    public static final ItemDefinition<ItemBasic> INGOT_ARK = define("ingot_ark", new ItemBasic(64, true, false));
    public static final ItemDefinition<ItemBasic> INGOT_BLUE_ALLOY = define("ingot_blue_alloy", new ItemBasic(64, false, false));
    public static final ItemDefinition<ItemBasic> INGOT_TERRA_ALLOY = define("ingot_terra_alloy", new ItemBasic(64, false, false));
    public static final ItemDefinition<ItemBasic> INGOT_PSI_ALLOY = define("ingot_psi_alloy", new ItemBasic(64, false, false));
    public static final ItemDefinition<ItemBasic> INGOT_MODULARIUM = define("ingot_modularium", new ItemBasic(64, false, false));
    public static final ItemDefinition<ItemBasic> INGOT_MACHALLOY = define("ingot_machalloy", new ItemBasic(64, false, false));
    public static final ItemDefinition<ItemBasic> INGOT_WILLOWALLOY = define("ingot_willowalloy", new ItemBasic(64, false, false));
    public static final ItemDefinition<ItemBasic> INGOT_FALLEN_STAR_ALLOY = define("ingot_fallen_star_alloy", new ItemBasic(64, false, false));
    public static final ItemDefinition<ItemBasic> CIRCUIT_ARK = define("circuit_ark", new ItemBasic(64, false, false));
    public static final ItemDefinition<ItemBasic> CIRCUIT_EXTREME = define("circuit_extreme", new ItemBasic(64, false, false));
    public static final ItemDefinition<ItemBasic> GEM_CRYSTAL_RGP = define("gem_crystal_rgp", new ItemBasic(64, true, false));
    public static final ItemDefinition<ItemBasic> CRYSTAL_LIFE_ESSENCE = define("crystal_life_essence", new ItemBasic(64, false, false));
    public static final ItemDefinition<ItemBasic> PHOTON_CORE_VARIANT = define("photon_core_variant", new ItemBasic(64, false, false));
    public static final ItemDefinition<ItemBasic> SEED_OMNIPOTENT = define("seed_omnipotent", new ItemBasic(64, false, false));
    public static final ItemDefinition<ItemBasic> MEDAL_RADIANT = define("medal_radiant", new ItemBasic(64, false, true));
    public static final ItemDefinition<ItemBasic> MEDAL_RADIANT_AURIGA = define("medal_radiant_auriga", new ItemBasic(1, true, true));
    public static final ItemDefinition<ItemBasic> MEDAL_RADIANT_HOROLOGIUM = define("medal_radiant_horologium", new ItemBasic(64, true, true));
    public static final ItemDefinition<ItemBasic> MEDAL_RADIANT_CHAMAELEON = define("medal_radiant_chamaeleon", new ItemBasic(64, true, true));
    public static final ItemDefinition<ItemBasic> MEDAL_RADIANT_BOOTES = define("medal_radiant_bootes", new ItemBasic(64, true, false));
    public static final ItemDefinition<ItemBasic> MEDAL_RADIANT_VIVID = define("medal_radiant_vivid", new ItemBasic(64, true, false));
    public static final ItemDefinition<ItemBasic> MEDAL_CHAOTIC_DEVOUR = define("medal_chaotic_devour", new ItemBasic(1, true, false));
    public static final ItemDefinition<ItemBasic> MEDAL_CHAOTIC_INVERT = define("medal_chaotic_invert", new ItemBasic(1, true, false));
    public static final ItemDefinition<ItemExtendedMultiTool> MULTI_TOOL = define("expert_tools", new ItemExtendedMultiTool());
    public static final ItemDefinition<ItemExtendedArrow> ARROW_ITEM = define("fallen_star_arrow", new ItemExtendedArrow());
    public static final ItemDefinition<ItemExtendedFood> PIE_APPLE = define("pie_apple",
        new ItemExtendedFood(12, 0.3F, 32, ObjectList.of(ItemExtendedFood.speed(30, 2))));
    public static final ItemDefinition<ItemExtendedFood> PIE_CHOCOLATE = define("pie_chocolate",
        new ItemExtendedFood(12, 0.3F, 32, ObjectList.of(ItemExtendedFood.speed(600, 2))));
    public static final ItemDefinition<ItemExtendedFood> PIE_SHEPHERDS = define("pie_shepherds",
        new ItemExtendedFood(14, 5.0F / 7.0F, 40, ObjectList.of(
            ItemExtendedFood.regeneration(6000, 1), ItemExtendedFood.absorption(6000, 4, 0.5F), ItemExtendedFood.resistance(6000, 2))));
    public static final ItemDefinition<ItemExtendedFood> PIE_SWEET_BERRY_CHEESECAKE = define("pie_sweet_berry_cheesecake",
        new ItemExtendedFood(12, 0.3F, 32, ObjectList.of(ItemExtendedFood.strength(1200, 1))));
    public static BlockExtendedOre WILLOWALLOY_ORE;
    public static BlockExtendedOre INFINITY_ORE;
    public static BlockExtendedFacing POTATO_SERVER;
    public static BlockExtendedSubstrate WILLOWALLOY_SUBSTRATE;
    public static BlockExtendedSubstrate SERVER_TIER_1;
    private RegistryExtended() {
    }

    public static void registerBlocks() {
        WILLOWALLOY_ORE = RegistryBlocks.registerBlock(
            new BlockExtendedOre("willowalloy_ore", 30.0F, 2000.0F, 5, 3));
        INFINITY_ORE = RegistryBlocks.registerBlock(
            new BlockExtendedOre("infinity_ore", 75.0F, 50000.0F, 7, 3));
        POTATO_SERVER = RegistryBlocks.registerBlock(
            new BlockExtendedFacing("potato_server", 5.0F, 50.0F, 2, 0));
        WILLOWALLOY_SUBSTRATE = RegistryBlocks.registerBlock(
            new BlockExtendedSubstrate("willowalloy_substrate", 3.0F, 20.0F, 2));
        SERVER_TIER_1 = RegistryBlocks.registerBlock(
            new BlockExtendedSubstrate("server_tier_1", 5.0F, 20.0F, 3));
        SERVER_TIER_1.setLightLevel(5.0F / 15.0F);

        RegistryBlocks.prepareItemBlockRegister(WILLOWALLOY_ORE);
        RegistryBlocks.prepareItemBlockRegister(INFINITY_ORE);
        RegistryBlocks.prepareItemBlockRegister(WILLOWALLOY_SUBSTRATE);
        RegistryBlocks.prepareItemBlockRegister(new ItemBlockExtended(POTATO_SERVER,
            UUID.fromString("5e9d1d1b-157a-4493-b6a3-ab440095e8ee"), "Block modifier", 0.05D));
        RegistryBlocks.prepareItemBlockRegister(new ItemBlockExtended(SERVER_TIER_1,
            UUID.fromString("b6bde9af-07c2-40d1-a15f-71cf858447cd"), "Block modifier", -0.05D));
    }

    public static void registerItems() {
        EntityRegistry.registerModEntity(
            new ResourceLocation(
                Tags.MOD_ID, "extended_arrow"),
            EntityExtendedArrow.class,
            "extended_arrow", 64, NovaEngineeringCore.instance, 1, 1, true);

        EntityRegistry.registerModEntity(
            new ResourceLocation(
                Tags.MOD_ID, "mana_pool_output_item"),
            EntityManaPoolOutputItem.class,
            "mana_pool_output_item", 65, NovaEngineeringCore.instance, 1, 1, true);

    }

    public static void registerOreDict() {
        oreDict("blockMagma", Blocks.MAGMA);
        oreDict("oreWillowalloy", WILLOWALLOY_ORE);
        oreDict("oreInfinitySplinter", INFINITY_ORE);

        oreDict("ingotArk", INGOT_ARK.item());
        oreDict("ingotBlueAlloy", INGOT_BLUE_ALLOY.item());
        oreDict("ingotTerraAlloy", INGOT_TERRA_ALLOY.item());
        oreDict("ingotPsiAlloy", INGOT_PSI_ALLOY.item());
        oreDict("ingotModularium", INGOT_MODULARIUM.item());
        oreDict("ingotMachalloy", INGOT_MACHALLOY.item());
        oreDict("ingotWillowalloy", INGOT_WILLOWALLOY.item());
        oreDict("ingotFallenStarAlloy", INGOT_FALLEN_STAR_ALLOY.item());
        oreDict("circuitArk", CIRCUIT_ARK.item());
        oreDict("circuitExtreme", CIRCUIT_EXTREME.item());
        oreDict("gemCrystalRGP", GEM_CRYSTAL_RGP.item());
        oreDict("crystalLifeessence", CRYSTAL_LIFE_ESSENCE.item());
        oreDict("ingotAlloyT1", RegistryPackItems.UNIVERSALALLOYT1.item());
        oreDict("ingotAlloyT2", RegistryPackItems.UNIVERSALALLOYT2.item());
        oreDict("ingotAlloyT3", RegistryPackItems.UNIVERSALALLOYT3.item());
        oreDict("gemCrystalRed", RegistryPackItems.CRYSTALRED.item());
        oreDict("gemCrystalPurple", RegistryPackItems.CRYSTALPURPLE.item());
        oreDict("gemCrystalGreen", RegistryPackItems.CRYSTALGREEN.item());
        oreDict("programmingCircuit", RegistryPackItems.PROGRAMMING_CIRCUIT_0.item());
        oreDict("programmingCircuit", RegistryPackItems.PROGRAMMING_CIRCUIT_A.item());
        oreDict("programmingCircuit", RegistryPackItems.PROGRAMMING_CIRCUIT_B.item());
        oreDict("programmingCircuit", RegistryPackItems.PROGRAMMING_CIRCUIT_C.item());
        oreDict("programmingCircuit", RegistryPackItems.PROGRAMMING_CIRCUIT_D.item());
        oreDict("programmingCircuit", RegistryPackItems.PROGRAMMING_CIRCUIT_E.item());
        oreDict("programmingCircuit", RegistryPackItems.PROGRAMMING_CIRCUIT_F.item());
    }

    public static void registerSingularityOreDict() {
        final Item singularity = ModItems.singularity;
        for (int metadata = 0; metadata <= 15; metadata++) {
            OreDictionary.registerOre("singularity", new ItemStack(singularity, 1, metadata));
        }
        oreDict("singularity", EternalSingularityItem.instance);
        oreDict("singularityIron", singularity, 0);
        oreDict("singularityGold", singularity, 1);
        oreDict("singularityLapis", singularity, 2);
        oreDict("singularityRedstone", singularity, 3);
        oreDict("singularityQuartz", singularity, 4);
        oreDict("singularityCopper", singularity, 5);
        oreDict("singularityTin", singularity, 6);
        oreDict("singularityLead", singularity, 7);
        oreDict("singularitySilver", singularity, 8);
        oreDict("singularityNickel", singularity, 9);
        oreDict("singularityDiamond", singularity, 10);
        oreDict("singularityEmerald", singularity, 11);
        oreDict("singularityElectrumFlux", singularity, 12);
        oreDict("singularityPlatinum", singularity, 13);
        oreDict("singularityIridium", singularity, 14);
    }

    public static void registerMigratedRecipeOreDict() {
        oreDict("blockSkyStone", AEBlocks.SKY_STONE_BLOCK.asItem());
        oreDict("angel", BlockAngel.INSTANCE);
        oreDict("reBattery", RegistryPackItems.ENGINEERING_BATTERY_V1.item());
        registerBotaniaMaterials();
        for (ItemStack stack : OreDictionary.getOres("dustNetherQuartz")) {
            OreDictionary.registerOre("dustQuartz", stack);
        }
        if (Loader.isModLoaded("super_solar_panels")) {
            oreDict("plateDenseIridium", Item.getByNameOrId("super_solar_panels:crafting"), 41);
        }
    }

    private static void registerBotaniaMaterials() {
        var iridescence = RegistryPackItems.IRIDESCENCE.item();
        var universe = RegistryPackItems.UNIVERSE.item();
        var guilt = RegistryPackItems.GUILT.item();
        var petal = vazkii.botania.common.item.ModItems.petal;
        oreDict("petal", iridescence);
        oreDict("runeUniverseB", universe);
        oreDict("runeGuiltB", guilt);
        var colors = LibOreDict.PETAL;
        for (int color = 0; color < colors.length; color++) {
            oreDict(colors[color], iridescence);
            oreDict("petal", petal, color);
        }
        var runes = LibOreDict.RUNE;
        for (int rune = 0; rune < runes.length; rune++) oreDict(runes[rune], rune < 8 ? universe : guilt);
    }

    private static void oreDict(final String oreName, final Block block) {
        OreDictionary.registerOre(oreName, new ItemStack(block));
    }

    private static void oreDict(final String oreName, final Item item) {
        OreDictionary.registerOre(oreName, new ItemStack(item));
    }

    private static void oreDict(final String oreName, final Item item, final int metadata) {
        OreDictionary.registerOre(oreName, new ItemStack(item, 1, metadata));
    }

}
