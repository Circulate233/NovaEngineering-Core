package github.kasuminova.novaeng.common.tile.ecotech.ecalculator;

import ae2.api.AECapabilities;
import ae2.api.networking.IGridNodeListener;
import ae2.api.networking.IManagedGridNode;
import ae2.api.networking.crafting.ICraftingCpuProvider;
import ae2.api.networking.events.GridCraftingCpuChange;
import ae2.api.util.AECableType;
import ae2.me.cluster.implementations.CraftingCPUCluster;
import ae2.me.helpers.IGridConnectedTile;
import github.kasuminova.novaeng.common.tile.ecotech.EGridConnection;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

public class ECalculatorMEChannel extends ECalculatorPart implements IGridConnectedTile, ICraftingCpuProvider {
    private final EGridConnection<ECalculatorMEChannel> connection = new EGridConnection<>(this, node -> {
    });

    @Override
    public void onMainNodeStateChanged(IGridNodeListener.State reason) {
        postCPUClusterChangeEvent();
    }

    public void postCPUClusterChangeEvent() {
        getMainNode().ifPresent((grid, node) -> grid.postEvent(new GridCraftingCpuChange(node)));
    }

    @Override
    public List<CraftingCPUCluster> getProvidedCraftingCpus() {
        return partController != null && getMainNode().isActive() ? partController.getClusterList() : List.of();
    }

    @Override
    public void setOwner(EntityPlayer player) {
        connection.setOwner(player);
    }

    @Override
    public IManagedGridNode getMainNode() {
        return connection.node();
    }

    @Override
    public void saveChanges() {
        markChunkDirty();
    }

    @Override
    public AECableType getCableConnectionType(EnumFacing side) {
        return AECableType.DENSE_SMART;
    }

    @Override
    public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing side) {
        return capability == AECapabilities.IN_WORLD_GRID_NODE_HOST || super.hasCapability(capability, side);
    }

    @Override
    public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing side) {
        if (capability == AECapabilities.IN_WORLD_GRID_NODE_HOST)
            return AECapabilities.IN_WORLD_GRID_NODE_HOST.cast(this);
        return super.getCapability(capability, side);
    }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        super.readCustomNBT(tag);
        connection.read(tag);
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        super.writeCustomNBT(tag);
        connection.write(tag);
    }

    @Override
    public void onAssembled() {
        super.onAssembled();
        connection.connect(new ItemStack(partController.getParentController()));
    }

    @Override
    public void onDisassembled() {
        connection.disconnect();
        super.onDisassembled();
    }
}
