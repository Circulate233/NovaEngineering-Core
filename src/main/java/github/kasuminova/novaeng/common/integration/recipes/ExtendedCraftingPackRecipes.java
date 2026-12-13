package github.kasuminova.novaeng.common.integration.recipes;

import ae2.api.util.AEColor;
import ae2.core.definitions.AEItems;
import com.blakebr0.extendedcrafting.crafting.CombinationRecipeManager;
import com.blakebr0.extendedcrafting.crafting.table.TableRecipeManager;
import com.blakebr0.extendedcrafting.item.ModItems;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryPackBlocks;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import jackyy.avaritiatweaks.tweaks.ModTweaks;
import morph.avaritia.init.ModBlocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.NonNullList;
import net.minecraftforge.common.crafting.CraftingHelper;

import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.ingredient;
import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.soulVial;
import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.stack;

public final class ExtendedCraftingPackRecipes {
    private ExtendedCraftingPackRecipes() {
    }

    public static void register() {
        shaped(stack(PackMachineItems.PARALLEL_CONTROLLER_NORMAL, 0, 2),
            "ABCBA",
            "DEFED",
            "CDGDC",
            "DEFED",
            "ABCBA",
            'A', stack(PackMachineItems.BLOCK_CASING),
            'B', stack(AEItems.COLORED_LUMEN_PAINT_BALL.item(AEColor.LIGHT_BLUE)),
            'C', "itemIlluminatedPanel",
            'D', "circuitUltimate",
            'E', "plateElite",
            'F', "ingotTerrasteel",
            'G', "skullZombieController");

        shaped(stack(PackMachineItems.PARALLEL_CONTROLLER_REINFORCED, 0, 2),
            "ABCBA",
            "DEFED",
            "CDGDC",
            "DEFED",
            "ABCBA",
            'A', stack(PackMachineItems.BLOCK_CASING),
            'B', stack(AEItems.COLORED_LUMEN_PAINT_BALL.item(AEColor.LIGHT_GRAY)),
            'C', "itemIlluminatedPanel",
            'D', stack(RegistryPackItems.INDUSTRIAL_CIRCUIT_V2),
            'E', "plateEnergium",
            'F', "ingotValyrium",
            'G', "skullZombieFrankenstein");

        shaped(stack(PackMachineItems.PARALLEL_CONTROLLER_ELITE, 0, 1),
            "ABCBCBA",
            "DEFEFED",
            "GDHGHDG",
            "CFDIDFC",
            "GDHGHDG",
            "DEFEFED",
            "ABCBCBA",
            'A', stack(PackMachineItems.BLOCK_CASING),
            'B', stack(AEItems.COLORED_LUMEN_PAINT_BALL.item(AEColor.PURPLE)),
            'C', "itemIlluminatedPanel",
            'D', "circuitExtreme",
            'E', stack(ModItems.itemMaterial, 17),
            'F', "plateSentientMetal",
            'G', "ingotCrystalMatrix",
            'H', stack(ModItems.itemMaterial, 11),
            'I', stack(PackMachineItems.PARALLEL_CONTROLLER_REINFORCED));

        shaped(stack(PackMachineItems.PARALLEL_CONTROLLER_SUPER, 0, 2),
            "ABCDEDCBA",
            "B  FGF  B",
            "D EGHGE D",
            "C FGIGF C",
            "D EGJGE D",
            "C FGIGF C",
            "D EGHGE D",
            "B  FGF  B",
            "ABCDEDCBA",
            'A', stack(RegistryPackBlocks.EXTREMEMACHINEBLOCK),
            'B', stack(PackMachineItems.BLOCK_CASING),
            'C', stack(AEItems.COLORED_LUMEN_PAINT_BALL.item(AEColor.MAGENTA)),
            'D', "itemIlluminatedPanel",
            'E', "ingotNihilite",
            'F', "ingotChaoticMetal",
            'G', stack(RegistryPackItems.INFINITY_PROCESSOR),
            'H', stack(PackMachineItems.PARALLEL_CONTROLLER_ELITE),
            'I', stack(ModItems.itemMaterial, 12),
            'J', stack(ModTweaks.enhancementCrystal));

        shaped(stack(PackMachineItems.PARALLEL_CONTROLLER_ULTIMATE, 0, 2),
            "ABCDEDCBA",
            "B  FGF  B",
            "D EGHGE D",
            "H FGIGF H",
            "C EGJGE C",
            "H FGIGF H",
            "D EGHGE D",
            "B  FGF  B",
            "ABCDEDCBA",
            'A', stack(RegistryPackBlocks.ARKMACHINEBLOCK),
            'B', stack(RegistryPackBlocks.EXTREMEMACHINEBLOCK),
            'C', stack(AEItems.COLORED_LUMEN_PAINT_BALL.item(AEColor.CYAN)),
            'D', "itemIlluminatedPanel",
            'E', "ingotArk",
            'F', stack(RegistryPackItems.CHARGING_CRYSTAL_BLOCK),
            'G', "circuitArk",
            'H', stack(ModItems.itemMaterial, 13),
            'I', stack(PackMachineItems.PARALLEL_CONTROLLER_SUPER),
            'J', "gemCrystalRGP");

        shapeless(stack(RegistryPackItems.SOUL_CORE),
            soulVial("minecraft:wither_skeleton"), soulVial("minecraft:stray"),
            soulVial("minecraft:husk"), soulVial("minecraft:zombie_villager"),
            soulVial("minecraft:evocation_illager"), soulVial("minecraft:vindication_illager"),
            soulVial("minecraft:creeper"), soulVial("minecraft:skeleton"),
            soulVial("minecraft:zombie"), soulVial("minecraft:slime"), soulVial("minecraft:ghast"),
            soulVial("minecraft:zombie_pigman"), soulVial("minecraft:enderman"),
            soulVial("minecraft:cave_spider"), soulVial("minecraft:silverfish"),
            soulVial("minecraft:blaze"), soulVial("minecraft:magma_cube"), soulVial("minecraft:witch"),
            soulVial("minecraft:endermite"), soulVial("minecraft:guardian"),
            soulVial("minecraft:shulker"), soulVial("minecraft:pig"), soulVial("minecraft:sheep"),
            soulVial("minecraft:cow"), soulVial("minecraft:chicken"), soulVial("minecraft:squid"),
            soulVial("minecraft:wolf"), soulVial("minecraft:mooshroom"), soulVial("minecraft:snowman"),
            soulVial("minecraft:ocelot"), soulVial("minecraft:villager_golem"),
            soulVial("minecraft:rabbit"), soulVial("minecraft:polar_bear"),
            soulVial("minecraft:parrot"), soulVial("minecraft:villager"),
            soulVial("thermalfoundation:blizz"), soulVial("thermalfoundation:blitz"),
            soulVial("thermalfoundation:basalz"), soulVial("tconstruct:blueslime"),
            soulVial("mekanism:babyskeleton"), stack(RegistryPackItems.FIELD_GENERATOR_V1),
            stack(RegistryPackItems.FIELD_GENERATOR_V1), stack(RegistryPackItems.FIELD_GENERATOR_V1),
            stack(RegistryPackItems.FIELD_GENERATOR_V1), stack(ModBlocks.resource, 1));

        shaped(stack(RegistryPackItems.UNIVERSALALLOYT1, 0, 2),
            "     ",
            "ABABA",
            "CDEFG",
            "AHAHA",
            "     ",
            'A', "ingotCrystallineAlloy",
            'B', "ingotManasteel",
            'C', "ingotIron",
            'D', "ingotGold",
            'E', "ingotCopper",
            'F', "ingotTin",
            'G', "ingotOsmium",
            'H', "ingotDraconium");

        shaped(stack(RegistryExtended.ARROW_ITEM, 0, 32),
            "       ",
            "    AB ",
            "    CA ",
            "   C   ",
            " DC    ",
            "  D    ",
            "       ",
            'A', "ingotTerraAlloy",
            'B', "ingotFallenStarAlloy",
            'C', "itemInfinityRod",
            'D', stack(com.meteor.extrabotany.common.item.ModItems.jingweifeather));

        combination(stack(RegistryPackItems.UNIVERSALALLOYT2), 5_000_000L, 50_000, stack(RegistryExtended.INGOT_BLUE_ALLOY),
            "ingotAlloyT1", "ingotAlloyT1", "ingotAlloyT1", "ingotAlloyT1", "ingotSignalum",
            "ingotLumium", "ingotEnderium", "ingotWillowalloy", "ingotPsiAlloy", "ingotNetherite",
            "ingotStellarAlloy", "ingotUUMatter", "ingotEnergium");

        combination(stack(RegistryPackItems.UNIVERSALALLOYT3), 50_000_000L, 500_000, stack(RegistryPackItems.UNIVERSALALLOYT2),
            stack(RegistryPackItems.UNIVERSALALLOYT2), stack(RegistryPackItems.UNIVERSALALLOYT2),
            stack(RegistryPackItems.UNIVERSALALLOYT2), stack(RegistryPackItems.UNIVERSALALLOYT2), "ingotArk",
            "ingotUltimate", "ingotAdamant");
    }

    private static void shaped(ItemStack result, Object... definition) {
        var shape = CraftingHelper.parseShaped(definition);
        shape.mirrored = false;
        TableRecipeManager.getInstance().addShaped(result, shape);
    }

    private static void shapeless(ItemStack result, Object... inputs) {
        TableRecipeManager.getInstance().addShapeless(result, ingredients(inputs));
    }

    private static void combination(ItemStack result, long energy, int rate, ItemStack center, Object... inputs) {
        CombinationRecipeManager.getInstance().addRecipe(result, energy, rate, ingredient(center), ingredients(inputs));
    }

    private static NonNullList<Ingredient> ingredients(Object[] inputs) {
        var ingredients = NonNullList.<Ingredient>create();
        for (var input : inputs) ingredients.add(ingredient(input));
        return ingredients;
    }
}
