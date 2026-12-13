package github.kasuminova.novaeng.common.integration.recipes;

import ae2.api.util.AEColor;
import ae2.core.definitions.AEBlocks;
import ae2.core.definitions.AEItems;
import ae2.core.definitions.AEParts;
import blusunrize.immersiveengineering.common.IEContent;
import cofh.thermalfoundation.init.TFBlocks;
import cofh.thermalfoundation.init.TFItems;
import com.brandon3055.draconicevolution.DEFeatures;
import com.chocohead.gravisuite.GS_Items;
import com.circulation.circulation_networks.registry.CFNItems;
import com.codetaylor.mc.artisanworktables.api.internal.recipe.ArtisanIngredient;
import com.codetaylor.mc.artisanworktables.api.internal.recipe.ArtisanItemStack;
import com.codetaylor.mc.artisanworktables.api.internal.recipe.IArtisanIngredient;
import com.codetaylor.mc.artisanworktables.api.internal.recipe.IArtisanItemStack;
import com.codetaylor.mc.artisanworktables.api.internal.recipe.RecipeBuilderException;
import com.codetaylor.mc.artisanworktables.api.recipe.RecipeBuilder;
import com.codetaylor.mc.artisanworktables.modules.worktables.recipe.IRecipeBuilderAction;
import com.codetaylor.mc.artisanworktables.modules.worktables.recipe.RecipeBuilderInternal;
import com.meteor.extrabotany.common.item.ModItems;
import crazypants.enderio.base.init.ModObject;
import github.kasuminova.novaeng.NovaEngineeringCore;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryNetworkItems;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import ic2.core.block.TeBlockRegistry;
import ic2.core.ref.BlockName;
import ic2.core.ref.ItemName;
import mekanism.common.MekanismBlocks;
import mekanism.common.MekanismItems;
import nc.init.NCBlocks;
import net.foxmcloud.draconicadditions.DAFeatures;
import net.lrsoft.mets.block.MetsBlockWithTileEntity;
import net.lrsoft.mets.item.crafting.ItemCraftingManager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.Loader;
import vazkii.botania.common.block.ModBlocks;

import javax.annotation.Nullable;

import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.ingredient;
import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.stack;

public final class ArtisanPackRecipes {
    private static final IRecipeBuilderAction.ILogger LOGGER = new IRecipeBuilderAction.ILogger() {
        @Override
        public void logError(String message) {
            NovaEngineeringCore.log.error(message);
        }

        @Override
        public void logError(String message, Throwable error) {
            NovaEngineeringCore.log.error(message, error);
        }

        @Override
        public void logWarning(String message) {
            NovaEngineeringCore.log.warn(message);
        }
    };

    private ArtisanPackRecipes() {
    }

