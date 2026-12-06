package github.kasuminova.novaeng.common.tile.ecotech.estorage;

import ae2.api.config.Actionable;
import ae2.api.networking.events.GridPowerStorageChanged;
import github.kasuminova.novaeng.common.block.ecotech.estorage.BlockEStorageEnergyCell;
import github.kasuminova.novaeng.common.block.ecotech.estorage.prop.EnergyCellStatus;
import lombok.Getter;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.FMLCommonHandler;

public class EStorageEnergyCell extends EStoragePart {

    @Getter
    protected double energyStored = 0D;
    @Getter
    protected double maxEnergyStore = 0D;

    protected boolean recalculateCap = false;

    protected EnergyCellStatus currentStatus = EnergyCellStatus.EMPTY;

    public EStorageEnergyCell() {
    }

    public EStorageEnergyCell(final double maxEnergyStore) {
        this.maxEnergyStore = maxEnergyStore;
    }

    public static EnergyCellStatus getStatusFromFillFactor(final double fillFactor) {
        EnergyCellStatus status;
        if (fillFactor >= 0.9D) {
            status = EnergyCellStatus.FULL;
        } else if (fillFactor >= 0.7D) {
            status = EnergyCellStatus.HIGH;
        } else if (fillFactor >= 0.5D) {
            status = EnergyCellStatus.MID;
        } else if (fillFactor >= 0.05D) {
            status = EnergyCellStatus.LOW;
        } else {
            status = EnergyCellStatus.EMPTY;
        }
        return status;
    }

    public void recalculateCapacity() {
        recalculateCap = false;

        double fillFactor = getFillFactor();
        EnergyCellStatus newStatus = getStatusFromFillFactor(fillFactor);
        if (newStatus == currentStatus) {
            return;
        }
        currentStatus = newStatus;

        if (world == null) {
            return;
        }
        markForUpdateSync();
    }

    public double injectPower(final double amt, final Actionable mode) {
        double accepted = Math.min(amt, maxEnergyStore - energyStored);
        if (mode == Actionable.MODULATE && accepted > 0) updateEnergy(energyStored + accepted);
        return amt - accepted;
    }

    public double extractPower(final double amt, final Actionable mode) {
        double extracted = Math.min(amt, energyStored);
        if (mode == Actionable.MODULATE && extracted > 0) updateEnergy(energyStored - extracted);
        return extracted;
    }

    public void setEnergyStored(double value) {
        updateEnergy(value);
        if (partController != null && partController.getChannel() != null) {
            partController.getChannel().powerStorageChanged(GridPowerStorageChanged.ChangeType.VALUES_CHANGED);
        }
    }

    private void updateEnergy(double value) {
        energyStored = value;
        recalculateCap = true;
        if (world != null) markChunkDirty();
    }

    public double getFillFactor() {
        return maxEnergyStore == 0 ? 0 : energyStored / maxEnergyStore;
    }

    public boolean shouldRecalculateCap() {
        return recalculateCap;
    }

    @Override
    public void readCustomNBT(final NBTTagCompound tag) {
        super.readCustomNBT(tag);
        energyStored = tag.getDouble("energyStored");
        maxEnergyStore = tag.getDouble("maxEnergyStore");
        currentStatus = getStatusFromFillFactor(getFillFactor());

        if (FMLCommonHandler.instance().getEffectiveSide().isClient() && world != null) {
            IBlockState current = world.getBlockState(pos);
            if (current.getBlock() instanceof BlockEStorageEnergyCell) {
                world.setBlockState(pos, current.withProperty(EnergyCellStatus.STATUS, EStorageEnergyCell.getStatusFromFillFactor(getFillFactor())));
            }
        }
    }

    @Override
    public void writeCustomNBT(final NBTTagCompound tag) {
        super.writeCustomNBT(tag);
        tag.setDouble("energyStored", energyStored);
        tag.setDouble("maxEnergyStore", maxEnergyStore);
    }


}
