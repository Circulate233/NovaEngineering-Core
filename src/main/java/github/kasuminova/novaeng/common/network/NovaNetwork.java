package github.kasuminova.novaeng.common.network;

import ae2.core.network.AppEngPayloadHandler;
import ae2.core.network.ClientboundPacket;
import ae2.core.network.ServerboundPacket;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public final class NovaNetwork {

    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(Tags.MOD_ID);
    // IDs 0 and 1 were used by removed packets. Keep subsequent IDs stable.
    private static int nextPacketId = 2;

    private NovaNetwork() {
    }

    public static void init() {
        registerClientbound(PktCellDriveStatusUpdate.class);
        registerClientbound(PktEStorageGUIData.class);
        registerClientbound(PktEFabricatorWorkerStatusUpdate.class);
        registerClientbound(PktEFabricatorGUIData.class);
        registerClientbound(PktEFabricatorPatternSearchGUIUpdate.class);
        nextPacketId++; // Keep ID 7 reserved for the removed profiler request.
        registerClientbound(PktECalculatorGUIData.class);
        registerClientbound(PktMouseItemUpdate.class);
        registerServerbound(PktItemDisplay.class);
        registerServerbound(PktEFabricatorGUIAction.class);
        registerServerbound(PktEFabricatorPatternSearchGUIAction.class);
    }

    private static <T extends ClientboundPacket> void registerClientbound(Class<T> type) {
        CHANNEL.registerMessage(new AppEngPayloadHandler.Client<>(), type, nextPacketId++, Side.CLIENT);
    }

    private static <T extends ServerboundPacket> void registerServerbound(Class<T> type) {
        CHANNEL.registerMessage(new AppEngPayloadHandler.Server<>(), type, nextPacketId++, Side.SERVER);
    }

    public static void sendToClient(EntityPlayerMP player, ClientboundPacket packet) {
        CHANNEL.sendTo(packet, player);
    }

    public static void sendToServer(ServerboundPacket packet) {
        CHANNEL.sendToServer(packet);
    }

    public static void sendToTracking(TileEntity source, ClientboundPacket packet) {
        BlockPos pos = source.getPos();
        CHANNEL.sendToAllTracking(packet, new NetworkRegistry.TargetPoint(source.getWorld().provider.getDimension(),
            pos.getX(), pos.getY(), pos.getZ(), 0));
    }
}