    public static void register() {
        if (Loader.isModLoaded("super_solar_panels")) {
            shaped("mage", "bot_crafter_controller", stack(PackMachineItems.BOT_CRAFTER_CONTROLLER),
                new Object[]{stack(PackMachineItems.BLOCK_CASING), stack(RegistryPackItems.INDUSTRIAL_CIRCUIT_V1, 0, 12), stack(ModBlocks.pool)}, null,
                new Tool[]{new Tool("artisansGrimoire", 100), new Tool("artisansQuill", 50), new Tool("artisansSpanner", 20)},
                "ABBBA",
                "CDEDC",
                "AFGFA",
                "HIEIH",
                "BBBBB",
                'A', stack(BlockName.resource.getInstance(), 12),
                'B', stack(ModBlocks.livingrock),
                'C', "circuitElite",
                'D', stack(ModItems.hammerultimate),
                'E', stack(RegistryPackItems.FIELD_GENERATOR_V1),
                'F', stack(ModBlocks.livingwood),
                'G', stack(ModItems.material, 1),
                'H', stack("super_solar_panels:crafting", 15),
                'I', stack(morph.avaritia.init.ModItems.resource, 1));
        }

        shaped("designer", "mach_crafter_controller", stack(PackMachineItems.MACH_CRAFTER_CONTROLLER),
            null, null,
            new Tool[]{new Tool("artisansPencil", 15), new Tool("artisansTSquare", 15), new Tool("artisansSpanner", 10)},
            "A   A",
            "AB BA",
            "AC CA",
            "DDEDD",
            "FBFBF",
            'A', stack(Blocks.QUARTZ_BLOCK, 2),
            'B', "circuitBasic",
            'C', "workbench",
            'D', "ingotSteel",
            'E', "circuitAdvanced",
            'F', stack(Blocks.IRON_BLOCK));

        shaped("designer", "cosmic_ray_receiver_controller", stack(PackMachineItems.COSMIC_RAY_RECEIVER_CONTROLLER),
            null, null,
            new Tool[]{new Tool("artisansPencil", 25), new Tool("artisansTSquare", 25), new Tool("artisansSpanner", 15)},
            "AABAA",
            " C C ",
            " C C ",
            " DED ",
            "DFGFD",
            'A', stack(vazkii.psi.common.block.base.ModBlocks.psiDecorative, 4),
            'B', stack(RegistryPackItems.SENSOR_V1),
            'C', stack(ModObject.blockAlloy.getItem(), 9),
            'D', stack(vazkii.psi.common.block.base.ModBlocks.psiDecorative, 1),
            'E', "circuitElite",
            'F', stack(RegistryPackItems.INDUSTRIAL_CIRCUIT_V1),
            'G', stack(MekanismBlocks.BasicBlock));

        shaped("designer", "energy_releaser_controller", stack(PackMachineItems.ENERGY_RELEASER_CONTROLLER),
            null, null,
            new Tool[]{new Tool("artisansPencil", 50), new Tool("artisansTSquare", 35), new Tool("artisansSpanner", 20)},
            " ABA ",
            " CDC ",
            " ABA ",
            "EFGFE",
            'A', stack(TFItems.itemMaterial, 1025),
            'B', stack(RegistryPackItems.FIELD_GENERATOR_V1),
            'C', TeBlockRegistry.get(MetsBlockWithTileEntity.loc)
                                .getItemStack(MetsBlockWithTileEntity.transformer_iv),
            'D', stack(RegistryPackItems.ENERGIZED_FUEL_V1),
            'E', stack(TFBlocks.blockStorageAlloy, 5),
            'F', stack(TFBlocks.blockStorageAlloy, 6),
            'G', stack(TFBlocks.blockStorageAlloy, 7));

        if (Loader.isModLoaded("super_solar_panels")) {
            shaped("designer", "advanced_energy_releaser_controller", stack(PackMachineItems.ADVANCED_ENERGY_RELEASER_CONTROLLER),
                null, null,
                new Tool[]{new Tool("artisansPencil", 150), new Tool("artisansTSquare", 85), new Tool("artisansSpanner", 75)},
                " ABA ",
                " CDC ",
                " AEA ",
                "AFGFA",
                'A', stack(RegistryPackItems.INDUSTRIAL_CIRCUIT_V2),
                'B', stack("super_solar_panels:crafting", 10),
                'C', stack(morph.avaritia.init.ModBlocks.resource),
                'D', stack(PackMachineItems.ENERGY_RELEASER_CONTROLLER),
                'E', stack(morph.avaritia.init.ModBlocks.resource, 2),
                'F', stack(RegistryPackItems.ENERGIZED_FUEL_V1),
                'G', stack(ModItems.material, 1));

            shaped("engineer", "world_energy_core", stack(RegistryPackItems.WORLD_ENERGY_CORE),
                null, null,
                new Tool[]{new Tool("artisansSpanner", 1000)},
                " ABA ",
                "CDEDC",
                "FGHGF",
                "IDJDI",
                " KBK ",
                'A', stack(DEFeatures.chaoticCore),
                'B', TeBlockRegistry.get(MetsBlockWithTileEntity.loc)
                                    .getItemStack(MetsBlockWithTileEntity.transformer_luv),
                'C', "gemCrystalPurple",
                'D', stack(RegistryPackItems.FIELD_GENERATOR_V1),
                'E', stack(morph.avaritia.init.ModBlocks.resource, 1),
                'F', stack(com.meteor.extrabotany.common.block.ModBlocks.orichalcosblock),
                'G', stack(NCBlocks.lithium_ion_battery_elite),
                'H', stack("avaritiaio:infinitecapacitor"),
                'I', "gemCrystalRed",
                'J', stack("super_solar_panels:crafting", 34),
                'K', stack(GS_Items.CRAFTING.getInstance(), 2));
        }

        shaped("engineer", "chaos_radiation_core", stack(RegistryPackItems.CHAOS_RADIATION_CORE),
            null, null,
            new Tool[]{new Tool("artisansSpanner", 900)},
            " ABC ",
            "DABCE",
            "DFGFE",
            "DABCE",
            " ABC ",
            'A', stack(NCBlocks.fertile_isotope, 6),
            'B', stack(NCBlocks.fertile_isotope),
            'C', stack(NCBlocks.fertile_isotope, 3),
            'D', stack(NCBlocks.fertile_isotope, 2),
            'E', stack(NCBlocks.fertile_isotope, 1),
            'F', stack(DAFeatures.chaoticEnergyCore),
            'G', stack(DEFeatures.chaoticCore));

        shaped("engineer", "pure_crystal_synthesis_instrument_controller", stack(PackMachineItems.PURE_CRYSTAL_SYNTHESIS_INSTRUMENT_CONTROLLER),
            new Object[]{stack(PackMachineItems.BLOCK_CASING)}, null,
            new Tool[]{new Tool("artisansSpanner", 35), new Tool("artisansPencil", 45), new Tool("artisansTSquare", 30)},
            " ABA ",
            "ACDEA",
            "BDFDB",
            "AGDHA",
            " ABA ",
            'A', stack(RegistryPackItems.INDUSTRIAL_CIRCUIT_V1),
            'B', stack(AEBlocks.SMOOTH_SKY_STONE_BLOCK.asItem()),
            'C', stack(Blocks.LAPIS_BLOCK),
            'D', stack(RegistryPackItems.INDUSTRIAL_CIRCUIT_V2),
            'E', stack(Blocks.EMERALD_BLOCK),
            'F', stack(RegistryPackItems.FIELD_GENERATOR_V1),
            'G', stack(Blocks.REDSTONE_BLOCK),
            'H', stack(Blocks.GOLD_BLOCK));

        shaped("engineer", "purpur_furance_controller", stack(PackMachineItems.PURPUR_FURANCE_CONTROLLER),
            new Object[]{stack(PackMachineItems.BLOCK_CASING)}, null,
            new Tool[]{new Tool("artisansSpanner", 10), new Tool("artisansPencil", 15), new Tool("artisansTSquare", 10)},
            "AABAA",
            "C D C",
            " CBC ",
            "C D C",
            "AABAA",
            'A', stack(Blocks.END_BRICKS),
            'B', stack(Blocks.FURNACE),
            'C', stack(Blocks.PURPUR_BLOCK),
            'D', stack(Items.IRON_INGOT));

        shaped("blacksmith", "expert_tools", expertTools(),
            null, null,
            new Tool[]{new Tool("artisansHammer", 500)},
            "   AA",
            "  AAA",
            "BAAA ",
            " CA  ",
            "B B  ",
            'A', "ingotBlueAlloy",
            'B', "ingotPsiAlloy",
            'C', "ingotTerraAlloy");

        shaped("engineer", "hypernet_cpu_t1", stack(RegistryNetworkItems.HYPERNET_CPU_T1),
            null, FluidRegistry.getFluidStack("redstone", 1000),
            new Tool[]{new Tool("artisansSolderer", 20)},
            "AB BA",
            "CDEDC",
            " EDE ",
            "CDEDC",
            "AB BA",
            'A', stack(MekanismItems.ControlCircuit, 1),
            'B', stack(AEItems.SILICON_PRINT.asItem()),
            'C', stack(IEContent.itemMaterial, 26),
            'D', stack("moreplates:empowered_palis_plate"),
            'E', stack(AEItems.CALCULATION_PROCESSOR_PRINT.asItem()));

        shaped("engineer", "hypernet_ram_t1", stack(RegistryNetworkItems.HYPERNET_RAM_T1),
            new Object[]{new CountedOre("dustGold", 6)}, null,
            new Tool[]{new Tool("artisansSolderer", 20)},
            "ABA",
            "CDC",
            "EDE",
            "CDC",
            "ABA",
            'A', "platePalisEmpowered",
            'B', "circuitAdvanced",
            'C', stack(AEItems.LOGIC_PROCESSOR_PRINT.asItem()),
            'D', stack(AEItems.SILICON_PRINT.asItem()),
            'E', "electronTube");

        shaped("engineer", "data_processor_t1_controller", stack(PackMachineItems.DATA_PROCESSOR_T1_CONTROLLER),
            null, null,
            new Tool[]{new Tool("artisansSpanner", 30), new Tool("artisansSolderer", 50)},
            "ABCBA",
            "DEFED",
            "BGHGB",
            "DEFED",
            "ABCBA",
            'A', "plateCopper",
            'B', "plateSteel",
            'C', stack(CFNItems.sourceflowCrystal),
            'D', stack(ItemName.component_heat_vent.getInstance()),
            'E', stack(RegistryNetworkItems.HYPERNET_RAM_T1),
            'F', "circuitAdvanced",
            'G', stack(RegistryNetworkItems.HYPERNET_CPU_T1),
            'H', stack(PackMachineItems.BLOCK_CASING));

        shaped("engineer", "computation_center_t1_controller", stack(PackMachineItems.COMPUTATION_CENTER_T1_CONTROLLER),
            null, null,
            new Tool[]{new Tool("artisansSpanner", 35), new Tool("artisansSolderer", 65)},
            "A A A",
            "BBBBB",
            "CDCDC",
            "EFEFE",
            "GDGDG",
            'A', stack(CFNItems.sourceflowCrystal),
            'B', "plateSteel",
            'C', stack(RegistryNetworkItems.HYPERNET_CPU_T1),
            'D', stack(ItemName.component_heat_vent.getInstance()),
            'E', stack(AEParts.SMART_CABLE.item(AEColor.TRANSPARENT)),
            'F', stack(PackMachineItems.BLOCK_CASING),
            'G', "circuitAdvanced");

        shaped("engineer", "research_station_t1_controller", stack(PackMachineItems.RESEARCH_STATION_T1_CONTROLLER),
            null, null,
            new Tool[]{new Tool("artisansSpanner", 30), new Tool("artisansSolderer", 50)},
            "ABBBA",
            "CDEDC",
            "FGHGF",
            "CDHDC",
            "BIIIB",
            'A', stack(CFNItems.sourceflowCrystal),
            'B', "plateSteel",
            'C', "plateCopper",
            'D', stack(RegistryNetworkItems.HYPERNET_RAM_T1),
            'E', stack(PackMachineItems.BLOCK_CASING),
            'F', stack(ItemName.component_heat_vent.getInstance()),
            'G', stack(RegistryNetworkItems.HYPERNET_CPU_T1),
            'H', stack(ItemCraftingManager.lens),
            'I', "dustSkyStone");

        shaped("engineer", "database_t1_controller", stack(PackMachineItems.DATABASE_T1_CONTROLLER),
            null, null,
            new Tool[]{new Tool("artisansSpanner", 30), new Tool("artisansSolderer", 50)},
            "ABABA",
            "BCDCB",
            "EFGFE",
            "BCDCB",
            "BBBBB",
            'A', stack(CFNItems.sourceflowCrystal),
            'B', "plateSteel",
            'C', stack(AEItems.CELL_COMPONENT_16K.asItem()),
            'D', stack(RegistryNetworkItems.HYPERNET_RAM_T1),
            'E', "plateCopper",
            'F', stack(ItemName.component_heat_vent.getInstance()),
            'G', stack(RegistryNetworkItems.HYPERNET_CPU_T1));
    }

