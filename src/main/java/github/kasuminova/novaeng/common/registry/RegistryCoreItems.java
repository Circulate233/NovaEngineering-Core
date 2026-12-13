package github.kasuminova.novaeng.common.registry;

import ae2.core.definitions.ItemDefinition;
import github.kasuminova.novaeng.common.item.ItemHorologiumCompass;
import github.kasuminova.novaeng.common.item.ecalculator.ECalculatorCell;
import github.kasuminova.novaeng.common.item.estorage.EStorageCell;
import net.minecraftforge.fml.common.Loader;

public final class RegistryCoreItems {
    public static final ItemDefinition<EStorageCell> ESTORAGE_CELL_16M = RegistryItems.define("estorage_cell_16m",
        new EStorageCell(github.kasuminova.novaeng.common.block.ecotech.estorage.prop.DriveStorageLevel.A, 16, 4));
    public static final ItemDefinition<EStorageCell> ESTORAGE_CELL_64M = RegistryItems.define("estorage_cell_64m",
        new EStorageCell(github.kasuminova.novaeng.common.block.ecotech.estorage.prop.DriveStorageLevel.B, 64, 16));
    public static final ItemDefinition<EStorageCell> ESTORAGE_CELL_256M = RegistryItems.define("estorage_cell_256m",
        new EStorageCell(github.kasuminova.novaeng.common.block.ecotech.estorage.prop.DriveStorageLevel.C, 256, 64));
    public static final ItemDefinition<ECalculatorCell> ECALCULATOR_CELL_64M = RegistryItems.define("ecalculator_cell_64m",
        new ECalculatorCell(github.kasuminova.novaeng.common.block.ecotech.ecalculator.prop.DriveStorageLevel.A, 64));
    public static final ItemDefinition<ECalculatorCell> ECALCULATOR_CELL_1024M = RegistryItems.define("ecalculator_cell_1024m",
        new ECalculatorCell(github.kasuminova.novaeng.common.block.ecotech.ecalculator.prop.DriveStorageLevel.B, 1024));
    public static final ItemDefinition<ECalculatorCell> ECALCULATOR_CELL_16384M = RegistryItems.define("ecalculator_cell_16384m",
        new ECalculatorCell(github.kasuminova.novaeng.common.block.ecotech.ecalculator.prop.DriveStorageLevel.C, 16384));

    private RegistryCoreItems() {
    }

    public static void init() {
        if (Loader.isModLoaded("astralsorcery")) Astral.init();
    }

    public static final class Astral {
        public static final ItemDefinition<ItemHorologiumCompass> HOROLOGIUM_COMPASS =
            RegistryItems.define("horologium_compass", new ItemHorologiumCompass());

        private Astral() {
        }

        private static void init() {
        }
    }
}
