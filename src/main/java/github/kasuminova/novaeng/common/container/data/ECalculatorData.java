package github.kasuminova.novaeng.common.container.data;

import ae2.api.stacks.GenericStack;
import github.kasuminova.novaeng.common.block.ecotech.ecalculator.prop.Levels;
import github.kasuminova.novaeng.common.tile.ecotech.ecalculator.ECalculatorController;
import github.kasuminova.novaeng.common.tile.ecotech.ecalculator.ECalculatorThreadCore;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.network.PacketBuffer;

import java.util.List;

public record ECalculatorData(long totalStorage, long usedMemory, long usedExtraStorage, int accelerators,
                              double idlePower,
                              List<ThreadCoreData> threadCores, List<ECPUData> ecpuList) {

    public static ECalculatorData from(final ECalculatorController controller) {
        final long totalStorage = controller.getTotalBytes();
        final int accelerators = controller.getSharedParallelism();
        final List<ECalculatorThreadCore> threadCores = controller.getThreadCores();
        final List<ThreadCoreData> dataList = new ObjectArrayList<>();
        var jobs = new ObjectArrayList<ECPUData>();
        long overhead = 0;
        for (var core : threadCores) {
            int hyperThreads = 0;
            for (var cpu : core.getCpus()) {
                overhead += cpu.getExtraBytes();
                if (cpu.getExtraBytes() > 0) hyperThreads++;
                var output = cpu.craftingLogic.getFinalJobOutput();
                if (output != null) jobs.add(new ECPUData(output, cpu.getAvailableStorage()));
            }
            dataList.add(new ThreadCoreData(core.getControllerLevel(), core.getCpus().size() - hyperThreads,
                hyperThreads, core.getMaxThreads(), core.getMaxHyperThreads()));
        }
        var channel = controller.getChannel();
        var node = channel == null ? null : channel.getGridNode();
        return new ECalculatorData(totalStorage, controller.getUsedBytes() - overhead, overhead, accelerators,
            node == null ? 0 : node.getIdlePowerUsage(), dataList, jobs);
    }

    public static ECalculatorData read(final ByteBuf buf) {
        long totalStorage = buf.readLong();
        long usedMemory = buf.readLong();
        long usedExtraStorage = buf.readLong();
        int accelerators = buf.readInt();
        double idlePower = buf.readDouble();
        int threadCoreSize = buf.readInt();
        List<ThreadCoreData> threadCores = new ObjectArrayList<>();
        if (threadCoreSize > 0) {
            for (int i = 0; i < threadCoreSize; i++) {
                Levels type = Levels.byOrdinal(buf.readByte());
                int threads = buf.readByte();
                int hyperThreads = buf.readByte();
                int maxThreads = buf.readByte();
                int maxHyperThreads = buf.readByte();
                threadCores.add(new ThreadCoreData(type, threads, hyperThreads, maxThreads, maxHyperThreads));
            }
        }
        int ecpuSize = buf.readInt();
        List<ECPUData> ecpuList = new ObjectArrayList<>();
        if (ecpuSize > 0) {
            for (int i = 0; i < ecpuSize; i++) {
                ecpuList.add(new ECPUData(GenericStack.readBuffer(new PacketBuffer(buf)), buf.readLong()));
            }
        }
        return new ECalculatorData(totalStorage, usedMemory, usedExtraStorage, accelerators, idlePower, threadCores, ecpuList);
    }

    public void write(final ByteBuf buf) {
        buf.writeLong(totalStorage);
        buf.writeLong(usedMemory);
        buf.writeLong(usedExtraStorage);
        buf.writeInt(accelerators);
        buf.writeDouble(idlePower);
        buf.writeInt(threadCores.size());
        threadCores.forEach(threadCore -> {
            buf.writeByte(threadCore.type.ordinal());
            buf.writeByte(threadCore.threads);
            buf.writeByte(threadCore.hyperThreads);
            buf.writeByte(threadCore.maxThreads);
            buf.writeByte(threadCore.maxHyperThreads);
        });
        buf.writeInt(ecpuList.size());
        ecpuList.forEach(ecpu -> {
            GenericStack.writeBuffer(ecpu.crafting, new PacketBuffer(buf));
            buf.writeLong(ecpu.usedMemory);
        });
    }

    public record ECPUData(GenericStack crafting, long usedMemory) {
    }

    public record ThreadCoreData(Levels type, int threads, int hyperThreads, int maxThreads, int maxHyperThreads) {
    }

}
