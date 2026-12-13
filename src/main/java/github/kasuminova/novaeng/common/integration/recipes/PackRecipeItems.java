package github.kasuminova.novaeng.common.integration.recipes;

import ae2.core.definitions.ItemDefinition;
import crazypants.enderio.base.init.ModObject;
import github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.crafting.IngredientNBT;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.oredict.OreIngredient;

final class PackRecipeItems {
    private PackRecipeItems() {
    }

    static ItemStack stack(String id) {
        return ProcessingSupport.itemStack(id, 0);
    }

    static ItemStack stack(String id, int meta) {
        return ProcessingSupport.itemStack(id, meta);
    }

    static ItemStack stack(String id, int meta, int count) {
        var stack = ProcessingSupport.itemStack(id, meta);
        stack.setCount(count);
        return stack;
    }

    static ItemStack stack(ItemDefinition<?> definition) {
        return definition.stack();
    }

    static ItemStack stack(ItemDefinition<?> definition, int meta) {
        return stack(definition.item(), meta);
    }

    static ItemStack stack(ItemDefinition<?> definition, int meta, int count) {
        return stack(definition.item(), meta, count);
    }

    static ItemStack stack(Item item) {
        return stack(item, 0, 1);
    }

    static ItemStack stack(Item item, int meta) {
        return stack(item, meta, 1);
    }

    static ItemStack stack(Item item, int meta, int count) {
        return new ItemStack(item, count, meta);
    }

    static ItemStack stack(Block block) {
        return stack(block, 0, 1);
    }

    static ItemStack stack(Block block, int meta) {
        return stack(block, meta, 1);
    }

    static ItemStack stack(Block block, int meta, int count) {
        return new ItemStack(block, count, meta);
    }

    static Ingredient ingredient(Object input) {
        if (input instanceof String ore) return new OreIngredient(ore);
        if (input instanceof ItemStack stack) {
            return stack.hasTagCompound() ? new IngredientNBT(stack) {
            } : Ingredient.fromStacks(stack);
        }
        return (Ingredient) input;
    }

    static ItemStack soulVial(String entity) {
        var vial = stack(ModObject.itemSoulVial.getItem(), 1);
        tag(vial).setString("entityId", entity);
        return vial;
    }

    static ItemStack filledBucket(String name) {
        var fluid = FluidRegistry.getFluidStack(name, 1000);
        return FluidUtil.getFilledBucket(fluid);
    }

    static ItemStack tagged(ItemStack stack, String key, int value) {
        tag(stack).setInteger(key, value);
        return stack;
    }

    static ItemStack tagged(ItemStack stack, String key, double value) {
        tag(stack).setDouble(key, value);
        return stack;
    }

    static ItemStack tagged(ItemStack stack, String key, String value) {
        tag(stack).setString(key, value);
        return stack;
    }

    static NBTTagCompound tag(ItemStack stack) {
        var tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        return tag;
    }
}
