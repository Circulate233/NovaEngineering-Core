package github.kasuminova.novaeng.common.tile.ecotech;

import ae2.api.features.IPlayerRegistry;
import ae2.api.networking.GridFlags;
import ae2.api.networking.GridHelper;
import ae2.api.networking.IManagedGridNode;
import ae2.me.helpers.IGridConnectedTile;
import ae2.me.helpers.TileNodeListener;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;

import java.util.EnumSet;
import java.util.function.Consumer;

/**
 * Owns an in-world node for the lifetime of an assembled multiblock.
 */
public final class EGridConnection<T extends TileEntity & IGridConnectedTile> {
    private final T host;
    private final Consumer<IManagedGridNode> registerServices;
    private IManagedGridNode node;
    private int pendingOwner = -1;
    private NBTTagCompound saved = new NBTTagCompound();

    public EGridConnection(T host, Consumer<IManagedGridNode> registerServices) {
        this.host = host;
        this.registerServices = registerServices;
        this.node = newNode();
    }

    private IManagedGridNode newNode() {
        IManagedGridNode result = GridHelper.createManagedNode(host, TileNodeListener.INSTANCE)
                                            .setInWorldNode(true).setTagName("channel").setExposedOnSides(EnumSet.allOf(EnumFacing.class))
                                            .setFlags(GridFlags.REQUIRE_CHANNEL, GridFlags.DENSE_CAPACITY).setIdlePowerUsage(1);
        registerServices.accept(result);
        return result;
    }

    public IManagedGridNode node() {
        return node;
    }

    public void setOwner(EntityPlayer player) {
        if (player instanceof EntityPlayerMP serverPlayer) {
            if (node.isReady()) node.setOwningPlayer(serverPlayer);
            else pendingOwner = IPlayerRegistry.getPlayerId(serverPlayer);
            host.markDirty();
        }
    }

    public void connect(ItemStack visual) {
        if (host.getWorld().isRemote || node.isReady()) return;
        node.setVisualRepresentation(visual);
        var pending = node;
        GridHelper.onFirstTick(host, tile -> {
            if (node == pending && !pending.isReady() && !tile.isInvalid()) {
                pending.create(tile.getWorld(), tile.getPos());
                if (pendingOwner >= 0) {
                    pending.setOwningPlayerId(pendingOwner);
                    pendingOwner = -1;
                }
            }
        });
    }

    public void disconnect() {
        if (node.isReady()) node.saveToNBT(saved);
        node.destroy();
        node = newNode();
        node.loadFromNBT(saved);
    }

    public void read(NBTTagCompound tag) {
        pendingOwner = tag.hasKey("pendingOwner") ? tag.getInteger("pendingOwner") : -1;
        saved = tag.getCompoundTag("gridConnection");
        node.loadFromNBT(saved);
    }

    public void write(NBTTagCompound tag) {
        node.saveToNBT(saved);
        if (pendingOwner >= 0) tag.setInteger("pendingOwner", pendingOwner);
        tag.setTag("gridConnection", saved.copy());
    }
}
