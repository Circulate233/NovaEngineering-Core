package github.kasuminova.novaeng.common.tile.ecotech.estorage;

import ae2.api.AECapabilities;
import ae2.api.config.AccessRestriction;
import ae2.api.config.Actionable;
import ae2.api.config.PowerMultiplier;
import ae2.api.networking.IGridNodeListener;
import ae2.api.networking.IManagedGridNode;
import ae2.api.networking.energy.IAEPowerStorage;
import ae2.api.networking.events.GridPowerStorageChanged;
import ae2.api.storage.IStorageMounts;
import ae2.api.storage.IStorageProvider;
import ae2.api.util.AECableType;
import ae2.me.helpers.IGridConnectedTile;
import github.kasuminova.novaeng.common.item.estorage.EStorageCell;
import github.kasuminova.novaeng.common.tile.ecotech.EGridConnection;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class EStorageMEChannel extends EStoragePart implements IGridConnectedTile, IStorageProvider, IAEPowerStorage {
    private final EGridConnection<EStorageMEChannel> connection = new EGridConnection<>(this, node ->
        node.addService(IStorageProvider.class, this).addService(IAEPowerStorage.class, this));

    @Override
    public void mountInventories(IStorageMounts mounts) {
        if (partController == null || !getMainNode().isActive()) return;
        for (var drive : partController.getCellDrives()) {
            if (drive.getDriveInv().peekStackInSlot(0).getItem() instanceof EStorageCell cell && drive.isCellSupported(cell.getLevel())) {
                mounts.mount(drive.getCellInventory(), 0);
            }
        }
    }

    @Override
    public void onMainNodeStateChanged(IGridNodeListener.State reason) {
        IStorageProvider.requestUpdate(getMainNode());
    }

    void powerStorageChanged(GridPowerStorageChanged.ChangeType type) {
        getMainNode().ifPresent((grid, node) -> grid.postEvent(new GridPowerStorageChanged(this, type)));
    }

    @Override
    public double injectAEPower(double amount, Actionable mode) {
        return partController == null ? amount : partController.injectPower(amount, mode);
    }

    @Override
    public double extractAEPower(double amount, Actionable mode, PowerMultiplier multiplier) {
        return partController == null ? 0 : multiplier.divide(partController.extractPower(multiplier.multiply(amount), mode));
    }

    @Override
    public double getAEMaxPower() {
        if (this.partController == null) {
            return 0;
        }
        return this.partController.getMaxEnergyStore();
    }

    @Override
    public double getAECurrentPower() {
        if (this.partController == null) {
            return 0;
        }
        return this.partController.getEnergyStored();
    }

    @Override
    public boolean isAEPublicPowerStorage() {
        return true;
    }

    @Nonnull
    @Override
    public AccessRestriction getPowerFlow() {
        return AccessRestriction.READ_WRITE;
    }


    @Override
    public void setOwner(EntityPlayer player) {
        connection.setOwner(player);
    }

    @Override
    public IManagedGridNode getMainNode() {
        return connection.node();
    }

    @Override
    public void saveChanges() {
        markChunkDirty();
    }

    @Override
    public AECableType getCableConnectionType(EnumFacing side) {
        return AECableType.DENSE_SMART;
    }

    @Override
    public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing side) {
        return capability == AECapabilities.IN_WORLD_GRID_NODE_HOST || super.hasCapability(capability, side);
    }

    @Override
    public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing side) {
        if (capability == AECapabilities.IN_WORLD_GRID_NODE_HOST)
            return AECapabilities.IN_WORLD_GRID_NODE_HOST.cast(this);
        return super.getCapability(capability, side);
    }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        super.readCustomNBT(tag);
        connection.read(tag);
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        super.writeCustomNBT(tag);
        connection.write(tag);
    }

    @Override
    public void onAssembled() {
        super.onAssembled();
        partController.recalculateEnergyUsage();
        connection.connect(new ItemStack(partController.getParentController()));
    }

    @Override
    public void onDisassembled() {
        connection.disconnect();
        super.onDisassembled();
    }
}
