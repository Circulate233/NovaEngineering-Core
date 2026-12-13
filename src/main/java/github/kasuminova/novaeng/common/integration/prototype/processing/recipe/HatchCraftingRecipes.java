package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import WayofTime.bloodmagic.core.RegistrarBloodMagicBlocks;
import WayofTime.bloodmagic.core.RegistrarBloodMagicItems;
import com.blakebr0.extendedcrafting.crafting.table.TableRecipeManager;
import com.blakebr0.extendedcrafting.item.ModItems;
import com.circulation.prototype_eng.api.storage.HatchMode;
import com.circulation.prototype_eng.api.storage.HatchTier;
import cpw.mods.ironchest.common.core.IronChestBlocks;
import crazypants.enderio.base.init.ModObject;
import crazypants.enderio.endergy.init.EndergyObject;
import crazypants.enderio.powertools.init.PowerToolObject;
import github.kasuminova.novaeng.common.integration.prototype.PackHatchItems;
import github.kasuminova.novaeng.common.integration.recipes.PackMachineItems;
import github.kasuminova.novaeng.common.registry.RegistryPackBlocks;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import jackyy.avaritiatweaks.tweaks.ModTweaks;
import mekanism.common.MekanismBlocks;
import mekanism.common.MekanismItems;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.crafting.CompoundIngredient;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.IngredientNBT;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.registries.IForgeRegistry;
import vazkii.botania.common.block.ModBlocks;

