package github.kasuminova.novaeng.common.tile.ecotech.ecalculator;

import github.kasuminova.novaeng.common.ecalculator.ECPUCluster;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.fml.common.FMLCommonHandler;

import javax.annotation.Nonnull;
import java.util.List;

public class ECalculatorThreadCore extends ECalculatorPart {

    private static final ThreadLocal<Boolean> WRITE_CPU_NBT = ThreadLocal.withInitial(() -> true);

    protected final ObjectArrayList<ECPUCluster> cpus = new ObjectArrayList<>();
    private final List<ECPUCluster> cpuView = ObjectLists.unmodifiable(cpus);
    protected int threads = 0;
    protected int maxThreads = 0;
    protected int maxHyperThreads = 0;
    private NBTTagList pendingClusters;

    public ECalculatorThreadCore() {
    }

    public ECalculatorThreadCore(final int maxThreads, final int maxHyperThreads) {
        this.maxThreads = maxThreads;
        this.maxHyperThreads = maxHyperThreads;
    }

    public List<ECPUCluster> getCpus() {
        return cpuView;
    }

    public boolean hasNormalThread() {
        return cpus.size() < maxThreads;
    }

    public void addCPU(ECPUCluster cpu) {
        cpus.add(cpu);
        markForUpdateSync();
    }

    public boolean releaseFinishedJobs() {
        boolean released = cpus.removeIf(cpu -> {
            if (cpu.isBusy() || !cpu.craftingLogic.getInventory().list.isEmpty()) return false;
            cpu.destroy();
            return true;
        });
        if (released) markForUpdateSync();
        return released;
    }

    public boolean canAddCPU() {
        return cpus.size() < (maxThreads + maxHyperThreads);
    }

    /**
     * Client side only.
     */
    public int getThreads() {
        return threads;
    }

    public int getMaxThreads() {
        return maxThreads;
    }

    public int getMaxHyperThreads() {
        return maxHyperThreads;
    }

    public void onBlockDestroyed() {
        cpus.forEach(ECPUCluster::destroy);
        cpus.clear();
        if (partController != null) partController.onClusterChanged();
    }

    public long getUsedStorage() {
        if (cpus.isEmpty()) {
            return 0L;
        }
        long total = 0;
        final Object[] cpuArray = cpus.elements();
        for (int index = 0, size = cpus.size(); index < size; index++) {
            total += ((ECPUCluster) cpuArray[index]).getAvailableStorage();
        }
        return total;
    }

    @Nonnull
    @Override
    public SPacketUpdateTileEntity getUpdatePacket() {
        try {
            WRITE_CPU_NBT.set(false);
            return super.getUpdatePacket();
        } finally {
            WRITE_CPU_NBT.set(true);
        }
    }

    @Nonnull
    @Override
    public NBTTagCompound getUpdateTag() {
        try {
            WRITE_CPU_NBT.set(false);
            return super.getUpdateTag();
        } finally {
            WRITE_CPU_NBT.set(true);
        }
    }

    @Override
    public void readCustomNBT(final NBTTagCompound compound) {
        super.readCustomNBT(compound);

        if (compound.hasKey("maxClusterCount")) {
            this.maxThreads = compound.getByte("maxClusterCount");
        }
        if (compound.hasKey("maxClusterCountHyperThread")) {
            this.maxHyperThreads = compound.getByte("maxClusterCountHyperThread");
        }
        this.threads = compound.getByte("threads");

        if (compound.hasKey("clusters")) readCPUNBT(compound);
        updateContainingBlockInfo();
    }

    public void readCPUNBT(final NBTTagCompound compound) {
        var clusters = compound.getTagList("clusters", Constants.NBT.TAG_COMPOUND);
        if (world == null) {
            pendingClusters = clusters;
        } else if (!world.isRemote) {
            restoreClusters(clusters);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (!world.isRemote && pendingClusters != null) restoreClusters(pendingClusters);
        pendingClusters = null;
    }

    private void restoreClusters(NBTTagList clustersTag) {
        cpus.forEach(ECPUCluster::destroy);
        cpus.clear();
        for (int i = 0; i < clustersTag.tagCount(); i++) {
            NBTTagCompound clusterTag = clustersTag.getCompoundTagAt(i);

            ECPUCluster cluster = new ECPUCluster(this);
            long overhead = clusterTag.getLong("usedExtraStorage");
            cluster.attach(this, clusterTag.getLong("availableStorage") - overhead, overhead);
            cluster.readFromNBT(clusterTag);
            cpus.add(cluster);
        }
    }

    @Override
    public void writeCustomNBT(final NBTTagCompound compound) {
        super.writeCustomNBT(compound);

        compound.setByte("maxClusterCount", (byte) maxThreads);
        compound.setByte("maxClusterCountHyperThread", (byte) maxHyperThreads);
        compound.setByte("threads", (byte) this.cpus.size());

        if (FMLCommonHandler.instance().getEffectiveSide().isClient() || (FMLCommonHandler.instance().getEffectiveSide().isServer() && WRITE_CPU_NBT.get())) {
            writeCPUNBT(compound);
        }
    }

    public void writeCPUNBT(final NBTTagCompound compound) {
        if (pendingClusters != null) {
            compound.setTag("clusters", pendingClusters.copy());
            return;
        }
        final NBTTagList clustersTag = new NBTTagList();
        cpus.forEach(cluster -> {
            NBTTagCompound clusterTag = new NBTTagCompound();
            cluster.writeToNBT(clusterTag);
            clusterTag.setLong("availableStorage", cluster.getAvailableStorage());
            clusterTag.setLong("usedExtraStorage", cluster.getExtraBytes());
            clustersTag.appendTag(clusterTag);
        });
        compound.setTag("clusters", clustersTag);
    }

    @Override
    public void onDisassembled() {
        super.onDisassembled();
        markForUpdateSync();
    }

    @Override
    public void onAssembled() {
        super.onAssembled();
        markForUpdateSync();
    }

}
