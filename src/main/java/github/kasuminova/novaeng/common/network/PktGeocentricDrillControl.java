package github.kasuminova.novaeng.common.network;

import ae2.core.network.ServerboundPacket;
import github.kasuminova.novaeng.common.container.ContainerGeocentricDrill;
import github.kasuminova.novaeng.common.tile.machine.GeocentricDrillController;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.PacketBuffer;


public class PktGeocentricDrillControl extends ServerboundPacket {

    private Type type;
    private int depth;
    private String accelerateOre;

    public PktGeocentricDrillControl() {
    }

    public PktGeocentricDrillControl(Type type, int depth) {
        this.type = type;
        this.depth = depth;
    }

    public PktGeocentricDrillControl(Type type, String accelerateOre) {
        this.type = type;
        this.accelerateOre = accelerateOre;
    }

    @Override
    protected void read(final ByteBuf buf) {
        type = Type.VALUES[buf.readByte()];
        if (type == Type.SET_TARGET_DEPTH) {
            depth = buf.readShort();
        } else if (type == Type.ADD_ACCELERATE_ORE || type == Type.REMOVE_ACCELERATE_ORE) {
            accelerateOre = new PacketBuffer(buf).readString(Short.MAX_VALUE);
        }
    }

    @Override
    protected void write(final ByteBuf buf) {
        buf.writeByte(type.ordinal());
        if (type == Type.SET_TARGET_DEPTH) {
            buf.writeShort(depth);
        } else if (type == Type.ADD_ACCELERATE_ORE || type == Type.REMOVE_ACCELERATE_ORE) {
            new PacketBuffer(buf).writeString(accelerateOre);
        }
    }

    @Override
    public void handleServer(EntityPlayerMP player) {
        if (player.openContainer instanceof ContainerGeocentricDrill containerGeocentricDrill) {
            GeocentricDrillController drill = containerGeocentricDrill.getOwner();
            switch (this.type) {
                case SET_TARGET_DEPTH -> drill.setTargetDepth(this.depth);
                case ADD_ACCELERATE_ORE -> drill.addAccelerateOre(this.accelerateOre);
                case REMOVE_ACCELERATE_ORE -> drill.removeAccelerateOre(this.accelerateOre);
            }
        }
    }

    public enum Type {
        SET_TARGET_DEPTH,
        ADD_ACCELERATE_ORE,
        REMOVE_ACCELERATE_ORE;

        public static final Type[] VALUES = values();
    }

}
