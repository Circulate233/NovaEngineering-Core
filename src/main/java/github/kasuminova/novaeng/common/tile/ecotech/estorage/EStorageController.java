package github.kasuminova.novaeng.common.tile.ecotech.estorage;

import ae2.api.config.Actionable;
import ae2.api.networking.events.GridPowerStorageChanged;
import ae2.api.storage.IStorageProvider;
import github.kasuminova.novaeng.client.util.BlockModelHider;
import github.kasuminova.novaeng.common.block.ecotech.estorage.BlockEStorageController;
import github.kasuminova.novaeng.common.tile.ecotech.EPartController;
import github.kasuminova.novaeng.common.tile.ecotech.estorage.bus.EStorageBus;
import github.kasuminova.novaeng.novaeng_core.Tags;
import hellfirepvp.modularmachinery.ModularMachinery;
import hellfirepvp.modularmachinery.client.ClientProxy;
import hellfirepvp.modularmachinery.common.machine.MachineRegistry;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.FMLCommonHandler;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.List;

public class EStorageController extends EPartController<EStoragePart> {

    public static final List<BlockPos> HIDE_POS_LIST = Arrays.asList(
        new BlockPos(0, 1, 0),
        new BlockPos(0, -1, 0),

        new BlockPos(1, 1, 0),
        new BlockPos(1, 0, 0),
        new BlockPos(1, -1, 0),

        new BlockPos(0, 1, 1),
        new BlockPos(0, 0, 1),
        new BlockPos(0, -1, 1),

        new BlockPos(1, 1, 1),
        new BlockPos(1, 0, 1),
        new BlockPos(1, -1, 1)
    );

    protected BlockEStorageController parentController = null;
    protected double idleDrain = 64;

    protected EStorageMEChannel channel = null;

    public EStorageController(final ResourceLocation machineRegistryName) {
        this.workMode = WorkMode.SYNC;
        this.parentMachine = MachineRegistry.getRegistry().getMachine(machineRegistryName);
        this.parentController = BlockEStorageController.REGISTRY.get(new ResourceLocation(Tags.MOD_ID, machineRegistryName.getPath()));
    }

    public EStorageController() {
        this.workMode = WorkMode.SYNC;
    }

    protected boolean onSyncTick() {
        if (world.getTotalWorldTime() % 5 == 0) {
            getCellDrives().forEach(EStorageCellDrive::updateWriteState);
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

    @Override
    public void validate() {
        super.validate();
        if (!FMLCommonHandler.instance().getEffectiveSide().isClient()) {
            return;
        }

        ClientProxy.clientScheduler.addRunnable(() -> {
            BlockModelHider.hideOrShowBlocks(HIDE_POS_LIST, this);
            notifyStructureFormedState(isStructureFormed());
        }, 0);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        if (FMLCommonHandler.instance().getEffectiveSide().isClient()) {
            BlockModelHider.hideOrShowBlocks(HIDE_POS_LIST, this);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (!FMLCommonHandler.instance().getEffectiveSide().isClient()) {
            return;
        }
        ClientProxy.clientScheduler.addRunnable(() -> {
            BlockModelHider.hideOrShowBlocks(HIDE_POS_LIST, this);
            notifyStructureFormedState(isStructureFormed());
        }, 0);
    }

    @Override
    public void readCustomNBT(final NBTTagCompound compound) {
        boolean prevLoaded = loaded;
        loaded = false;

        super.readCustomNBT(compound);

        loaded = prevLoaded;

        if (FMLCommonHandler.instance().getEffectiveSide().isClient()) {
            ClientProxy.clientScheduler.addRunnable(() -> {
                BlockModelHider.hideOrShowBlocks(HIDE_POS_LIST, this);
                notifyStructureFormedState(isStructureFormed());
            }, 0);
        }
    }

    @Override
    protected void readMachineNBT(final NBTTagCompound compound) {
        super.readMachineNBT(compound);
        if (compound.hasKey("parentMachine")) {
            ResourceLocation rl = new ResourceLocation(compound.getString("parentMachine"));
            parentMachine = MachineRegistry.getRegistry().getMachine(rl);
            if (parentMachine != null) {
                this.parentController = BlockEStorageController.REGISTRY.get(new ResourceLocation(Tags.MOD_ID, parentMachine.getRegistryName().getPath()));
            } else {
                ModularMachinery.log.info("Couldn't find machine named " + rl + " for controller at " + getPos());
            }
        }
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
        return parentController;
    }

}
