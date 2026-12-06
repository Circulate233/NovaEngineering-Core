package github.kasuminova.novaeng.common.integration.ae2;

import ae2.core.definitions.AEItems;
import appbot.common.ABItems;
import com.gripe.megacells.definition.MEGAItems;
import com.circulation.universa_cell.items.CellItems;
import github.kasuminova.novaeng.NovaEngineeringCore;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import me.ramidzkh.mekae2.item.AMItems;
import net.minecraft.item.Item;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Optional;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.GameData;
import net.minecraftforge.registries.RegistryManager;

import java.util.Collections;
import java.util.List;

public final class NonUniversalStorageCells {
    private static final List<ResourceLocation> DISABLED_RECIPES = List.of(
        new ResourceLocation("ae2:network/cells/fluid_cell_housing"),
        new ResourceLocation("ae2:network/cells/fluid_storage_cell_16k"),
        new ResourceLocation("ae2:network/cells/fluid_storage_cell_16k_storage"),
        new ResourceLocation("ae2:network/cells/fluid_storage_cell_1k"),
        new ResourceLocation("ae2:network/cells/fluid_storage_cell_1k_storage"),
        new ResourceLocation("ae2:network/cells/fluid_storage_cell_256k"),
        new ResourceLocation("ae2:network/cells/fluid_storage_cell_256k_storage"),
        new ResourceLocation("ae2:network/cells/fluid_storage_cell_4k"),
        new ResourceLocation("ae2:network/cells/fluid_storage_cell_4k_storage"),
        new ResourceLocation("ae2:network/cells/fluid_storage_cell_64k"),
        new ResourceLocation("ae2:network/cells/fluid_storage_cell_64k_storage"),
        new ResourceLocation("ae2:network/cells/item_cell_housing"),
        new ResourceLocation("ae2:network/cells/item_storage_cell_16k"),
        new ResourceLocation("ae2:network/cells/item_storage_cell_16k_storage"),
        new ResourceLocation("ae2:network/cells/item_storage_cell_1k"),
        new ResourceLocation("ae2:network/cells/item_storage_cell_1k_storage"),
        new ResourceLocation("ae2:network/cells/item_storage_cell_256k"),
        new ResourceLocation("ae2:network/cells/item_storage_cell_256k_storage"),
        new ResourceLocation("ae2:network/cells/item_storage_cell_4k"),
        new ResourceLocation("ae2:network/cells/item_storage_cell_4k_storage"),
        new ResourceLocation("ae2:network/cells/item_storage_cell_64k"),
        new ResourceLocation("ae2:network/cells/item_storage_cell_64k_storage"),
        new ResourceLocation("ae2:tools/portable_fluid_cell_16k"),
        new ResourceLocation("ae2:tools/portable_fluid_cell_1k"),
        new ResourceLocation("ae2:tools/portable_fluid_cell_256k"),
        new ResourceLocation("ae2:tools/portable_fluid_cell_4k"),
        new ResourceLocation("ae2:tools/portable_fluid_cell_64k"),
        new ResourceLocation("ae2:tools/portable_item_cell_16k"),
        new ResourceLocation("ae2:tools/portable_item_cell_1k"),
        new ResourceLocation("ae2:tools/portable_item_cell_256k"),
        new ResourceLocation("ae2:tools/portable_item_cell_4k"),
        new ResourceLocation("ae2:tools/portable_item_cell_64k"),
        new ResourceLocation("ae2:upgrade/fluid_storage_cell_16k_to_256k"),
        new ResourceLocation("ae2:upgrade/fluid_storage_cell_16k_to_64k"),
        new ResourceLocation("ae2:upgrade/fluid_storage_cell_1k_to_16k"),
        new ResourceLocation("ae2:upgrade/fluid_storage_cell_1k_to_256k"),
        new ResourceLocation("ae2:upgrade/fluid_storage_cell_1k_to_4k"),
        new ResourceLocation("ae2:upgrade/fluid_storage_cell_1k_to_64k"),
        new ResourceLocation("ae2:upgrade/fluid_storage_cell_4k_to_16k"),
        new ResourceLocation("ae2:upgrade/fluid_storage_cell_4k_to_256k"),
        new ResourceLocation("ae2:upgrade/fluid_storage_cell_4k_to_64k"),
        new ResourceLocation("ae2:upgrade/fluid_storage_cell_64k_to_256k"),
        new ResourceLocation("ae2:upgrade/item_storage_cell_16k_to_256k"),
        new ResourceLocation("ae2:upgrade/item_storage_cell_16k_to_64k"),
        new ResourceLocation("ae2:upgrade/item_storage_cell_1k_to_16k"),
        new ResourceLocation("ae2:upgrade/item_storage_cell_1k_to_256k"),
        new ResourceLocation("ae2:upgrade/item_storage_cell_1k_to_4k"),
        new ResourceLocation("ae2:upgrade/item_storage_cell_1k_to_64k"),
        new ResourceLocation("ae2:upgrade/item_storage_cell_4k_to_16k"),
        new ResourceLocation("ae2:upgrade/item_storage_cell_4k_to_256k"),
        new ResourceLocation("ae2:upgrade/item_storage_cell_4k_to_64k"),
        new ResourceLocation("ae2:upgrade/item_storage_cell_64k_to_256k"),
        new ResourceLocation("ae2:upgrade/portable_fluid_cell_16k_to_256k"),
        new ResourceLocation("ae2:upgrade/portable_fluid_cell_16k_to_64k"),
        new ResourceLocation("ae2:upgrade/portable_fluid_cell_1k_to_16k"),
        new ResourceLocation("ae2:upgrade/portable_fluid_cell_1k_to_256k"),
        new ResourceLocation("ae2:upgrade/portable_fluid_cell_1k_to_4k"),
        new ResourceLocation("ae2:upgrade/portable_fluid_cell_1k_to_64k"),
        new ResourceLocation("ae2:upgrade/portable_fluid_cell_4k_to_16k"),
        new ResourceLocation("ae2:upgrade/portable_fluid_cell_4k_to_256k"),
        new ResourceLocation("ae2:upgrade/portable_fluid_cell_4k_to_64k"),
        new ResourceLocation("ae2:upgrade/portable_fluid_cell_64k_to_256k"),
        new ResourceLocation("ae2:upgrade/portable_item_cell_16k_to_256k"),
        new ResourceLocation("ae2:upgrade/portable_item_cell_16k_to_64k"),
        new ResourceLocation("ae2:upgrade/portable_item_cell_1k_to_16k"),
        new ResourceLocation("ae2:upgrade/portable_item_cell_1k_to_256k"),
        new ResourceLocation("ae2:upgrade/portable_item_cell_1k_to_4k"),
        new ResourceLocation("ae2:upgrade/portable_item_cell_1k_to_64k"),
        new ResourceLocation("ae2:upgrade/portable_item_cell_4k_to_16k"),
        new ResourceLocation("ae2:upgrade/portable_item_cell_4k_to_256k"),
        new ResourceLocation("ae2:upgrade/portable_item_cell_4k_to_64k"),
        new ResourceLocation("ae2:upgrade/portable_item_cell_64k_to_256k"),
        new ResourceLocation("appbot:mana_cell_16k"),
        new ResourceLocation("appbot:mana_cell_1k"),
        new ResourceLocation("appbot:mana_cell_256k"),
        new ResourceLocation("appbot:mana_cell_4k"),
        new ResourceLocation("appbot:mana_cell_64k"),
        new ResourceLocation("appbot:mana_cell_housing"),
        new ResourceLocation("appbot:portable_mana_cell_16k"),
        new ResourceLocation("appbot:portable_mana_cell_1k"),
        new ResourceLocation("appbot:portable_mana_cell_256k"),
        new ResourceLocation("appbot:portable_mana_cell_4k"),
        new ResourceLocation("appbot:portable_mana_cell_64k"),
        new ResourceLocation("appbot:upgrade/mana_cell_16k_to_256k"),
        new ResourceLocation("appbot:upgrade/mana_cell_16k_to_64k"),
        new ResourceLocation("appbot:upgrade/mana_cell_1k_to_16k"),
        new ResourceLocation("appbot:upgrade/mana_cell_1k_to_256k"),
        new ResourceLocation("appbot:upgrade/mana_cell_1k_to_4k"),
        new ResourceLocation("appbot:upgrade/mana_cell_1k_to_64k"),
        new ResourceLocation("appbot:upgrade/mana_cell_4k_to_16k"),
        new ResourceLocation("appbot:upgrade/mana_cell_4k_to_256k"),
        new ResourceLocation("appbot:upgrade/mana_cell_4k_to_64k"),
        new ResourceLocation("appbot:upgrade/mana_cell_64k_to_256k"),
        new ResourceLocation("appbot:upgrade/portable_mana_cell_16k_to_256k"),
        new ResourceLocation("appbot:upgrade/portable_mana_cell_16k_to_64k"),
        new ResourceLocation("appbot:upgrade/portable_mana_cell_1k_to_16k"),
        new ResourceLocation("appbot:upgrade/portable_mana_cell_1k_to_256k"),
        new ResourceLocation("appbot:upgrade/portable_mana_cell_1k_to_4k"),
        new ResourceLocation("appbot:upgrade/portable_mana_cell_1k_to_64k"),
        new ResourceLocation("appbot:upgrade/portable_mana_cell_4k_to_16k"),
        new ResourceLocation("appbot:upgrade/portable_mana_cell_4k_to_256k"),
        new ResourceLocation("appbot:upgrade/portable_mana_cell_4k_to_64k"),
        new ResourceLocation("appbot:upgrade/portable_mana_cell_64k_to_256k"),
        new ResourceLocation("megacells:cells/mega_fluid_cell_housing"),
        new ResourceLocation("megacells:cells/mega_item_cell_housing"),
        new ResourceLocation("megacells:cells/portable/portable_fluid_cell_16m"),
        new ResourceLocation("megacells:cells/portable/portable_fluid_cell_1m"),
        new ResourceLocation("megacells:cells/portable/portable_fluid_cell_256m"),
        new ResourceLocation("megacells:cells/portable/portable_fluid_cell_4m"),
        new ResourceLocation("megacells:cells/portable/portable_fluid_cell_64m"),
        new ResourceLocation("megacells:cells/portable/portable_item_cell_16m"),
        new ResourceLocation("megacells:cells/portable/portable_item_cell_1m"),
        new ResourceLocation("megacells:cells/portable/portable_item_cell_256m"),
        new ResourceLocation("megacells:cells/portable/portable_item_cell_4m"),
        new ResourceLocation("megacells:cells/portable/portable_item_cell_64m"),
        new ResourceLocation("megacells:cells/standard/fluid_storage_cell_16m"),
        new ResourceLocation("megacells:cells/standard/fluid_storage_cell_16m_with_housing"),
        new ResourceLocation("megacells:cells/standard/fluid_storage_cell_1m"),
        new ResourceLocation("megacells:cells/standard/fluid_storage_cell_1m_with_housing"),
        new ResourceLocation("megacells:cells/standard/fluid_storage_cell_256m"),
        new ResourceLocation("megacells:cells/standard/fluid_storage_cell_256m_with_housing"),
        new ResourceLocation("megacells:cells/standard/fluid_storage_cell_4m"),
        new ResourceLocation("megacells:cells/standard/fluid_storage_cell_4m_with_housing"),
        new ResourceLocation("megacells:cells/standard/fluid_storage_cell_64m"),
        new ResourceLocation("megacells:cells/standard/fluid_storage_cell_64m_with_housing"),
        new ResourceLocation("megacells:cells/standard/item_storage_cell_16m"),
        new ResourceLocation("megacells:cells/standard/item_storage_cell_16m_with_housing"),
        new ResourceLocation("megacells:cells/standard/item_storage_cell_1m"),
        new ResourceLocation("megacells:cells/standard/item_storage_cell_1m_with_housing"),
        new ResourceLocation("megacells:cells/standard/item_storage_cell_256m"),
        new ResourceLocation("megacells:cells/standard/item_storage_cell_256m_with_housing"),
        new ResourceLocation("megacells:cells/standard/item_storage_cell_4m"),
        new ResourceLocation("megacells:cells/standard/item_storage_cell_4m_with_housing"),
        new ResourceLocation("megacells:cells/standard/item_storage_cell_64m"),
        new ResourceLocation("megacells:cells/standard/item_storage_cell_64m_with_housing"),
        new ResourceLocation("mekeng:gas_cell_housing"),
        new ResourceLocation("mekeng:network/cells/gas_storage_cell_16k_storage"),
        new ResourceLocation("mekeng:network/cells/gas_storage_cell_1k_storage"),
        new ResourceLocation("mekeng:network/cells/gas_storage_cell_256k_storage"),
        new ResourceLocation("mekeng:network/cells/gas_storage_cell_4k_storage"),
        new ResourceLocation("mekeng:network/cells/gas_storage_cell_64k_storage"),
        new ResourceLocation("mekeng:tools/portable_gas_cell_16k"),
        new ResourceLocation("mekeng:tools/portable_gas_cell_1k"),
        new ResourceLocation("mekeng:tools/portable_gas_cell_256k"),
        new ResourceLocation("mekeng:tools/portable_gas_cell_4k"),
        new ResourceLocation("mekeng:tools/portable_gas_cell_64k"),
        new ResourceLocation("mekeng:upgrade/gas_storage_cell_16k_to_256k"),
        new ResourceLocation("mekeng:upgrade/gas_storage_cell_16k_to_64k"),
        new ResourceLocation("mekeng:upgrade/gas_storage_cell_1k_to_16k"),
        new ResourceLocation("mekeng:upgrade/gas_storage_cell_1k_to_256k"),
        new ResourceLocation("mekeng:upgrade/gas_storage_cell_1k_to_4k"),
        new ResourceLocation("mekeng:upgrade/gas_storage_cell_1k_to_64k"),
        new ResourceLocation("mekeng:upgrade/gas_storage_cell_4k_to_16k"),
        new ResourceLocation("mekeng:upgrade/gas_storage_cell_4k_to_256k"),
        new ResourceLocation("mekeng:upgrade/gas_storage_cell_4k_to_64k"),
        new ResourceLocation("mekeng:upgrade/gas_storage_cell_64k_to_256k"),
        new ResourceLocation("mekeng:upgrade/portable_gas_cell_16k_to_256k"),
        new ResourceLocation("mekeng:upgrade/portable_gas_cell_16k_to_64k"),
        new ResourceLocation("mekeng:upgrade/portable_gas_cell_1k_to_16k"),
        new ResourceLocation("mekeng:upgrade/portable_gas_cell_1k_to_256k"),
        new ResourceLocation("mekeng:upgrade/portable_gas_cell_1k_to_4k"),
        new ResourceLocation("mekeng:upgrade/portable_gas_cell_1k_to_64k"),
        new ResourceLocation("mekeng:upgrade/portable_gas_cell_4k_to_16k"),
        new ResourceLocation("mekeng:upgrade/portable_gas_cell_4k_to_256k"),
        new ResourceLocation("mekeng:upgrade/portable_gas_cell_4k_to_64k"),
        new ResourceLocation("mekeng:upgrade/portable_gas_cell_64k_to_256k"));

