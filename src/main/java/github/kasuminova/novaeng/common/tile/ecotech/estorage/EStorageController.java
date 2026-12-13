package github.kasuminova.novaeng.common.tile.ecotech.estorage;

import ae2.api.config.Actionable;
import ae2.api.networking.events.GridPowerStorageChanged;
import ae2.api.orientation.BlockOrientation;
import ae2.api.storage.IStorageProvider;
import com.circulation.prototype_eng.api.machine.MachineType;
import github.kasuminova.novaeng.common.block.ecotech.estorage.BlockEStorageController;
import github.kasuminova.novaeng.common.tile.ecotech.AbstractEPart;
import github.kasuminova.novaeng.common.tile.ecotech.EPartController;
import github.kasuminova.novaeng.common.tile.ecotech.estorage.bus.EStorageBus;
import net.minecraft.block.Block;

import javax.annotation.Nullable;
import java.util.List;

public class EStorageController extends EPartController<EStoragePart> {


    protected double idleDrain = 64;

    protected EStorageMEChannel channel = null;

    public EStorageController() {
    }

    public EStorageController(MachineType type, BlockOrientation orientation) {
        super(type, orientation);
    }

    @Override
    protected boolean acceptsPart(AbstractEPart<?> part) {
        return part instanceof EStoragePart;
    }

    protected boolean onSyncTick() {
        long now = world.getTotalWorldTime();
        if (now % 5 == 0) {
            for (var drive : getCellDrives()) drive.updateWriteState(now);
            for (var cell : parts.getParts(EStorageEnergyCell.class)) {
                if (cell.shouldRecalculateCap()) cell.recalculateCapacity();
            }
        }
        return false;
    }

    @Override
    protected void onAddPart(final EStoragePart part) {
        if (part instanceof EStorageMEChannel c) {
            this.channel = c;
        }
    }

    @Override
    protected void updateComponents() {
        super.updateComponents();
        if (channel != null && channel.getMainNode().isReady()) {
            recalculateEnergyUsage();
            IStorageProvider.requestUpdate(channel.getMainNode());
            channel.powerStorageChanged(GridPowerStorageChanged.ChangeType.ROUTING_CHANGED);
        }
    }

    @Override
    protected void clearParts() {
        super.clearParts();
        this.channel = null;
    }

    public double injectPower(final double amt, final Actionable mode) {
        double remaining = amt;
        for (var cell : parts.getParts(EStorageEnergyCell.class)) {
            remaining = cell.injectPower(remaining, mode);
            if (remaining == 0) break;
        }
        return remaining;
    }

    public double extractPower(final double amt, final Actionable mode) {
        double extracted = 0;
        for (var cell : parts.getParts(EStorageEnergyCell.class)) {
            extracted += cell.extractPower(amt - extracted, mode);
            if (extracted >= amt) break;
        }
        return extracted;
    }

    public void recalculateEnergyUsage() {
        double newIdleDrain = 64;
        final List<EStorageCellDrive> drives = getCellDrives();
        for (int index = 0; index < drives.size(); index++) {
            final EStorageCellDrive drive = drives.get(index);
            var cell = drive.getCellInventory();
            if (cell != null) newIdleDrain += cell.getIdleDrain();
        }
        this.idleDrain = newIdleDrain;
        if (this.channel != null) {
            this.channel.getMainNode().setIdlePowerUsage(idleDrain);
        }
    }

    @Override
    protected Class<? extends Block> getControllerBlock() {
        return BlockEStorageController.class;
    }

    public double getEnergyStored() {
        double total = 0;
        for (var cell : parts.getParts(EStorageEnergyCell.class)) total += cell.getEnergyStored();
        return total;
    }

    public double getMaxEnergyStore() {
        double total = 0;
        for (var cell : parts.getParts(EStorageEnergyCell.class)) total += cell.getMaxEnergyStore();
        return total;
    }

    public double getEnergyConsumePerTick() {
        return idleDrain;
    }

    public List<EStorageBus> getStorageBuses() {
        return this.parts.getParts(EStorageBus.class);
    }

    public List<EStorageCellDrive> getCellDrives() {
        return this.parts.getParts(EStorageCellDrive.class);
    }

    @Nullable
    public EStorageMEChannel getChannel() {
        return channel;
    }

    public BlockEStorageController getParentController() {
        return getBlockType() instanceof BlockEStorageController block ? block : null;
    }

}
