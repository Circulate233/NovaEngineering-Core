package github.kasuminova.novaeng.common.network;

import ae2.core.network.ClientboundPacket;
import github.kasuminova.novaeng.common.block.ecotech.efabricator.prop.WorkerStatus;
import github.kasuminova.novaeng.common.tile.ecotech.efabricator.EFabricatorWorker;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class PktEFabricatorWorkerStatusUpdate extends ClientboundPacket {

    private BlockPos pos = null;
    private WorkerStatus status = null;

    public PktEFabricatorWorkerStatusUpdate() {
    }

    public PktEFabricatorWorkerStatusUpdate(final BlockPos pos, final WorkerStatus status) {
        this.pos = pos;
        this.status = status;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleClient(Minecraft minecraft) {
        BlockPos pos = this.pos;
        WorkerStatus status = this.status;
        if (pos == null) {
            return;
        }

        WorldClient world = minecraft.world;
        if (world == null) {
            return;
        }
        TileEntity te = world.getTileEntity(pos);
        if (!(te instanceof EFabricatorWorker worker)) {
            return;
        }
        worker.setStatus(status);
        worker.markForUpdate();
    }

    @Override
    protected void read(final ByteBuf buf) {
        pos = BlockPos.fromLong(buf.readLong());
        status = WorkerStatus.values()[buf.readUnsignedByte()];
    }

    @Override
    protected void write(final ByteBuf buf) {
        buf.writeLong(pos.toLong());
        buf.writeByte(status.ordinal());
    }

}