    private NonUniversalStorageCells() {
    }

    public static List<Item> getDisabledItems() {
        final List<Item> items = new ObjectArrayList<>();
        Collections.addAll(items,
            AEItems.ITEM_CELL_HOUSING.item(),
            AEItems.FLUID_CELL_HOUSING.item(),
            AEItems.ITEM_CELL_1K.item(),
            AEItems.ITEM_CELL_4K.item(),
            AEItems.ITEM_CELL_16K.item(),
            AEItems.ITEM_CELL_64K.item(),
            AEItems.ITEM_CELL_256K.item(),
            AEItems.FLUID_CELL_1K.item(),
            AEItems.FLUID_CELL_4K.item(),
            AEItems.FLUID_CELL_16K.item(),
            AEItems.FLUID_CELL_64K.item(),
            AEItems.FLUID_CELL_256K.item(),
            AEItems.PORTABLE_ITEM_CELL1K.item(),
            AEItems.PORTABLE_ITEM_CELL4K.item(),
            AEItems.PORTABLE_ITEM_CELL16K.item(),
            AEItems.PORTABLE_ITEM_CELL64K.item(),
            AEItems.PORTABLE_ITEM_CELL256K.item(),
            AEItems.PORTABLE_FLUID_CELL1K.item(),
            AEItems.PORTABLE_FLUID_CELL4K.item(),
            AEItems.PORTABLE_FLUID_CELL16K.item(),
            AEItems.PORTABLE_FLUID_CELL64K.item(),
            AEItems.PORTABLE_FLUID_CELL256K.item(),
            MEGAItems.MEGA_ITEM_CELL_HOUSING.item(),
            MEGAItems.MEGA_FLUID_CELL_HOUSING.item(),
            MEGAItems.ITEM_CELL_1M.item(),
            MEGAItems.ITEM_CELL_4M.item(),
            MEGAItems.ITEM_CELL_16M.item(),
            MEGAItems.ITEM_CELL_64M.item(),
            MEGAItems.ITEM_CELL_256M.item(),
            MEGAItems.FLUID_CELL_1M.item(),
            MEGAItems.FLUID_CELL_4M.item(),
            MEGAItems.FLUID_CELL_16M.item(),
            MEGAItems.FLUID_CELL_64M.item(),
            MEGAItems.FLUID_CELL_256M.item(),
            MEGAItems.PORTABLE_ITEM_CELL_1M.item(),
            MEGAItems.PORTABLE_ITEM_CELL_4M.item(),
            MEGAItems.PORTABLE_ITEM_CELL_16M.item(),
            MEGAItems.PORTABLE_ITEM_CELL_64M.item(),
            MEGAItems.PORTABLE_ITEM_CELL_256M.item(),
            MEGAItems.PORTABLE_FLUID_CELL_1M.item(),
            MEGAItems.PORTABLE_FLUID_CELL_4M.item(),
            MEGAItems.PORTABLE_FLUID_CELL_16M.item(),
            MEGAItems.PORTABLE_FLUID_CELL_64M.item(),
            MEGAItems.PORTABLE_FLUID_CELL_256M.item());
        if (Loader.isModLoaded("mekeng")) {
            addMekanisticsItems(items);
        }
        if (Loader.isModLoaded("appbot")) {
            addBotanicsItems(items);
        }
        return items;
    }

