package github.kasuminova.novaeng.common.tile.ecotech.efabricator;

import ae2.api.stacks.GenericStack;
import ae2.api.stacks.KeyCounter;
import github.kasuminova.novaeng.common.block.ecotech.efabricator.prop.WorkerStatus;
import github.kasuminova.novaeng.common.network.NovaNetwork;
import github.kasuminova.novaeng.common.network.PktEFabricatorWorkerStatusUpdate;
import github.kasuminova.novaeng.common.util.AEStackDisplay;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.fml.common.FMLCommonHandler;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

public final class EFabricatorWorker extends EFabricatorPart {
    public static final int MAX_ENERGY_CACHE = 500000;
    public static final int MAX_QUEUE_DEPTH = 32;
    public static final int ENERGY_USAGE = 100;
    public static final int COOLANT_USAGE = 5;
    private static final WorkerStatus[] STATUSES = WorkerStatus.values();
    private final CraftingQueue queue = new CraftingQueue();
    private WorkerStatus status = WorkerStatus.OFF;
    private int queueDepth = MAX_QUEUE_DEPTH;
    private double energyCache;
    private long updateTick;

    public CraftingQueue getQueue() {
        return this.queue;
    }

    public WorkerStatus getStatus() {
        return this.status;
    }

    public void setStatus(final WorkerStatus status) {
        this.status = status;
        if (FMLCommonHandler.instance().getEffectiveSide().isServer()) {
            this.markNoUpdateSync();
        }
    }

    public int getQueueDepth() {
        final var controller = this.getController();
        return controller != null && controller.getOverclocked()
            ? controller.getLevel().applyOverclockQueueDepth(this.queueDepth) : this.queueDepth;
    }

    public void setQueueDepth(final int depth) {
        this.queueDepth = depth;
    }

    public double getEnergyCache() {
        return this.energyCache;
    }

    public long getUpdateTick() {
        return this.updateTick;
    }

    public void setUpdateTick(final long tick) {
        this.updateTick = tick;
    }

    public int getRemainingSpace() {
        return this.getQueueDepth() - this.queue.size();
    }

    public int getMaxEnergyCache() {
        return MAX_ENERGY_CACHE;
    }

    public synchronized int doWork() {
        final var controller = this.partController;
        final int coolant = controller.getCoolantCache();
        final int usage = controller.getOverclocked() && !controller.getActiveCooling()
            ? controller.getLevel().applyOverclockEnergyUsage(ENERGY_USAGE) : ENERGY_USAGE;
        int limit = Math.clamp(Math.max(controller.getAvailableParallelism(), 1), 0, queue.size());
        if (controller.getActiveCooling()) limit = Math.min(limit, coolant / COOLANT_USAGE);
        double missing = (double) limit * usage - energyCache;
        if (missing > 0) supplyEnergy(controller.drawPower(missing));
        int completed = queue.finish(Math.min(limit, (int) (energyCache / usage)), controller.getOutputBuffer());
        if (completed > 0) {
            energyCache -= (double) usage * completed;
            if (controller.getActiveCooling()) controller.consumeCoolant(COOLANT_USAGE * completed);
            markChunkDirty();
        }
        return completed;
    }

    public void supplyEnergy(final double energy) {
        if (energy > 0) {
            this.energyCache += energy;
            markChunkDirty();
        }
    }

    public void offerWork(final CraftWork work) {
        this.queue.add(work);
        markChunkDirty();
    }

    public boolean hasWork() {
        return !this.queue.isEmpty();
    }

    public boolean isFull() {
        return this.queue.size() >= this.getQueueDepth();
    }

    @Override
    public void onAssembled() {
        this.updateStatus(true);
        super.onAssembled();
    }

    @Override
    public void onDisassembled() {
        this.updateStatus(true);
        super.onDisassembled();
    }

