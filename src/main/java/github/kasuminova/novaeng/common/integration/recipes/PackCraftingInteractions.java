package github.kasuminova.novaeng.common.integration.recipes;

import ae2.core.definitions.AEItems;
import blusunrize.immersiveengineering.common.IEContent;
import cn.davidma.tinymobfarm.common.TinyMobFarm;
import crazypants.enderio.base.init.ModObject;
import crazypants.enderio.endergy.init.EndergyObject;
import github.kasuminova.novaeng.novaeng_core.Tags;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import mekanism.common.MekanismBlocks;
import net.minecraft.block.Block;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.IForgeRegistryEntry;
import vazkii.botania.common.item.ModItems;

import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.stack;
import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.tag;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class PackCraftingInteractions {
    private PackCraftingInteractions() {
    }

    @SubscribeEvent
    public static void register(RegistryEvent.Register<IRecipe> event) {
        var registry = event.getRegistry();
        reusable(registry, "dragon_breath", stack(Items.DRAGON_BREATH), ingredient(stack(Items.SKULL, 5)), Ingredient.fromItems(Items.GLASS_BOTTLE));
        var mortar = ingredient(stack(ModItems.pestleAndMortar));
        for (int color = 0; color < 16; color++) {
            reusable(registry, "petal_dye/" + color, stack(ModItems.dye, color), mortar, ingredient(stack(ModItems.petal, color)));
        }
        var knife = Ingredient.fromStacks(stack(AEItems.NETHER_QUARTZ_KNIFE.asItem(), OreDictionary.WILDCARD_VALUE),
            stack(AEItems.CERTUS_QUARTZ_KNIFE.asItem(), OreDictionary.WILDCARD_VALUE));
        resetCrystal(registry, ItemsAS.celestialCrystal, knife);
        resetCrystal(registry, ItemsAS.rockCrystal, knife);

        var vial = stack(ModObject.itemSoulVial.getItem(), 1);
        var preview = nameVial(PackRecipeItems.soulVial("minecraft:blaze"));
        var recipe = new StackTransform(vial, preview, false, input -> {
            var tag = input.getTagCompound();
            return tag != null && tag.hasKey("entityId", 8);
        }, input -> nameVial(PackRecipeItems.soulVial(input.getTagCompound().getString("entityId"))));
        registry.register(recipe.setRegistryName(id("label_soul_vial")));

        var terminal = stack(AEItems.WIRELESS_UNIVERSAL_TERMINAL.asItem());
        var skull = stack(Items.SKULL, 3);
        var owner = new NBTTagCompound();
        owner.setString("Id", "92396ca4-e643-44e8-b3dc-61d35fc0127d");
        owner.setString("Name", "Kasumi_Nova");
        tag(skull).setTag("SkullOwner", owner);
        registry.register(new TerminalCalibration(terminal, skull).setRegistryName(id("wireless_terminal_calibration")));
        resetMekanism(registry, MekanismBlocks.MachineBlock);
        resetMekanism(registry, MekanismBlocks.MachineBlock2);
        resetMekanism(registry, MekanismBlocks.MachineBlock3);
        registry.register(new SoulInfusion().setRegistryName(id("star_soul_infusion")));
    }

    private static ItemStack nameVial(ItemStack stack) {
        var lore = new NBTTagList();
        lore.appendTag(new NBTTagString(I18n.translateToLocal("new.item.soul_vial")));
        stack.getOrCreateSubCompound("display").setTag("Lore", lore);
        return stack;
    }

    private static ItemStack resetMachine(ItemStack input) {
        var source = input.getTagCompound();
        var cleaned = new NBTTagCompound();
        if (source.hasKey("recipeType")) cleaned.setTag("recipeType", source.getTag("recipeType"));
        if (source.hasKey("tier")) cleaned.setTag("tier", source.getTag("tier"));
        input.setTagCompound(cleaned.isEmpty() ? null : cleaned);
        return input;
    }

    private static void resetMekanism(IForgeRegistry<IRecipe> registry, Block block) {
        var base = stack(block, OreDictionary.WILDCARD_VALUE);
        var recipe = new StackTransform(base, ItemStack.EMPTY, true,
            input -> input.hasTagCompound() && !(ForgeHooks.getCraftingPlayer() instanceof FakePlayer),
            PackCraftingInteractions::resetMachine);
        registry.register(recipe.setRegistryName(id("reset_mekanism/" + block.getRegistryName().getPath())));
    }

    private static void resetCrystal(IForgeRegistry<IRecipe> registry, Item item, Ingredient knife) {
        var crystal = stack(item);
        var reset = crystal.copy();
        var astral = new NBTTagCompound();
        var properties = new NBTTagCompound();
        properties.setInteger("collectiveCapability", 0);
        properties.setInteger("fract", 99);
        properties.setInteger("size", 0);
        properties.setInteger("purity", 0);
        properties.setInteger("sizeOverride", -1);
        astral.setTag("crystalProperties", properties);
        tag(reset).setTag("astralsorcery", astral);
        reusable(registry, "reset_crystal/" + item.getRegistryName().getPath(), reset, knife, ingredient(crystal));
    }

    private static Ingredient ingredient(ItemStack stack) {
        return Ingredient.fromStacks(stack);
    }

    private static void reusable(IForgeRegistry<IRecipe> registry, String name, ItemStack output, Ingredient tool, Ingredient consumed) {
        registry.register(new ReusableCrafting(output, tool, consumed).setRegistryName(id(name)));
    }

    private static ResourceLocation id(String path) {
        return new ResourceLocation(Tags.MOD_ID, path);
    }

    private static ItemStack unit(ItemStack stack) {
        var copy = stack.copy();
        copy.setCount(1);
        return copy;
    }

    private static ItemStack first(InventoryCrafting inventory) {
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            var stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty()) return stack;
        }
        return ItemStack.EMPTY;
    }

    private static final class ReusableCrafting extends ShapelessOreRecipe {
        private final Ingredient retained;

        private ReusableCrafting(ItemStack result, Ingredient retained, Ingredient consumed) {
            super(null, NonNullList.from(Ingredient.EMPTY, retained, consumed), result);
            this.retained = retained;
        }

        @Override
        public NonNullList<ItemStack> getRemainingItems(InventoryCrafting inventory) {
            var remaining = super.getRemainingItems(inventory);
            for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
                var stack = inventory.getStackInSlot(slot);
                if (retained.apply(stack)) {
                    remaining.set(slot, unit(stack));
                    break;
                }
            }
            return remaining;
        }
    }

    private static final class StackTransform extends ShapelessOreRecipe {
        private final Predicate<ItemStack> eligible;
        private final UnaryOperator<ItemStack> transform;
        private final boolean hidden;

        private StackTransform(ItemStack input, ItemStack preview, boolean hidden,
                               Predicate<ItemStack> eligible, UnaryOperator<ItemStack> transform) {
            super(null, NonNullList.from(Ingredient.EMPTY, ingredient(input)), preview);
            this.eligible = eligible;
            this.transform = transform;
            this.hidden = hidden;
        }

        @Override
        public boolean matches(InventoryCrafting inventory, World world) {
            return super.matches(inventory, world) && eligible.test(first(inventory));
        }

        @Override
        public ItemStack getCraftingResult(InventoryCrafting inventory) {
            var stack = first(inventory);
            return eligible.test(stack) ? transform.apply(unit(stack)) : ItemStack.EMPTY;
        }

        @Override
        public boolean isDynamic() {
            return hidden;
        }
    }

    private static final class TerminalCalibration extends ShapelessOreRecipe {
        private final Item terminal;

        private TerminalCalibration(ItemStack terminal, ItemStack skull) {
            super(null, NonNullList.from(Ingredient.EMPTY, ingredient(terminal), PackRecipeItems.ingredient(skull)), ItemStack.EMPTY);
            this.terminal = terminal.getItem();
        }

        @Override
        public ItemStack getCraftingResult(InventoryCrafting inventory) {
            for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
                var stack = inventory.getStackInSlot(slot);
                if (stack.getItem() == terminal) {
                    var calibrated = unit(stack);
                    tag(calibrated).setInteger("Nova", 0);
                    return calibrated;
                }
            }
            return ItemStack.EMPTY;
        }

        @Override
        public boolean isDynamic() {
            return true;
        }
    }

    private static final class SoulInfusion extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {
        private static final Item LASSO = Loader.isModLoaded("tinymobfarm") ? TinyMobFarm.lasso : null;

        private static ItemStack findEquipment(InventoryCrafting inventory) {
            boolean soul = false;
            ItemStack equipment = ItemStack.EMPTY;
            for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
                var stack = inventory.getStackInSlot(slot);
                if (stack.isEmpty()) continue;
                if (StarSoulProgression.soulType(stack) != 0) {
                    if (soul) return ItemStack.EMPTY;
                    soul = true;
                } else {
                    if (!equipment.isEmpty()) return ItemStack.EMPTY;
                    equipment = stack;
                }
            }
            if (!soul || equipment.isEmpty()) return ItemStack.EMPTY;
            var item = equipment.getItem();
            if (item == LASSO || item == IEContent.itemGraphiteElectrode || item == EndergyObject.itemCapacitorTotemic.getItem()) {
                return equipment;
            }
            return equipment.isItemStackDamageable() && !equipment.isStackable() ? equipment : ItemStack.EMPTY;
        }

        @Override
        public boolean matches(InventoryCrafting inventory, World world) {
            return !findEquipment(inventory).isEmpty();
        }

        @Override
        public ItemStack getCraftingResult(InventoryCrafting inventory) {
            var equipment = findEquipment(inventory);
            if (equipment.isEmpty()) return ItemStack.EMPTY;
            var item = equipment.getItem();
            if (item == LASSO) {
                var result = new ItemStack(item);
                result.setStackDisplayName("this is bad");
                return result;
            }
            var result = unit(equipment);
            tag(result).setBoolean("Unbreakable", true);
            if (item == EndergyObject.itemCapacitorTotemic.getItem()) {
                result.addEnchantment(Enchantments.EFFICIENCY, 5);
                result.setRepairCost(1);
            }
            return result;
        }

        @Override
        public NonNullList<ItemStack> getRemainingItems(InventoryCrafting inventory) {
            var remaining = NonNullList.withSize(inventory.getSizeInventory(), ItemStack.EMPTY);
            for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
                var stack = inventory.getStackInSlot(slot);
                if (StarSoulProgression.soulType(stack) == 1) remaining.set(slot, unit(stack));
            }
            return remaining;
        }

        @Override
        public boolean canFit(int width, int height) {
            return width * height >= 2;
        }

        @Override
        public ItemStack getRecipeOutput() {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean isDynamic() {
            return true;
        }
    }
}