import static com.circulation.prototype_eng.api.storage.HatchMode.INPUT;
import static com.circulation.prototype_eng.api.storage.HatchMode.MIXED;
import static com.circulation.prototype_eng.api.storage.HatchMode.OUTPUT;
import static github.kasuminova.novaeng.common.integration.prototype.PackHatchItems.Family.ENERGY;
import static github.kasuminova.novaeng.common.integration.prototype.PackHatchItems.Family.MANA;
import static github.kasuminova.novaeng.common.integration.prototype.PackHatchItems.Family.RESOURCE;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.itemStack;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class HatchCraftingRecipes {
    private static final ObjectList<String> BLOOD_ORB_TIERS =
        ObjectList.of("weak", "apprentice", "magician", "master", "archmage", "transcendent");

    private HatchCraftingRecipes() {
    }

    @SubscribeEvent
    public static void register(RegistryEvent.Register<IRecipe> event) {
        var registry = event.getRegistry();
        var casing = new ItemStack(PackMachineItems.BLOCK_CASING);
        workbench(registry, PackMachineItems.BLOCK_CASING, 2, " M ", "MRM", " M ",
            'M', "ingotModularium", 'R', "blockRedstone");
        resourceWorkbench(registry, casing, true);
        resourceWorkbench(registry, casing, false);
        mixed(registry, RESOURCE, HatchTier.VALUES.length);
        workbench(registry, PackHatchItems.ME_INTERFACE, 1, "IO",
            'I', new ItemStack(PackHatchItems.ME_INPUT), 'O', new ItemStack(PackHatchItems.ME_OUTPUT));
        mana(registry, casing, 1, new ItemStack(ModBlocks.livingrock));
        mana(registry, casing, 2, "ingotManasteel");
        mana(registry, casing, 3, "ingotElvenElementium");
        mana(registry, casing, 4, "ingotTerrasteel");
        mixed(registry, MANA, 4);
        registerLifeEssence(registry);

        workbench(registry, ENERGY.item(INPUT, 1), 2, " B ", "CRC", " B ",
            'B', "battery", 'C', casing, 'R', "blockRedstone");
        workbench(registry, ENERGY.item(OUTPUT, 1), 2, " C ", "TRT", " C ",
            'C', casing, 'T', new ItemStack(MekanismItems.EnergyTablet), 'R', Blocks.REDSTONE_BLOCK);

        energyWorkbench(registry, casing, INPUT);
        energyWorkbench(registry, casing, OUTPUT);
        resourceTables(casing, INPUT);
        resourceTables(casing, OUTPUT);
        energyTables(casing, INPUT);
        energyTables(casing, OUTPUT);
        mixed(registry, ENERGY, 8);
    }

    private static void mixed(IForgeRegistry<IRecipe> registry, PackHatchItems.Family family, int tiers) {
        for (int tier = 1; tier <= tiers; tier++) {
            workbench(registry, family.item(MIXED, tier), 1, "IO",
                'I', new ItemStack(family.item(INPUT, tier)), 'O', new ItemStack(family.item(OUTPUT, tier)));
        }
    }

    private static void resourceWorkbench(IForgeRegistry<IRecipe> registry, ItemStack casing, boolean input) {
        var mode = input ? INPUT : OUTPUT;
        var chest = itemStack(IronChestBlocks.ironChestBlock, 7);
        if (input) {
            workbench(registry, RESOURCE.item(mode, 1), 2, " H ", "CWC",
                'H', Blocks.HOPPER, 'C', casing, 'W', chest);
        } else {
            workbench(registry, RESOURCE.item(mode, 1), 2, "CWC", " H ",
                'H', Blocks.HOPPER, 'C', casing, 'W', chest);
        }
        workbench(registry, RESOURCE.item(mode, 2), 1, "IHI", " C ",
            'I', "ingotIron", 'H', new ItemStack(RESOURCE.item(mode, 1)), 'C', "chest");
        workbench(registry, RESOURCE.item(mode, 3), 2, "GHG", " C ", "GHG",
            'G', Items.GOLD_INGOT, 'H', new ItemStack(RESOURCE.item(mode, 2)), 'C', Blocks.CHEST);
        workbench(registry, RESOURCE.item(mode, 4), 2, "DWD", "HCH", "DWD",
            'D', Items.DIAMOND, 'W', Blocks.CHEST, 'H', new ItemStack(RESOURCE.item(mode, 3)), 'C', casing);
        workbench(registry, RESOURCE.item(mode, 5), 2, "ACA", "HWH", "ACA",
            'A', new ItemStack(ModObject.itemAlloyEndergyIngot.getItem(), 1, 2), 'C', casing,
            'H', new ItemStack(RESOURCE.item(mode, 4)), 'W', Blocks.CHEST);
        var arkCasing = new ItemStack(RegistryPackBlocks.ARKMACHINEBLOCK);
        workbench(registry, RESOURCE.item(mode, 9), 1, "ACA", "PHP", "ACA",
            'A', arkCasing, 'C', "ingotArk", 'P', RegistryPackItems.INDUSTRIAL_CIRCUIT_V4.stack(), 'H', new ItemStack(RESOURCE.item(mode, 8)));
        workbench(registry, RESOURCE.item(mode, 10), 1, "ACA", "PHP", "ACA",
            'A', arkCasing, 'C', "ingotAlloyT3", 'P', RegistryPackItems.INDUSTRIAL_CIRCUIT_V5.stack(), 'H', new ItemStack(RESOURCE.item(mode, 9)));
    }

    private static void resourceTables(ItemStack casing, HatchMode mode) {
        table(RESOURCE.item(mode, 6), 4,
            "SECES",
            "E H E",
            "CHWHC",
            "E H E",
            "SECES",
            'S', "ingotStellarAlloy", 'E', new ItemStack(ModItems.itemMaterial, 1, 16), 'C', casing,
            'H', new ItemStack(RESOURCE.item(mode, 5)), 'W', "chest");
        table(RESOURCE.item(mode, 7), 4,
            "CDEMEDC",
            "D  H  D",
            "E  W  E",
            "MHWUWHM",
            "E  W  E",
            "D  H  D",
            "CDEMEDC",
            'C', casing, 'D', "ingotDraconiumAwakened", 'E', new ItemStack(ModItems.itemMaterial, 1, 17),
            'M', "ingotCrystalMatrix", 'U', new ItemStack(ModItems.itemMaterial, 1, 11),
            'H', new ItemStack(RESOURCE.item(mode, 6)), 'W', "chest");
        table(RESOURCE.item(mode, 8), 1,
            "XCFMNMFCX",
            "C  AVA  C",
            "T NU UN T",
            "B A   A B",
            "U N H N U",
            "B A   A B",
            "T NU UN T",
            "C  AVA  C",
            "XCFMNMFCX",
            'X', new ItemStack(RegistryPackBlocks.EXTREMEMACHINEBLOCK), 'C', casing,
            'F', "ingotFallenStarAlloy", 'M', "blockCrystalMatrix", 'N', "ingotCosmicNeutronium",
            'A', "ingotChaoticMetal", 'V', new ItemStack(ModItems.itemMaterial, 1, 18), 'T', "ingotTerraAlloy",
            'U', new ItemStack(ModItems.itemMaterial, 1, 12), 'B', "blockCosmicNeutronium", 'H', new ItemStack(RESOURCE.item(mode, 7)));
    }

    private static void mana(IForgeRegistry<IRecipe> registry, ItemStack casing, int tier, Object corner) {
        var pool = new ItemStack(ModBlocks.pool, 1, 3);
        workbench(registry, MANA.item(INPUT, tier), 1, "MPM", "CDC", "MPM",
            'M', corner, 'P', pool, 'C', casing, 'D', new ItemStack(vazkii.botania.common.item.ModItems.manaResource, 1, 2));
        workbench(registry, MANA.item(OUTPUT, tier), 1, "MPM", "CDC", "MPM",
            'M', corner, 'P', pool, 'C', casing, 'D', new ItemStack(vazkii.botania.common.item.ModItems.manaResource, 1, 1));
    }

    private static void registerLifeEssence(IForgeRegistry<IRecipe> registry) {
        var orbs = new ObjectArrayList<Ingredient>(BLOOD_ORB_TIERS.size());
        for (String tier : BLOOD_ORB_TIERS) {
            var orb = new ItemStack(RegistrarBloodMagicItems.BLOOD_ORB);
            var tag = new NBTTagCompound();
            tag.setString("orb", "bloodmagic:" + tier);
            orb.setTagCompound(tag);
            orbs.add(new IngredientNBT(orb) {
            });
        }
        workbench(registry, PackHatchItems.LIFE_ESSENCE, 1, "RTR", "SOS", "RDR",
            'R', new ItemStack(RegistrarBloodMagicBlocks.BLOOD_RUNE), 'T', new ItemStack(RegistrarBloodMagicBlocks.BLOOD_RUNE, 1, 10),
            'D', new ItemStack(RegistrarBloodMagicBlocks.BLOOD_RUNE, 1, 8), 'S', new ItemStack(RegistrarBloodMagicItems.SLATE, 1, 1),
            'O', new CompoundIngredient(orbs) {
            });
    }

    private static void energyWorkbench(IForgeRegistry<IRecipe> registry, ItemStack casing, HatchMode mode) {
        workbench(registry, ENERGY.item(mode, 2), 1, "IBI", " H ", "I I",
            'I', Items.IRON_INGOT, 'B', new ItemStack(ModObject.itemBasicCapacitor.getItem(), 1, 2), 'H', new ItemStack(ENERGY.item(mode, 1)));
        workbench(registry, ENERGY.item(mode, 3), 1, "GBG", " H ", "G G",
            'G', Items.GOLD_INGOT, 'B', new ItemStack(EndergyObject.itemCapacitorMelodic.getItem()), 'H', new ItemStack(ENERGY.item(mode, 2)));
        var stellar = new ItemStack(EndergyObject.itemCapacitorStellar.getItem());
        workbench(registry, ENERGY.item(mode, 4), 2, "DCD", "HSH", "DCD",
            'D', Items.DIAMOND, 'C', casing, 'H', new ItemStack(ENERGY.item(mode, 3)), 'S', stellar);
        workbench(registry, ENERGY.item(mode, 5), 1, "ESM", "CHC", "ESM",
            'E', new ItemStack(ModObject.itemAlloyEndergyIngot.getItem(), 1, 3), 'S', stellar,
            'M', "ingotMelodicAlloy", 'C', casing, 'H', new ItemStack(ENERGY.item(mode, 4)));
    }

    private static void energyTables(ItemStack casing, HatchMode mode) {
        table(ENERGY.item(mode, 6), 1,
            "SECES",
            "E   E",
            "CBHBC",
            "E   E",
            "SECES",
            'S', "ingotStellarAlloy", 'E', new ItemStack(ModItems.itemMaterial, 1, 16), 'C', casing,
            'B', new ItemStack(PowerToolObject.block_cap_bank.getItem(), 1, 3), 'H', new ItemStack(ENERGY.item(mode, 5)));

        var cube = new ItemStack(MekanismBlocks.BasicBlock2, 1, 3);
        var tag = new NBTTagCompound();
        tag.setInteger("tier", 0);
        cube.setTagCompound(tag);
        table(ENERGY.item(mode, 7), 1,
            "CDEMEDC",
            "D B B D",
            "EBUTUBE",
            "M  H  M",
            "EBUTUBE",
            "D B B D",
            "CDEMEDC",
            'C', casing, 'D', "ingotDraconiumAwakened", 'E', new ItemStack(ModItems.itemMaterial, 1, 17),
            'M', "ingotCrystalMatrix", 'B', new IngredientNBT(cube) {
            },
            'U', new ItemStack(ModItems.itemMaterial, 1, 11), 'T', "ingotAlloyT2", 'H', new ItemStack(ENERGY.item(mode, 6)));

        table(ENERGY.item(mode, 8), 2,
            "XAFMKMFAX",
            "A  TCT  A",
            "G KCHCK G",
            "N TCUCT N",
            "U KCVCK U",
            "N TCUCT N",
            "G KCHCK G",
            "A  TCT  A",
            "XAFMKMFAX",
            'X', new ItemStack(RegistryPackBlocks.EXTREMEMACHINEBLOCK), 'A', new ItemStack(RegistryPackBlocks.ARKMACHINEBLOCK),
            'F', "ingotFallenStarAlloy", 'M', "blockCrystalMatrix", 'K', "ingotArk", 'T', "ingotAlloyT2",
            'C', RegistryPackItems.CHARGING_CRYSTAL_BLOCK.stack(), 'G', "ingotTerraAlloy",
            'H', new ItemStack(ENERGY.item(mode, 7)), 'N', "blockCosmicNeutronium",
            'U', new ItemStack(ModItems.itemMaterial, 1, 12), 'V', itemStack(ModTweaks.enhancementCrystal, 0));
    }

    private static void workbench(IForgeRegistry<IRecipe> registry, Item output, int count, Object... ingredients) {
        var result = new ItemStack(output, count);
        var recipe = new ShapedOreRecipe(null, result, ingredients).setMirrored(false);
        registry.register(recipe.setRegistryName(id("hatches/" + output.getRegistryName().getPath())));
    }

    private static void table(Item output, int count, Object... ingredients) {
        var result = new ItemStack(output, count);
        TableRecipeManager.getInstance().addShaped(result, CraftingHelper.parseShaped(ingredients));
    }

}