    private static ItemStack expertTools() {
        var tools = stack(RegistryExtended.MULTI_TOOL);
        tools.addEnchantment(Enchantments.FORTUNE, 7);
        tools.addEnchantment(Enchantments.UNBREAKING, 5);
        return tools;
    }

    private static void shaped(String table, String name, ItemStack result, @Nullable Object[] secondary,
                               @Nullable FluidStack fluid, Tool[] tools, Object... definition) {
        shaped(table, name, result, secondary, fluid, tools, Extra.NONE, definition);
    }

    static void shaped(String table, String name, ItemStack result, @Nullable Object[] secondary,
                       @Nullable FluidStack fluid, Tool[] tools, Extra[] extras, Object... definition) {
        var shape = CraftingHelper.parseShaped(definition);
        var matrix = new IArtisanIngredient[shape.height][shape.width];
        for (int y = 0; y < shape.height; y++) {
            for (int x = 0; x < shape.width; x++) {
                var part = shape.input.get(y * shape.width + x);
                matrix[y][x] = part == Ingredient.EMPTY ? ArtisanIngredient.EMPTY : ArtisanIngredient.from(part);
            }
        }
        register(table, name, result, secondary, fluid, tools, extras, matrix, null);
    }

    static void shapeless(String table, String name, ItemStack result, Tool[] tools, Extra[] extras, Object... definition) {
        var ingredients = new IArtisanIngredient[definition.length];
        for (int i = 0; i < ingredients.length; i++) ingredients[i] = artisan(definition[i]);
        register(table, name, result, null, null, tools, extras, null, ingredients);
    }