    @Optional.Method(modid = "mekeng")
    private static void addMekanisticsItems(final List<Item> items) {
        Collections.addAll(items,
            AMItems.GAS_CELL_HOUSING.item(),
            AMItems.GAS_CELL_1K.item(),
            AMItems.GAS_CELL_4K.item(),
            AMItems.GAS_CELL_16K.item(),
            AMItems.GAS_CELL_64K.item(),
            AMItems.GAS_CELL_256K.item(),
            AMItems.PORTABLE_GAS_CELL_1K.item(),
            AMItems.PORTABLE_GAS_CELL_4K.item(),
            AMItems.PORTABLE_GAS_CELL_16K.item(),
            AMItems.PORTABLE_GAS_CELL_64K.item(),
            AMItems.PORTABLE_GAS_CELL_256K.item());
    }

    @Optional.Method(modid = "appbot")
    private static void addBotanicsItems(final List<Item> items) {
        Collections.addAll(items,
            ABItems.MANA_CELL_HOUSING,
            ABItems.MANA_CELL_1K,
            ABItems.MANA_CELL_4K,
            ABItems.MANA_CELL_16K,
            ABItems.MANA_CELL_64K,
            ABItems.MANA_CELL_256K,
            ABItems.PORTABLE_MANA_CELL_1K,
            ABItems.PORTABLE_MANA_CELL_4K,
            ABItems.PORTABLE_MANA_CELL_16K,
            ABItems.PORTABLE_MANA_CELL_64K,
            ABItems.PORTABLE_MANA_CELL_256K);
    }

