package github.kasuminova.novaeng.common.integration.recipes;

import github.kasuminova.novaeng.common.performance.OreIngredientInputs;
import github.kasuminova.novaeng.novaeng_core.Tags;
import ic2.core.ref.ItemName;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import jackyy.avaritiatweaks.tweaks.ModTweaks;
import nc.init.NCItems;
import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.crafting.IShapedRecipe;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.GameData;
import net.minecraftforge.registries.RegistryManager;
import vazkii.botania.common.item.ModItems;

import java.util.function.Consumer;

import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.stack;

public final class PackCraftingEdits {
    private final ForgeRegistry<IRecipe> recipes;
    private final Reference2ObjectOpenHashMap<Item, IntOpenHashSet> outputs = new Reference2ObjectOpenHashMap<>();
    private final Reference2ObjectOpenHashMap<Item, IntOpenHashSet> shaped = new Reference2ObjectOpenHashMap<>();
    private final Reference2ObjectOpenHashMap<Item, IntOpenHashSet> shapeless = new Reference2ObjectOpenHashMap<>();

    private PackCraftingEdits(ForgeRegistry<IRecipe> recipes) {
        this.recipes = recipes;
    }

    static void apply(ForgeRegistry<IRecipe> registry) {
        var edits = new PackCraftingEdits(registry);
        PackCraftingRemovalData.configure(edits);
        edits.removeId("universa_cell:network/cells/universal_cell_housing");
        edits.removeId("universa_cell:cells/mega_universal_cell_housing");
        for (int size = 1; size <= 256; size *= 4) {
            edits.removeId("universa_cell:network/cells/universal_cell_" + size + "k");
            edits.removeId("universa_cell:cells/standard/universal_cell_" + size + "m");
        }
        edits.filterRecipes();
        FurnaceRecipes.instance().getSmeltingList().values().removeIf(output -> output.getItem() == Items.EMERALD);
        var silicon = stack(NCItems.gem, 6);
        for (var ingot : OreDictionary.getOres("ingotSilicon", false)) {
            FurnaceRecipes.instance().addSmeltingRecipe(ingot, silicon, 0);
        }
    }

    public static void lateRecipeRegistry(Consumer<ForgeRegistry<IRecipe>> action) {
        ForgeRegistry<IRecipe> recipes = RegistryManager.ACTIVE.getRegistry(GameData.RECIPES);
        boolean locked = recipes.isLocked();
        if (locked) recipes.unfreeze();
        try {
            action.accept(recipes);
        } finally {
            if (locked) recipes.freeze();
        }
    }

    private static void index(Reference2ObjectOpenHashMap<Item, IntOpenHashSet> rules, Item item, int[] metas) {
        if (item == null || item == Items.AIR) return;
        var values = rules.computeIfAbsent(item, _ -> new IntOpenHashSet());
        for (int meta : metas) values.add(meta);
    }

    private static boolean hasPair(Ingredient first, Ingredient second, ItemStack left, ItemStack right) {
        return first.apply(left) && second.apply(right) || first.apply(right) && second.apply(left);
    }

    private static boolean matches(Reference2ObjectOpenHashMap<Item, IntOpenHashSet> rules, ItemStack stack) {
        var metas = rules.get(stack.getItem());
        return metas != null && (metas.contains(stack.getMetadata()) || metas.contains(OreDictionary.WILDCARD_VALUE));
    }

    void removeId(String id) {
        recipes.remove(new ResourceLocation(id));
    }

    void removeOutput(String item, int... metas) {
        removeOutput(Item.getByNameOrId(item), metas);
    }

    void removeOutput(Item item, int... metas) {
        index(outputs, item, metas);
    }

    void removeOutput(Block block, int... metas) {
        removeOutput(Item.getItemFromBlock(block), metas);
    }

    void removeShaped(String item, int... metas) {
        removeShaped(Item.getByNameOrId(item), metas);
    }

    void removeShaped(Item item, int... metas) {
        index(shaped, item, metas);
    }

    void removeShaped(Block block, int... metas) {
        removeShaped(Item.getItemFromBlock(block), metas);
    }

    void removeShapeless(Item item, int... metas) {
        index(shapeless, item, metas);
    }

    private void filterRecipes() {
        var rejected = new ObjectArrayList<ResourceLocation>();
        var batteries = OreDictionary.getOres("reBattery", false);
        var newBattery = Ingredient.fromStacks(stack(ItemName.re_battery.getInstance()));
        for (var recipe : recipes) {
            var id = recipe.getRegistryName();
            var output = recipe.getRecipeOutput();
            if (!Tags.MOD_ID.equals(id.getNamespace()) && reject(recipe, output)) {
                rejected.add(id);
                continue;
            }
            var inputs = recipe.getIngredients();
            for (int slot = 0; slot < inputs.size(); slot++) {
                if (inputs.get(slot) instanceof OreIngredientInputs access && access.nova$rawOreInputs() == batteries) {
                    inputs.set(slot, newBattery);
                }
            }
        }
        for (var id : rejected) recipes.remove(id);
    }

    private boolean reject(IRecipe recipe, ItemStack output) {
        if (output.isEmpty()) return false;
        if (matches(outputs, output)) return true;
        if (recipe instanceof IShapedRecipe) return matches(shaped, output);
        if (!(recipe instanceof ShapelessOreRecipe) && !(recipe instanceof ShapelessRecipes)) return false;
        if (matches(shapeless, output)) return true;
        var inputs = recipe.getIngredients();
        if (inputs.size() != 2) return false;
        var first = inputs.get(0);
        var second = inputs.get(1);
        var item = output.getItem();
        if (item == ModItems.dye) {
            return hasPair(first, second, stack(ModItems.petal, output.getMetadata()),
                stack(ModItems.pestleAndMortar));
        }
        if (item == com.blakebr0.extendedcrafting.item.ModItems.itemMaterial) {
            return switch (output.getMetadata()) {
                case 0 -> hasPair(first, second, stack(Items.IRON_INGOT), stack(Items.DYE));
                case 36 -> hasPair(first, second, stack(Items.IRON_INGOT), stack(Items.ENDER_PEARL));
                default -> false;
            };
        }
        return item == morph.avaritia.init.ModItems.infinity_chestplate
            && output.hasTagCompound() && output.getTagCompound().getInteger("enhanced") == 1
            && hasPair(first, second, stack(item), stack(ModTweaks.enhancementCrystal));
    }
}
