package github.kasuminova.novaeng.common.tile.ecotech.estorage;

import ae2.api.inventories.InternalInventory;
import ae2.api.storage.IStorageProvider;
import ae2.util.inv.AppEngCellInventory;
import ae2.util.inv.AppEngInternalInventory;
import ae2.util.inv.InternalInventoryHost;
import ae2.util.inv.filter.IAEItemFilter;
import com.circulation.universa_cell.cells.UniversalCellInventory;
import github.kasuminova.novaeng.common.block.ecotech.estorage.BlockEStorageController;
import github.kasuminova.novaeng.common.block.ecotech.estorage.prop.DriveStorageCapacity;
import github.kasuminova.novaeng.common.block.ecotech.estorage.prop.DriveStorageLevel;
import github.kasuminova.novaeng.common.item.estorage.EStorageCell;
import github.kasuminova.novaeng.common.network.NovaNetwork;
import github.kasuminova.novaeng.common.network.PktCellDriveStatusUpdate;
import lombok.Getter;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class EStorageCellDrive extends EStoragePart implements InternalInventoryHost {
    @Getter
    private final AppEngCellInventory driveInv = new AppEngCellInventory(this, 1);
    private UniversalCellInventory cellInventory;
    private long lastWriteTick = -40;
    private boolean capacityDirty = true;
    @Getter
    private boolean writing;
    private DriveStorageCapacity displayedCapacity = DriveStorageCapacity.EMPTY;

    public EStorageCellDrive() {
        driveInv.setFilter(new IAEItemFilter() {
            @Override
            public boolean allowInsert(InternalInventory inventory, int slot, ItemStack stack) {
                return stack.getItem() instanceof EStorageCell;
            }
        });
    }

    @Nullable
    public UniversalCellInventory getCellInventory() {
        if (cellInventory != null) return cellInventory;
        ItemStack stack = driveInv.peekStackInSlot(0);
        if (stack.getItem() instanceof EStorageCell cell) {
            cellInventory = cell.open(stack, this::onCellChanged);
            driveInv.replaceHandlerWithoutPersisting(0, cellInventory);
        }
        return cellInventory;
    }

    private void onCellChanged() {
        markChunkDirty();
        lastWriteTick = world.getTotalWorldTime();
        capacityDirty = true;
    }

    public DriveStorageCapacity getCapacity() {
        if (world != null && world.isRemote) return displayedCapacity;
        var inventory = getCellInventory();
        if (inventory == null || inventory.getStoredTypes() == 0) return DriveStorageCapacity.EMPTY;
        EStorageCell cell = (EStorageCell) driveInv.peekStackInSlot(0).getItem();
        if (cell.getUsedBytes(inventory) >= cell.getBytes(driveInv.peekStackInSlot(0))) {
            return DriveStorageCapacity.FULL;
        }
        if (inventory.getStoredTypes() >= inventory.getTotalTypes()) {
            return DriveStorageCapacity.TYPE_MAX;
        }
        return DriveStorageCapacity.EMPTY;
    }

    public void updateWriteState(long tick) {
        boolean active = cellInventory != null && tick - lastWriteTick < 40;
        if (!capacityDirty && writing == active) return;
        var capacity = capacityDirty ? getCapacity() : displayedCapacity;
        capacityDirty = false;
        if (writing == active && displayedCapacity == capacity) return;
        writing = active;
        displayedCapacity = capacity;
        BlockPos pos = getPos();
        NovaNetwork.sendToTracking(this, new PktCellDriveStatusUpdate(pos, writing, capacity));
    }

    public void applyDisplayState(boolean writing, DriveStorageCapacity capacity) {
        this.writing = writing;
        this.displayedCapacity = capacity;
        markForUpdate();
    }

    public boolean isCellSupported(final DriveStorageLevel level) {
        if (partController == null) {
            return false;
        }
        if (level == DriveStorageLevel.A) {
            BlockEStorageController parent = partController.getParentController();
            return parent == BlockEStorageController.L4 || parent == BlockEStorageController.L6 || parent == BlockEStorageController.L9;
        }
        if (level == DriveStorageLevel.B) {
            BlockEStorageController parent = partController.getParentController();
            return parent == BlockEStorageController.L6 || parent == BlockEStorageController.L9;
        }
        if (level == DriveStorageLevel.C) {
            BlockEStorageController parent = partController.getParentController();
            return parent == BlockEStorageController.L9;
        }
        return false;
    }

    @Override
    public void onChangeInventory(AppEngInternalInventory inventory, int slot) {
        cellInventory = null;
        capacityDirty = true;
        lastWriteTick = -40;
        driveInv.replaceHandlerWithoutPersisting(slot, null);
        if (partController != null) {
            partController.recalculateEnergyUsage();
            var channel = partController.getChannel();
            if (channel != null) IStorageProvider.requestUpdate(channel.getMainNode());
        }
        if (world != null) markForUpdateSync();
    }

    @Override
    public void saveChangedInventory(AppEngInternalInventory inventory) {
        markChunkDirty();
    }

    @Override
    public boolean isClientSide() {
        return world == null || world.isRemote;
    }

    @Override
    public boolean hasCapability(@Nonnull final Capability<?> capability, @Nullable final EnumFacing facing) {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
            return true;
        }
        return super.hasCapability(capability, facing);
    }

    @Nullable
    @Override
    public <T> T getCapability(@Nonnull final Capability<T> capability, @Nullable final EnumFacing facing) {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
            return CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(driveInv.toItemHandler());
        }
        return super.getCapability(capability, facing);
    }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        super.readCustomNBT(tag);
        cellInventory = null;
        capacityDirty = true;
        lastWriteTick = -40;
        driveInv.replaceHandlerWithoutPersisting(0, null);
        driveInv.setItemDirect(0, new ItemStack(tag.getCompoundTag("matrix")));
        writing = tag.getBoolean("writing");
        displayedCapacity = DriveStorageCapacity.values()[tag.getByte("displayCapacity")];
        updateContainingBlockInfo();
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        super.writeCustomNBT(tag);
        tag.setTag("matrix", driveInv.getStackInSlot(0).writeToNBT(new NBTTagCompound()));
        tag.setBoolean("writing", writing);
        tag.setByte("displayCapacity", (byte) getCapacity().ordinal());
    }
}