    public void updateStatus(final boolean force) {
        final long tick = this.getWorld().getTotalWorldTime();
        if (!force && this.status == WorkerStatus.RUN && this.updateTick + 20 >= tick) {
            if (this.hasWork()) {
                this.updateTick = tick;
            }
            return;
        }
        final WorkerStatus next = this.getController() == null ? WorkerStatus.OFF : this.hasWork() ? WorkerStatus.RUN : WorkerStatus.ON;
        if (this.status != next) {
            this.setStatus(next);
        }
        this.updateTick = tick;
    }

    @Override
    public void markNoUpdate() {
        if (FMLCommonHandler.instance().getEffectiveSide().isServer()) {
            NovaNetwork.sendToTracking(this, new PktEFabricatorWorkerStatusUpdate(this.getPos(), this.status));
        }
        super.markNoUpdate();
    }

    @Override
    public void readCustomNBT(final NBTTagCompound tag) {
        this.queue.readFromNBT(tag);
        this.energyCache = tag.getDouble("energyCache");
        this.setStatus(STATUSES[tag.getByte("status")]);
        super.readCustomNBT(tag);
    }

    @Override
    public void writeCustomNBT(final NBTTagCompound tag) {
        this.queue.writeToNBT(tag);
        tag.setDouble("energyCache", this.energyCache);
        tag.setByte("status", (byte) this.status.ordinal());
        super.writeCustomNBT(tag);
    }

    public static final class CraftingQueue {
        private final Deque<CraftWork> queue = new ArrayDeque<>();
        private final Collection<CraftWork> view = Collections.unmodifiableCollection(queue);
        private int size;

        public Collection<CraftWork> getQueue() {
            return view;
        }

        public int size() {
            return this.size;
        }

        public boolean isEmpty() {
            return this.queue.isEmpty();
        }

        public void add(CraftWork work) {
            var last = queue.peekLast();
            if (last != null && last.outputs.equals(work.outputs)) {
                last.size += work.size;
            } else {
                queue.addLast(work);
            }
            size += work.size;
        }

        public int finish(int limit, KeyCounter buffer) {
            int completed = Math.min(size, limit);
            int remaining = completed;
            while (remaining > 0) {
                var work = queue.getFirst();
                int count = Math.min(work.size, remaining);
                for (var output : work.outputs) buffer.add(output.what(), Math.multiplyExact(output.amount(), count));
                remaining -= count;
                work.size -= count;
                if (work.size == 0) queue.removeFirst();
            }
            size -= completed;
            return completed;
        }

        public CraftWork peek() {
            return queue.peek();
        }

        public void writeToNBT(NBTTagCompound tag) {
            var list = new NBTTagList();
            for (var work : queue) {
                var entry = new NBTTagCompound();
                entry.setInteger("count", work.size);
                entry.setTag("outputs", GenericStack.writeList(work.outputs));
                list.appendTag(entry);
            }
            tag.setTag("queue", list);
        }

        public void readFromNBT(NBTTagCompound tag) {
            queue.clear();
            size = 0;
            var list = tag.getTagList("queue", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < list.tagCount(); i++) {
                var entry = list.getCompoundTagAt(i);
                add(new CraftWork(GenericStack.readList(entry.getTagList("outputs", Constants.NBT.TAG_COMPOUND)), entry.getInteger("count")));
            }
        }
    }

    public static final class CraftWork {
        private final List<GenericStack> outputs;
        private int size;

        public CraftWork(List<GenericStack> outputs, int size) {
            if (outputs.isEmpty() || size <= 0) throw new IllegalArgumentException("Empty EFabricator job");
            this.outputs = Collections.unmodifiableList(outputs);
            this.size = size;
        }

        public ItemStack getOutput() {
            return AEStackDisplay.toItemStack(getRemainingOutput());
        }

        public GenericStack getRemainingOutput() {
            GenericStack output = outputs.getFirst();
            return new GenericStack(output.what(), Math.multiplyExact(output.amount(), size));
        }

        public int getSize() {
            return size;
        }
    }
}
