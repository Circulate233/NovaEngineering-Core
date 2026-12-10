package github.kasuminova.novaeng.common.tile.ecotech.ecalculator;

import ae2.api.orientation.BlockOrientation;
import com.circulation.prototype_eng.api.machine.MachineType;
import github.kasuminova.novaeng.common.tile.ecotech.AbstractEPart;

import ae2.me.cluster.implementations.CraftingCPUCluster;
import github.kasuminova.novaeng.NovaEngineeringCore;
import github.kasuminova.novaeng.common.block.ecotech.ecalculator.BlockECalculatorController;
import github.kasuminova.novaeng.common.block.ecotech.ecalculator.prop.Levels;
import github.kasuminova.novaeng.common.ecalculator.ECPUCluster;
import github.kasuminova.novaeng.common.network.PktECalculatorGUIData;
import github.kasuminova.novaeng.common.tile.ecotech.EPartController;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.block.Block;

import java.util.List;

public class ECalculatorController extends EPartController<ECalculatorPart> {




    protected ECalculatorMEChannel channel = null;
    protected ECPUCluster virtualCPU = null;

    protected int parallelism = 0;
    protected long totalBytes = 0;

    protected PktECalculatorGUIData guiDataPacket = null;
    protected volatile boolean guiDataDirty = false;

    public ECalculatorController() {
    }

    public ECalculatorController(MachineType type, BlockOrientation orientation) {
        super(type, orientation);
    }

    @Override
    protected boolean acceptsPart(AbstractEPart<?> part) {
        return part instanceof ECalculatorPart;
    }

    @Override
    protected boolean onSyncTick() {
        boolean released = false;
        for (var core : getThreadCores()) released |= core.releaseFinishedJobs();
        if (released) {
            createVirtualCPU();
            onClusterChanged();
        }
        if (world.getTotalWorldTime() % 5 == 0) {
            updateGUIDataPacket();
        }
        return false;
    }

    @Override
    protected void updateComponents() {
        super.updateComponents();
        recalculateParallelism();
        recalculateTotalBytes();
        // Create / Update virtual cluster
        createVirtualCPU();
    }

    @Override
    public void disassemble() {
        if (virtualCPU != null) virtualCPU.destroy();
        super.disassemble();
        this.virtualCPU = null;
        this.parallelism = 0;
        this.totalBytes = 0;
    }

    @Override
    protected void onAddPart(final ECalculatorPart part) {
        if (part instanceof ECalculatorMEChannel) {
            this.channel = (ECalculatorMEChannel) part;
        }
    }

    @Override
    protected void clearParts() {
        super.clearParts();
        this.channel = null;
    }

    protected void recalculateParallelism() {
        int parallelism = 0;
        final List<ECalculatorParallelProc> processors = getParallelProcs();
        for (int index = 0; index < processors.size(); index++) parallelism += processors.get(index).getParallelism();
        this.parallelism = parallelism;

        // Update accelerators
        final List<ECalculatorThreadCore> cores = getThreadCores();
        for (int coreIndex = 0; coreIndex < cores.size(); coreIndex++) {
            final var cpus = cores.get(coreIndex).getCpus();
            for (int cpuIndex = 0; cpuIndex < cpus.size(); cpuIndex++) {
                var cpu = cpus.get(cpuIndex);
                cpu.setCapacity(cpu.getAvailableStorage(), parallelism);
            }
        }
    }

    protected void recalculateTotalBytes() {
        long totalBytes = 0;
        final List<ECalculatorCellDrive> drives = getCellDrives();
        for (int index = 0; index < drives.size(); index++) totalBytes += drives.get(index).getSuppliedBytes();
        this.totalBytes = totalBytes;
    }

    public long getTotalBytes() {
        return totalBytes;
    }

    public long getAvailableBytes() {
        List<ECalculatorThreadCore> threadCores = getThreadCores();
        long usedStorage = 0;
        for (int index = 0; index < threadCores.size(); index++) usedStorage += threadCores.get(index).getUsedStorage();
        return totalBytes - usedStorage;
    }

    public long getUsedBytes() {
        return totalBytes - getAvailableBytes();
    }

    private List<ECalculatorCellDrive> getCellDrives() {
        return parts.getParts(ECalculatorCellDrive.class);
    }

    public List<ECalculatorThreadCore> getThreadCores() {
        return parts.getParts(ECalculatorThreadCore.class);
    }

    private List<ECalculatorParallelProc> getParallelProcs() {
        return parts.getParts(ECalculatorParallelProc.class);
    }

    public ECalculatorThreadCore selectThread() {
        ECalculatorThreadCore hyperThread = null;
        for (var core : getThreadCores()) {
            if (core.hasNormalThread()) return core;
            if (hyperThread == null && core.canAddCPU()) hyperThread = core;
        }
        return hyperThread;
    }

    public void assignJob(ECPUCluster cpu, ECalculatorThreadCore thread, long bytes, long overhead) {
        if (cpu != virtualCPU) throw new IllegalStateException("ECalculator submitted a stale CPU");
        cpu.attach(thread, bytes, overhead);
        thread.addCPU(cpu);
        virtualCPU = null;
        createVirtualCPU();
        onClusterChanged();
    }

    public void createVirtualCPU() {
        long available = getAvailableBytes();
        var thread = selectThread();
        if (available <= 0 || available < totalBytes / 10 || thread == null) {
            if (virtualCPU != null) {
                virtualCPU.destroy();
                virtualCPU = null;
                onClusterChanged();
            }
            return;
        }
        boolean created = virtualCPU == null;
        if (created) virtualCPU = new ECPUCluster(this);
        long capacity = thread.hasNormalThread() ? available : available - (available + 1) / 11;
        virtualCPU.setCapacity(capacity, parallelism);
        if (created) onClusterChanged();
    }

    public List<CraftingCPUCluster> getClusterList() {
        final List<CraftingCPUCluster> clusters = new ObjectArrayList<>();
        final List<ECalculatorThreadCore> threadCores = getThreadCores();
        for (int index = 0; index < threadCores.size(); index++) {
            final ECalculatorThreadCore threadCore = threadCores.get(index);
            clusters.addAll(threadCore.getCpus());
        }
        if (this.virtualCPU != null) {
            clusters.add(this.virtualCPU);
        }
        return clusters;
    }

    public void onClusterChanged() {
        if (channel != null) {
            channel.postCPUClusterChangeEvent();
        }
    }

    public int getSharedParallelism() {
        return parallelism;
    }

    public Levels getLevel() {
        if (getParentController() == BlockECalculatorController.L4) {
            return Levels.L4;
        }
        if (getParentController() == BlockECalculatorController.L6) {
            return Levels.L6;
        }
        if (getParentController() == BlockECalculatorController.L9) {
            return Levels.L9;
        }
        NovaEngineeringCore.log.warn("Invalid ECalculator controller level: {}", getParentController());
        return Levels.L4;
    }

    public ECalculatorMEChannel getChannel() {
        return channel;
    }

    public synchronized void updateGUIDataPacket() {
        guiDataDirty = true;
    }

    public PktECalculatorGUIData getGuiDataPacket() {
        if (guiDataDirty || guiDataPacket == null) {
            this.guiDataPacket = new PktECalculatorGUIData(this);
            this.guiDataDirty = false;
        }
        return guiDataPacket;
    }

    public BlockECalculatorController getParentController() {
        return getBlockType() instanceof BlockECalculatorController block ? block : null;
    }

    @Override
    protected Class<? extends Block> getControllerBlock() {
        return BlockECalculatorController.class;
    }

}
