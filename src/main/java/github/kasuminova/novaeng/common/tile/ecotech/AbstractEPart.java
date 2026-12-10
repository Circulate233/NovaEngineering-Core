package github.kasuminova.novaeng.common.tile.ecotech;

import ae2.tile.AEBaseTile;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public abstract class AbstractEPart<C extends EPartController<?>> extends AEBaseTile implements EPart<C> {

    protected C partController = null;

    @Nullable
    public C getController() {
        return partController;
    }

    public void setController(final EPartController<?> storageController) {
        this.partController = (C) storageController;
    }

    public void onAssembled() {
    }

    public void onDisassembled() {
    }

    @Override
    protected void onChunkUnloaded() {
        super.onChunkUnloaded();
        if (partController != null) {
            partController.disassemble();
        }
    }

    @Override
    protected void setRemoved() {
        super.setRemoved();
        if (partController != null) {
            partController.disassemble();
        }
    }

    @Override
    public boolean shouldRefresh(@Nonnull final World world, @Nonnull final BlockPos pos, final IBlockState oldState, final IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    public void readCustomNBT(final NBTTagCompound compound) {

    }

    public void writeCustomNBT(NBTTagCompound tag) {
    }

    @Override
    public void loadTag(NBTTagCompound tag) {
        super.loadTag(tag);
        readCustomNBT(tag);
    }

    @Override
    public void saveAdditional(NBTTagCompound tag) {
        super.saveAdditional(tag);
        writeCustomNBT(tag);
    }

    @Override
    protected void writeToStream(ByteBuf data) {
        super.writeToStream(data);
        var tag = new NBTTagCompound();
        writeCustomNBT(tag);
        ByteBufUtils.writeTag(data, tag);
    }

    @Override
    protected boolean readFromStream(ByteBuf data) {
        super.readFromStream(data);
        readCustomNBT(ByteBufUtils.readTag(data));
        return true;
    }

    public void markChunkDirty() {
        if (world == null || world.isRemote) return;
        var chunk = world.getChunkProvider().getLoadedChunk(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk != null) chunk.markDirty();
    }

    public void markNoUpdate() {
        markChunkDirty();
    }

    public void markNoUpdateSync() {
        markNoUpdate();
    }

    public void markForUpdateSync() {
        markNoUpdate();
        markForUpdate();
    }

    /**
     * Refresh client block state to actual state.
     */
    @Override
    @SuppressWarnings("ConstantValue")
    public void updateContainingBlockInfo() {
        super.updateContainingBlockInfo();
        final World world = getWorld();
        if (FMLCommonHandler.instance().getEffectiveSide().isClient() && world != null) {
            final BlockPos pos = this.pos;
            final IBlockState state = world.getBlockState(pos);
            final IBlockState actual = state.getActualState(world, pos);
            world.setBlockState(pos, actual);
        }
    }

}