    private static void register(String table, String name, ItemStack result, @Nullable Object[] secondary,
                                 @Nullable FluidStack fluid, Tool[] tools, Extra[] extras,
                                 @Nullable IArtisanIngredient[][] matrix, @Nullable IArtisanIngredient[] ingredients) {
        try {
            var builder = (RecipeBuilderInternal) RecipeBuilder.get(table);
            builder.setName("novaeng_core:" + name).setMirrored(false);
            if (matrix == null) builder.setIngredients(ingredients);
            else builder.setIngredients(matrix);
            if (fluid != null) builder.setFluidIngredient(fluid);
            if (secondary != null) {
                var secondaryIngredients = new IArtisanIngredient[secondary.length];
                for (int i = 0; i < secondary.length; i++) {
                    secondaryIngredients[i] = artisan(secondary[i]);
                }
                builder.setSecondaryIngredients(secondaryIngredients);
            }
            for (var tool : tools) {
                builder.addTool(artisan(tool.ingredient()), tool.damage());
            }
            builder.addOutput(ArtisanItemStack.from(result), 1);
            for (var extra : extras) {
                builder.setExtraOutput(extra.slot(), ArtisanItemStack.from(extra.output()), extra.chance());
            }
            builder.validate();
            builder.apply(LOGGER);
        } catch (RecipeBuilderException e) {
            throw new IllegalStateException("Could not register Artisan Worktables recipe " + name, e);
        }
    }

