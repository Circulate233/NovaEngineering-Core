package github.kasuminova.novaeng.client.integration.jei;

import WayofTime.bloodmagic.core.RegistrarBloodMagicBlocks;
import ae2.core.definitions.AEItems;
import cofh.thermaldynamics.init.TDBlocks;
import com.blakebr0.extendedcrafting.block.ModBlocks;
import com.tfar.avaritiaio.AvaritiaIO;
import com.valkyrieofnight.et.m_multiblocks.m_voidminer.m_ore.features.OBlocks;
import fi.dy.masa.enderutilities.registry.EnderUtilitiesItems;
import github.kasuminova.novaeng.common.integration.recipes.PackProcessorEdits;
import github.kasuminova.novaeng.common.integration.recipes.StarSoulProgression;
import github.kasuminova.novaeng.novaeng_core.Tags;
import ic2.core.block.TeBlockRegistry;
import ic2.core.ref.BlockName;
import ic2.core.ref.ItemName;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import mekanism.common.MekanismBlocks;
import mezz.jei.api.IJeiRuntime;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.ingredients.IIngredientRegistry;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.VanillaRecipeCategoryUid;
import mezz.jei.api.recipe.wrapper.ICraftingRecipeWrapper;
import net.lrsoft.mets.block.MetsBlockWithTileEntity;
import net.minecraft.block.Block;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;

@JEIPlugin
public final class PackIngredientVisibility implements IModPlugin {
    private IIngredientRegistry ingredients;
    private StarSoulExample example;

    private static void remove(ObjectArrayList<ItemStack> registry, String id, int... metas) {
        remove(registry, Item.getByNameOrId(id), metas);
    }

    private static void remove(ObjectArrayList<ItemStack> registry, Block block, int... metas) {
        remove(registry, Item.getItemFromBlock(block), metas);
    }

    private static void remove(ObjectArrayList<ItemStack> registry, Item item, int... metas) {
        if (item == null || item == Items.AIR) return;
        for (int meta : metas) registry.add(new ItemStack(item, 1, meta));
    }

    @Override
    public void register(IModRegistry registry) {
        ingredients = registry.getIngredientRegistry();
        example = new StarSoulExample(StarSoulProgression.soul(1), StarSoulProgression.soul(2));
        registry.addRecipes(ObjectList.of(example), VanillaRecipeCategoryUid.CRAFTING);
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        var registry = new ObjectArrayList<ItemStack>();
        remove(registry, AEItems.CRAFTING_PATTERN.asItem(), 0);
        remove(registry, AEItems.PROCESSING_PATTERN.asItem(), 0);
        remove(registry, "avaritiaddons:infinity_compressor", 0);
        remove(registry, AvaritiaIO.ModItems.GRINDINGBALLINFINITY, 0);
        remove(registry, RegistrarBloodMagicBlocks.TELEPOSER, 0);
        remove(registry, vazkii.botania.common.block.ModBlocks.spreader, 0, 2, 3);
        if (Loader.isModLoaded("cookingforblockheads")) {
            remove(registry, net.blay09.mods.cookingforblockheads.block.ModBlocks.fridge, 0);
            remove(registry, net.blay09.mods.cookingforblockheads.block.ModBlocks.fruitBasket, 0);
        }
        remove(registry, EnderUtilitiesItems.ENDER_PART, 81);
        remove(registry, OBlocks.VOID_ORE_MINER_1, 0);
        remove(registry, OBlocks.VOID_ORE_MINER_2, 0);
        remove(registry, OBlocks.VOID_ORE_MINER_3, 0);
        remove(registry, OBlocks.VOID_ORE_MINER_4, 0);
        remove(registry, OBlocks.VOID_ORE_MINER_5, 0);
        remove(registry, OBlocks.VOID_ORE_MINER_6, 0);
        remove(registry, ModBlocks.blockEnderAlternator, 0);
        remove(registry, ModBlocks.blockEnderCrafter, 0);
        remove(registry, ItemName.fluid_cell.getInstance(), 0);
        remove(registry, BlockName.te.getInstance(), 1, 2);
        remove(registry, MekanismBlocks.MachineBlock, 2);
        remove(registry, TeBlockRegistry.get(MetsBlockWithTileEntity.loc), 27, 28, 29, 30, 31);
        remove(registry, "super_solar_panels:crafting", 48, 49);
        remove(registry, "super_solar_panels:machines", 16, 17, 18, 19, 20, 21, 22, 23, 24, 26, 27, 28, 29, 30, 31, 32, 33, 34, 48, 50);
        if (Loader.isModLoaded("techguns")) remove(registry, PackProcessorEdits.Techguns.SHARED_ITEM, 65, 66);
        remove(registry, TDBlocks.blockDuct[0], 0, 1, 2, 3, 4, 5, 6, 7, 8, 9);
        ingredients.removeIngredientsAtRuntime(VanillaTypes.ITEM, registry);
        ingredients.addIngredientsAtRuntime(VanillaTypes.ITEM,
            ObjectList.of(example.imperishable(), example.perpetual(), StarSoulProgression.endlessWill()));
    }

    private record StarSoulExample(ItemStack imperishable, ItemStack perpetual) implements ICraftingRecipeWrapper {
        @Override
        public ResourceLocation getRegistryName() {
            return new ResourceLocation(Tags.MOD_ID, "star_soul_example");
        }

        @Override
        public void getIngredients(IIngredients ingredients) {
            ingredients.setInputLists(VanillaTypes.ITEM,
                ObjectList.of(ObjectList.of(new ItemStack(Items.WOODEN_PICKAXE)), ObjectList.of(perpetual, imperishable)));
            var example = new ItemStack(Items.WOODEN_PICKAXE);
            var lore = new NBTTagList();
            lore.appendTag(new NBTTagString(I18n.format("text.novaeng_core.jei.example.0")));
            lore.appendTag(new NBTTagString(I18n.format("text.novaeng_core.jei.example.1")));
            example.getOrCreateSubCompound("display").setTag("Lore", lore);
            example.getTagCompound().setBoolean("Unbreakable", true);
            ingredients.setOutput(VanillaTypes.ITEM, example);
        }
    }
}