    public static void removeRecipes() {
        final ForgeRegistry<IRecipe> registry = RegistryManager.ACTIVE.getRegistry(GameData.RECIPES);
        int removed = 0;
        replaceHousingIngredient(registry, new ResourceLocation("ae2", "network/cells/view_cell_storage"), 0);
        replaceHousingIngredient(registry, new ResourceLocation("ae2", "network/parts/terminals_cell"), 1);

        final boolean locked = registry.isLocked();
        if (locked) {
            registry.unfreeze();
        }
        try {
            for (final ResourceLocation name : DISABLED_RECIPES) {
                if (registry.containsKey(name)) {
                    registry.remove(name);
                    removed++;
                }
            }
        } catch (RuntimeException failure) {
            NovaEngineeringCore.log.error("Failed to remove non-universal storage cell and housing recipes", failure);
            throw failure;
        } finally {
            if (locked) {
                registry.freeze();
            }
        }
        NovaEngineeringCore.log.info("Removed {} non-universal storage cell (1k through 256m) and housing recipes", removed);
    }

    private static void replaceHousingIngredient(final ForgeRegistry<IRecipe> registry, final ResourceLocation name,
                                                 final int ingredientIndex) {
        final IRecipe recipe = registry.getValue(name);
        if (recipe != null) {
            recipe.getIngredients().set(ingredientIndex, Ingredient.fromStacks(CellItems.UNIVERSAL_CELL_HOUSING.stack()));
        }
    }
}
