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
                              double idlePower, double averageMicros,
                              List<ThreadCoreData> threadCores, List<ECPUData> ecpuList) {

    public static ECalculatorData from(final ECalculatorController controller) {
        final long totalStorage = controller.getTotalBytes();
        final int accelerators = controller.getSharedParallelism();
        final List<ECalculatorThreadCore> threadCores = controller.getThreadCores();
        final List<ThreadCoreData> dataList = new ObjectArrayList<>(threadCores.size());
        var jobs = new ObjectArrayList<ECPUData>();
        long overhead = 0;
        double averageMicros = 0;
        for (int coreIndex = 0; coreIndex < threadCores.size(); coreIndex++) {
            final var core = threadCores.get(coreIndex);
            int hyperThreads = 0;
            final var cpus = core.getCpus();
            for (int cpuIndex = 0; cpuIndex < cpus.size(); cpuIndex++) {
                final var cpu = cpus.get(cpuIndex);
                overhead += cpu.getExtraBytes();
                if (cpu.getExtraBytes() > 0) hyperThreads++;
                final var logic = cpu.getECOLogic();
                final double cpuMicros = logic.getAverageMicros();
                averageMicros += cpuMicros;
                var output = cpu.craftingLogic.getFinalJobOutput();
                if (output != null) jobs.add(new ECPUData(output, cpu.getAvailableStorage(),
                    logic.getAverageDispatches(), cpuMicros));
            }
            dataList.add(new ThreadCoreData(core.getControllerLevel(), cpus.size() - hyperThreads,
                hyperThreads, core.getMaxThreads(), core.getMaxHyperThreads()));
        }
        var channel = controller.getChannel();
        var node = channel == null ? null : channel.getGridNode();
        return new ECalculatorData(totalStorage, controller.getUsedBytes() - overhead, overhead, accelerators,
            node == null ? 0 : node.getIdlePowerUsage(), averageMicros, dataList, jobs);
    }

    public static ECalculatorData read(final ByteBuf buf) {
        long totalStorage = buf.readLong();
        long usedMemory = buf.readLong();
        long usedExtraStorage = buf.readLong();
        int accelerators = buf.readInt();
        double idlePower = buf.readDouble();
        double averageMicros = buf.readDouble();
        int threadCoreSize = buf.readInt();
        List<ThreadCoreData> threadCores = new ObjectArrayList<>(threadCoreSize);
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
        List<ECPUData> ecpuList = new ObjectArrayList<>(ecpuSize);
        final PacketBuffer packet = new PacketBuffer(buf);
        if (ecpuSize > 0) {
            for (int i = 0; i < ecpuSize; i++) {
                ecpuList.add(new ECPUData(GenericStack.readBuffer(packet), buf.readLong(), buf.readDouble(), buf.readDouble()));
            }
        }
        return new ECalculatorData(totalStorage, usedMemory, usedExtraStorage, accelerators, idlePower, averageMicros, threadCores, ecpuList);
    }

    public void write(final ByteBuf buf) {
        buf.writeLong(totalStorage);
        buf.writeLong(usedMemory);
        buf.writeLong(usedExtraStorage);
        buf.writeInt(accelerators);
        buf.writeDouble(idlePower);
        buf.writeDouble(averageMicros);
        buf.writeInt(threadCores.size());
        for (int index = 0; index < threadCores.size(); index++) {
            final ThreadCoreData threadCore = threadCores.get(index);
            buf.writeByte(threadCore.type.ordinal());
            buf.writeByte(threadCore.threads);
            buf.writeByte(threadCore.hyperThreads);
            buf.writeByte(threadCore.maxThreads);
            buf.writeByte(threadCore.maxHyperThreads);
        }
        buf.writeInt(ecpuList.size());
        final PacketBuffer packet = new PacketBuffer(buf);
        for (int index = 0; index < ecpuList.size(); index++) {
            final ECPUData ecpu = ecpuList.get(index);
            GenericStack.writeBuffer(ecpu.crafting, packet);
            buf.writeLong(ecpu.usedMemory);
            buf.writeDouble(ecpu.averageDispatches);
            buf.writeDouble(ecpu.averageMicros);
        }
    }

    public record ECPUData(GenericStack crafting, long usedMemory, double averageDispatches, double averageMicros) {
    }

    public record ThreadCoreData(Levels type, int threads, int hyperThreads, int maxThreads, int maxHyperThreads) {
    }

}
