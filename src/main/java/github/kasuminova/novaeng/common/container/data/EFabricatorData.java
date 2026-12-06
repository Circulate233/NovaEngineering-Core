package github.kasuminova.novaeng.common.container.data;

import ae2.api.stacks.GenericStack;
import github.kasuminova.novaeng.common.block.ecotech.efabricator.prop.Levels;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.network.PacketBuffer;

import javax.annotation.Nullable;
import java.util.List;

public record EFabricatorData(int length, boolean overclocked, boolean activeCooling,
                              int maxParallelism,
                              int coolant, int maxCoolant, int hotCoolant, int maxHotCoolant,
                              int energyStored, long totalCrafted,
                              Levels level,
                              List<WorkerStatus> workers) {

    public static EFabricatorData read(final ByteBuf buf) {
        int len = buf.readInt();
        boolean overclocked = buf.readBoolean();
        boolean activeCooling = buf.readBoolean();
        int maxParallelism = buf.readInt();
        int coolant = buf.readInt();
        int maxCoolant = buf.readInt();
        int hotCoolant = buf.readInt();
        int maxHotCoolant = buf.readInt();
        int energyStored = buf.readInt();
        long totalCrafted = buf.readLong();
        Levels level = Levels.VALUES[buf.readByte()];
        List<WorkerStatus> workers = new ObjectArrayList<>(len);
        PacketBuffer payload = new PacketBuffer(buf);
        for (int i = 0; i < len; i++) {
            workers.add(new WorkerStatus(GenericStack.readBuffer(payload), buf.readInt()));
        }
        return new EFabricatorData(len, overclocked, activeCooling, maxParallelism, coolant, maxCoolant, hotCoolant, maxHotCoolant, energyStored, totalCrafted, level, workers);
    }

    public void write(final ByteBuf buf) {
        buf.writeInt(length);
        buf.writeBoolean(overclocked);
        buf.writeBoolean(activeCooling);
        buf.writeInt(maxParallelism);
        buf.writeInt(coolant);
        buf.writeInt(maxCoolant);
        buf.writeInt(hotCoolant);
        buf.writeInt(maxHotCoolant);
        buf.writeInt(energyStored);
        buf.writeLong(totalCrafted);
        buf.writeByte(level.ordinal());
        PacketBuffer payload = new PacketBuffer(buf);
        for (WorkerStatus worker : workers) {
            GenericStack.writeBuffer(worker.crafting, payload);
            buf.writeInt(worker.queueLength);
        }
    }

    public record WorkerStatus(@Nullable GenericStack crafting, int queueLength) {
    }

}
