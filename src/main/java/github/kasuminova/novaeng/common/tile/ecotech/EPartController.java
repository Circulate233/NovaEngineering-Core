package github.kasuminova.novaeng.common.tile.ecotech;

import ae2.api.orientation.BlockOrientation;
import ae2.api.orientation.RelativeSide;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.structure.StructureMatch;
import com.circulation.prototype_eng.machine.ControllerData;
import com.circulation.prototype_eng.machine.MachineControllerBlockEntity;
import github.kasuminova.novaeng.common.integration.prototype.ECOMachines;
import github.kasuminova.novaeng.common.util.EPartMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;

import java.util.function.UnaryOperator;

public abstract class EPartController<P extends EPart<?>> extends MachineControllerBlockEntity {
    protected final EPartMap<P> parts = new EPartMap<>();
    protected boolean assembled;
    private StructureMatch acceptedMatch;
    private boolean neighborsChanged = true;
    private boolean shared;

    protected EPartController() {
    }

    protected EPartController(MachineType type, BlockOrientation orientation) {
        super(type, orientation);
    }

    @Override
    public void transformOrientation(UnaryOperator<BlockOrientation> transformation) {
        super.transformOrientation(current -> {
            var next = transformation.apply(current);
            return next.getSide(RelativeSide.TOP) == EnumFacing.UP
                && next.getSide(RelativeSide.FRONT).getAxis().isHorizontal() ? next : current;
        });
    }

    public final void structureUpdated() {
        neighborsChanged = true;
        var current = machine();
        var match = current == null ? null : current.lifecycle().structureMatch();
        if (!formed() || match == null || checkControllerShared()) {
            disassemble();
            return;
        }
        acceptedMatch = match;
        updateComponents();
        if (!assembled) {
            assembled = true;
            parts.assemble(this);
        }
    }

    /**
     * Returns true when the fabricator has a cooling batch ready to run.
     */
    public final boolean tickECO() {
        if (!formed() || checkControllerShared()) {
            if (assembled) disassemble();
            return false;
        }
        if (!assembled) structureUpdated();
        return assembled && onSyncTick();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        neighborsChanged = true;
        invalidateNeighbors();
    }

    // Both positions are in this controller's chunk. Placement and removal invalidate both ends.
    private void invalidateNeighbors() {
        if (!(world instanceof WorldServer server)) return;
        var chunk = server.getChunkProvider().getLoadedChunk(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk == null) return;
        for (int offset = -2; offset <= 2; offset += 4) {
            if (chunk.getTileEntity(pos.add(0, offset, 0), Chunk.EnumCreateEntityType.CHECK) instanceof EPartController<?> other)
                other.neighborsChanged = true;
        }
    }

    private boolean checkControllerShared() {
        if (neighborsChanged) {
            shared = sharesController(-2) || sharesController(2);
            neighborsChanged = false;
        }
        return shared;
    }

    private boolean sharesController(int offset) {
        return world.getTileEntity(pos.add(0, offset, 0)) instanceof EPartController<?> other
            && other.getControllerBlock() == getControllerBlock();
    }

    protected abstract boolean onSyncTick();

    protected void updateComponents() {
        var previous = new ObjectOpenHashSet<P>();
        parts.forEachPart(previous::add);
        clearParts();
        for (var position : acceptedMatch.allBlocks()) {
            if (!world.isBlockLoaded(position)) continue;
            if (!(world.getTileEntity(position) instanceof AbstractEPart<?> candidate) || !acceptsPart(candidate))
                continue;
            @SuppressWarnings("unchecked") P part = (P) candidate;
            if (part.getController() != null && part.getController() != this) {
                part.getController().disassemble();
            }
            part.setController(this);
            parts.addPart(part);
            onAddPart(part);
            if (!previous.remove(part) && assembled) part.onAssembled();
        }
        for (var removed : previous) {
            removed.setController(null);
            if (assembled) removed.onDisassembled();
        }
    }

    protected abstract boolean acceptsPart(AbstractEPart<?> part);

    protected abstract void onAddPart(P part);

    protected abstract Class<? extends Block> getControllerBlock();

    public void disassemble() {
        assembled = false;
        parts.disassemble();
        clearParts();
        acceptedMatch = null;
    }

    protected void clearParts() {
        parts.clear();
    }

    public int extensionLength() {
        if (acceptedMatch == null) return 0;
        for (var child : acceptedMatch.children()) {
            if (child.structure().id().getPath().endsWith("/extension")) return child.repetitions();
        }
        return 0;
    }

    public EPartMap<P> getParts() {
        return parts;
    }

    public boolean isAssembled() {
        return assembled;
    }

    public boolean isStructureFormed() {
        return formed();
    }

    public void markNoUpdateSync() {
        markDirty();
    }

    public void markChunkDirty() {
        markDirty();
    }

    @Override
    protected void setRemoved() {
        invalidateNeighbors();
        disassemble();
        super.setRemoved();
    }

    @Override
    protected void onChunkUnloaded() {
        disassemble();
        super.onChunkUnloaded();
    }

    @Override
    public void loadTag(NBTTagCompound tag) {
        disassemble();
        if (!tag.hasKey("Machine")) {
            var legacy = new ResourceLocation(tag.getString("parentMachine"));
            var type = ECOMachines.type(legacy.getPath());
            tag = tag.copy();
            tag.setTag("Machine", new ControllerData(type.id(),
                BlockOrientation.get(EnumFacing.byHorizontalIndex(tag.getByte("rotation")), EnumFacing.UP), null).encode());
        }
        super.loadTag(tag);
        readCustomNBT(tag);
    }

    @Override
    public void saveAdditional(NBTTagCompound tag) {
        super.saveAdditional(tag);
        writeCustomNBT(tag);
    }

    protected void readCustomNBT(NBTTagCompound tag) {
    }

    protected void writeCustomNBT(NBTTagCompound tag) {
    }
}