    private static IArtisanIngredient artisan(Object input) {
        if (input instanceof CountedOre(String name, int count)) return new CountedIngredient(ingredient(name), count);
        if (input instanceof ItemStack stack && stack.getCount() > 1)
            return new CountedIngredient(ingredient(stack), stack.getCount());
        return ArtisanIngredient.from(ingredient(input));
    }

    record Tool(Object ingredient, int damage) {
    }

    record Extra(int slot, ItemStack output, float chance) {
        static final Extra[] NONE = new Extra[0];
    }

    private record CountedOre(String name, int count) {
    }

    private record CountedIngredient(Ingredient toIngredient, int getAmount) implements IArtisanIngredient {
        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public boolean matches(IArtisanItemStack stack) {
            return matches(stack.toItemStack());
        }

        @Override
        public boolean matches(ItemStack stack) {
            return stack.getCount() >= getAmount && matchesIgnoreAmount(stack);
        }

        @Override
        public boolean matchesIgnoreAmount(IArtisanItemStack stack) {
            return matchesIgnoreAmount(stack.toItemStack());
        }

        @Override
        public boolean matchesIgnoreAmount(ItemStack stack) {
            return toIngredient.apply(stack);
        }

        @Override
        public IArtisanItemStack[] getMatchingStacks() {
            var examples = toIngredient.getMatchingStacks();
            var result = new IArtisanItemStack[examples.length];
            for (int i = 0; i < examples.length; i++) {
                var example = examples[i].copy();
                example.setCount(getAmount);
                result[i] = ArtisanItemStack.from(example);
            }
            return result;
        }
    }
}
