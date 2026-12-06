package github.kasuminova.novaeng.common.network;

import ae2.core.network.ClientboundPacket;
import github.kasuminova.novaeng.common.block.ecotech.estorage.prop.DriveStorageCapacity;
import github.kasuminova.novaeng.common.tile.ecotech.estorage.EStorageCellDrive;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class PktCellDriveStatusUpdate extends ClientboundPacket {

    private BlockPos pos = null;
    private boolean writing;
    private DriveStorageCapacity capacity;

    public PktCellDriveStatusUpdate() {
    }

    public PktCellDriveStatusUpdate(final BlockPos pos, final boolean writing, final DriveStorageCapacity capacity) {
        this.pos = pos;
        this.writing = writing;
        this.capacity = capacity;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleClient(Minecraft minecraft) {
        BlockPos pos = this.pos;
        boolean writing = this.writing;
        if (pos == null) {
            return;
        }

        WorldClient world = minecraft.world;
        if (world == null) {
            return;
        }
        TileEntity te = world.getTileEntity(pos);
        if (!(te instanceof EStorageCellDrive drive)) {
            return;
        }
        drive.applyDisplayState(writing, this.capacity);
    }

    @Override
    protected void read(final ByteBuf buf) {
        pos = BlockPos.fromLong(buf.readLong());
        writing = buf.readBoolean();
        capacity = DriveStorageCapacity.values()[buf.readUnsignedByte()];
    }

    @Override
    protected void write(final ByteBuf buf) {
        buf.writeLong(pos.toLong());
        buf.writeBoolean(writing);
        buf.writeByte(capacity.ordinal());
    }

}
