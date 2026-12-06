package github.kasuminova.novaeng.common.network.packetprofiler;

import ae2.core.network.ServerboundPacket;
import github.kasuminova.novaeng.common.profiler.CPacketProfilerData;
import github.kasuminova.novaeng.common.profiler.CPacketProfilerDataProcessor;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

import java.util.UUID;

public class PktCProfilerReply extends ServerboundPacket {

    private UUID eventId = null;
    private CPacketProfilerData reply = null;

    public PktCProfilerReply() {
    }

    public PktCProfilerReply(final UUID eventId, final CPacketProfilerData reply) {
        this.eventId = eventId;
        this.reply = reply;
    }

    @Override
    protected void read(final ByteBuf buf) {
        eventId = new UUID(buf.readLong(), buf.readLong());
        reply = CPacketProfilerData.readFromBuffer(buf);
    }

    @Override
    protected void write(final ByteBuf buf) {
        buf.writeLong(eventId.getMostSignificantBits());
        buf.writeLong(eventId.getLeastSignificantBits());
        reply.writeToBuffer(buf);
    }

    @Override
    public void handleServer(EntityPlayerMP player) {
        UUID eventId = this.eventId;
        CPacketProfilerData reply = this.reply;
        CPacketProfilerDataProcessor.INSTANCE.receive(eventId, player.getGameProfile(), reply);
    }

}
