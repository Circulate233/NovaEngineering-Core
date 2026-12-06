package github.kasuminova.novaeng.common.container.data;

import github.kasuminova.novaeng.common.block.ecotech.estorage.prop.DriveStorageLevel;
import github.kasuminova.novaeng.common.item.estorage.EStorageCell;
import github.kasuminova.novaeng.common.tile.ecotech.estorage.EStorageCellDrive;

import java.util.Objects;

public record EStorageCellData(DriveStorageLevel level, long usedTypes, long totalTypes, long usedBytes,
                               long totalBytes) {

    public static EStorageCellData from(final EStorageCellDrive drive) {
        if (!(drive.getDriveInv().peekStackInSlot(0).getItem() instanceof EStorageCell cell)) {
            return null;
        }
        var inventory = Objects.requireNonNull(drive.getCellInventory());
        return new EStorageCellData(cell.getLevel(), inventory.getStoredTypes(), inventory.getTotalTypes(),
            cell.getUsedBytes(inventory), cell.getBytes(drive.getDriveInv().peekStackInSlot(0)));
    }
}
