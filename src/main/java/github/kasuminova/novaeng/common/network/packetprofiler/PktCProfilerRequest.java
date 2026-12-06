package github.kasuminova.novaeng.common.network.packetprofiler;

import ae2.core.network.ClientboundPacket;
import github.kasuminova.novaeng.common.network.NovaNetwork;
import github.kasuminova.novaeng.common.profiler.CPacketProfiler;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.UUID;

public class PktCProfilerRequest extends ClientboundPacket {

    private UUID eventId = null;
    private int limit = 0;

    public PktCProfilerRequest() {
    }

    public PktCProfilerRequest(final UUID eventId, final int limit) {
        this.eventId = eventId;
        this.limit = limit;
    }

    @Override
    protected void read(final ByteBuf buf) {
        limit = buf.readInt();
        eventId = new UUID(buf.readLong(), buf.readLong());
    }

    @Override
    protected void write(final ByteBuf buf) {
        buf.writeInt(limit);
        buf.writeLong(eventId.getMostSignificantBits());
        buf.writeLong(eventId.getLeastSignificantBits());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleClient(Minecraft minecraft) {
        NovaNetwork.sendToServer(new PktCProfilerReply(eventId, CPacketProfiler.getProfilerData(limit)));
    }

}
