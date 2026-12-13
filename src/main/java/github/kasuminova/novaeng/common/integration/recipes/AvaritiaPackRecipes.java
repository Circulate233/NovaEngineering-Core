package github.kasuminova.novaeng.common.integration.recipes;

import ae2.core.definitions.AEBlocks;
import cofh.thermalfoundation.init.TFBlocks;
import com.brandon3055.draconicevolution.DEFeatures;
import crazypants.enderio.base.init.ModObject;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectList;
import mekanism.common.MekanismItems;
import morph.avaritia.init.ModBlocks;
import morph.avaritia.recipe.AvaritiaRecipeManager;
import morph.avaritia.recipe.compressor.CompressorRecipe;
import morph.avaritia.recipe.extreme.ExtremeShapedRecipe;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.fml.common.Loader;
import slimeknights.tconstruct.shared.TinkerCommons;
import vazkii.botania.common.item.ModItems;

import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.ingredient;
import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.stack;

public final class AvaritiaPackRecipes {
    private AvaritiaPackRecipes() {
    }

    public static void register() {
        shaped(stack(RegistryPackItems.RAINBOW_CORE),
            "         ",
            "         ",
            "   ABC   ",
            "  DEFEG  ",
            "  HIJKL  ",
            "  MENEO  ",
            "   PQR   ",
            "         ",
            "         ",
            'A', stack(Items.DYE, 10),
            'B', stack(Items.DYE, 9),
            'C', stack(Items.DYE, 8),
            'D', stack(Items.DYE, 11),
            'E', stack(RegistryPackItems.FIELD_GENERATOR_V1),
            'F', stack(Items.DYE, 6),
            'G', stack(Items.DYE, 7),
            'H', stack(Items.DYE, 12),
            'I', stack(Items.DYE, 2),
            'J', stack(ModBlocks.resource, 1),
            'K', stack(Items.DYE, 1),
            'L', stack(ModObject.itemMaterial.getItem(), 49),
            'M', stack(Items.DYE, 13),
            'N', stack(Items.DYE, 5),
            'O', stack(Items.DYE, 4),
            'P', stack(Items.DYE, 14),
            'Q', stack(Items.DYE, 0),
            'R', stack(Items.DYE, 15));
        shaped(stack(RegistryPackItems.MANA_CORE),
            "         ",
            "    A    ",
            "  ABCDA  ",
            "  EFGFH  ",
            " AIJKLMA ",
            "  NFOFP  ",
            "  AQRSA  ",
            "    A    ",
            "         ",
            'A', stack(RegistryPackItems.MANA_CRYSTAL_3),
            'B', stack(ModItems.rune, 11),
            'C', stack(ModItems.rune, 0),
            'D', stack(ModItems.rune, 1),
            'E', stack(ModItems.rune, 10),
            'F', stack(RegistryPackItems.FIELD_GENERATOR_V1),
            'G', stack(ModItems.rune, 13),
            'H', stack(ModItems.rune, 2),
            'I', stack(ModItems.rune, 9),
            'J', stack(ModItems.rune, 12),
            'K', stack(ModBlocks.resource, 1),
            'L', stack(ModItems.rune, 15),
            'M', stack(ModItems.rune, 3),
            'N', stack(ModItems.rune, 8),
            'O', stack(ModItems.rune, 14),
            'P', stack(ModItems.rune, 4),
            'Q', stack(ModItems.rune, 7),
            'R', stack(ModItems.rune, 6),
            'S', stack(ModItems.rune, 5));
        shaped(stack(RegistryPackItems.ELEMENT_CORE),
            "         ",
            "  ABCDE  ",
            " FG H IJ ",
            " K LML N ",
            " OPQRSTU ",
            " V LWL X ",
            " YZ a bc ",
            "  defgh  ",
            "         ",
            'A', stack(ModObject.blockAlloy.getItem(), 4),
            'B', stack(vazkii.botania.common.block.ModBlocks.storage, 0),
            'C', stack(vazkii.botania.common.block.ModBlocks.storage, 1),
            'D', stack(vazkii.botania.common.block.ModBlocks.storage, 2),
            'E', stack(vazkii.botania.common.block.ModBlocks.storage, 3),
            'F', stack(ModObject.blockAlloy.getItem(), 1),
            'G', stack(TFBlocks.blockStorageAlloy, 1),
            'H', stack(com.meteor.extrabotany.common.block.ModBlocks.orichalcosblock),
            'I', stack(TFBlocks.blockStorageAlloy, 5),
            'J', stack(ModObject.blockAlloyEndergy.getItem(), 0),
            'K', stack(ModObject.blockAlloy.getItem(), 5),
            'L', stack(RegistryPackItems.FIELD_GENERATOR_V1),
            'M', stack(vazkii.botania.common.block.ModBlocks.storage, 4),
            'N', stack(ModObject.blockAlloyEndergy.getItem(), 1),
            'O', stack(TinkerCommons.blockMetal, 0),
            'P', stack(TFBlocks.blockStorageAlloy, 4),
            'Q', stack(ModBlocks.resource, 0),
            'R', stack(ModBlocks.resource, 1),
            'S', stack(ModBlocks.resource, 2),
            'T', stack(TFBlocks.blockStorageAlloy, 7),
            'U', stack(TinkerCommons.blockMetal, 1),
            'V', stack(ModObject.blockAlloy.getItem(), 2),
            'W', stack(TFBlocks.blockStorageAlloy, 2),
            'X', stack(ModObject.blockAlloyEndergy.getItem(), 2),
            'Y', stack(ModObject.blockAlloyEndergy.getItem(), 3),
            'Z', stack(TinkerCommons.blockMetal, 2),
            'a', stack(TinkerCommons.blockMetal, 3),
            'b', stack(DEFeatures.draconiumBlock, 0),
            'c', stack(ModObject.blockAlloyEndergy.getItem(), 5),
            'd', stack(ModObject.blockAlloy.getItem(), 3),
            'e', stack(ModObject.blockAlloy.getItem(), 0),
            'f', stack(TinkerCommons.blockMetal, 5),
            'g', stack(ModObject.blockAlloyEndergy.getItem(), 6),
            'h', stack(TFBlocks.blockStorageAlloy, 6));
        shaped(stack(RegistryPackItems.ECLIPSE_CORE),
            "         ",
            "   AAA   ",
            "  B C B  ",
            " D E E F ",
            " DC G CF ",
            " D E E F ",
            "  B C B  ",
            "   HHH   ",
            "         ",
            'A', stack(Items.SKULL, 0),
            'B', stack(ModObject.blockEndermanSkull.getItem(), 0),
            'C', stack(ModItems.gaiaHead),
            'D', stack(Items.SKULL, 2),
            'E', stack(RegistryPackItems.FIELD_GENERATOR_V1),
            'F', stack(Items.SKULL, 4),
            'G', stack(ModBlocks.resource, 1),
            'H', stack(Items.SKULL, 1));
        shaped(stack(RegistryPackItems.FORGOTTEN_CORE),
            "         ",
            "         ",
            "   ABA   ",
            "  AC CA  ",
            "  B D B  ",
            "  AC CA  ",
            "   ABA   ",
            "         ",
            "         ",
            'A', stack(RegistryPackItems.FIELD_GENERATOR_V1),
            'B', stack(ModBlocks.resource, 1),
            'C', stack(RegistryPackItems.RAINBOW_CORE),
            'D', stack(RegistryPackItems.SOUL_CORE));
        if (Loader.isModLoaded("super_solar_panels")) {
            shaped(stack(RegistryPackItems.SUPERLUMINAL_CORE),
                "    A    ",
                " B  C  D ",
                "  B E D  ",
                "   FGF   ",
                "ACHIJIHCA",
                "   FGF   ",
                "  K E L  ",
                " K  C  L ",
                "    A    ",
                'A', stack(ModBlocks.resource, 1),
                'B', stack(RegistryPackItems.MANA_CORE),
                'C', stack(MekanismItems.AntimatterPellet),
                'D', stack(RegistryPackItems.ELEMENT_CORE),
                'E', stack(RegistryPackItems.RAINBOW_CORE),
                'F', stack(RegistryPackItems.FIELD_GENERATOR_V4),
                'G', stack(RegistryPackItems.CHAOS_RADIATION_CORE),
                'H', stack("super_solar_panels:crafting", 25),
                'I', stack(RegistryPackItems.WORLD_ENERGY_CORE),
                'J', stack(RegistryPackItems.FORGOTTEN_CORE),
                'K', stack(RegistryPackItems.ECLIPSE_CORE),
                'L', stack(RegistryPackItems.SOUL_CORE));
        }
        shaped(stack(RegistryPackItems.INFINITY_UNDYING_TOTEM),
            "   AAA   ",
            "  ABBBA  ",
            "  ACBCA  ",
            "DEEFBFEED",
            " EEBGBEE ",
            "  ABBBA  ",
            " EAAAAAEE",
            "DEEHHHEED",
            " D  H  D ",
            'A', stack(morph.avaritia.init.ModItems.resource, 4),
            'B', stack(morph.avaritia.init.ModItems.resource, 6),
            'C', stack(Items.TOTEM_OF_UNDYING),
            'D', stack(RegistryExtended.INGOT_ARK),
            'E', stack(morph.avaritia.init.ModItems.resource, 1),
            'F', stack(RegistryPackItems.UNIVERSALALLOYT3),
            'G', stack(RegistryPackItems.LIFE_REGENERATION_CORE),
            'H', stack(morph.avaritia.init.ModItems.resource, 5));

        var id = new ResourceLocation(Tags.MOD_ID, "compressor/yunshi");
        var input = stack(AEBlocks.SKY_STONE_BLOCK.asItem());
        var recipe = new CompressorRecipe(stack(RegistryPackItems.YUNSHI), -250, false, ObjectList.of(ingredient(input)));
        AvaritiaRecipeManager.COMPRESSOR_RECIPES.put(id, recipe.setRegistryName(id));
    }

    private static void shaped(ItemStack result, Object... definition) {
        var shape = CraftingHelper.parseShaped(definition);
        shape.mirrored = false;
        var recipe = new ExtremeShapedRecipe(result, shape);
        var id = new ResourceLocation(Tags.MOD_ID, "extreme/" + result.getItem().getRegistryName().getPath());
        AvaritiaRecipeManager.EXTREME_RECIPES.put(id, recipe.setRegistryName(id));
    }
}
