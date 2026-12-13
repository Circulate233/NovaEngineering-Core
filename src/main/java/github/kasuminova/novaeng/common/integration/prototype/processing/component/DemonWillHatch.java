package github.kasuminova.novaeng.common.integration.prototype.processing.component;

import WayofTime.bloodmagic.core.RegistrarBloodMagicItems;
import WayofTime.bloodmagic.item.soul.ItemSoulGem;
import WayofTime.bloodmagic.soul.EnumDemonWillType;
import WayofTime.bloodmagic.soul.IDemonWill;
import WayofTime.bloodmagic.soul.IDemonWillGem;
import ae2.tile.AEBaseTile;
import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.structure.StructureComponentProvider;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

public final class DemonWillHatch extends AEBaseTile implements StructureComponentProvider {
    public static final double CAPACITY = 100_000_000;
    public static final ComponentType<MachineInstance, DemonWillHatch> PORT =
        new ComponentType<>(id("demon_will_hatch"), _ -> {
            throw new UnsupportedOperationException("Demon will hatches are discovered in the structure");
        }, ObjectLists.emptyList());
    private static final EnumDemonWillType[] WILL_TYPES = EnumDemonWillType.values();
    private final List<Entry<?>> ports = ObjectLists.singleton(new Entry<>(PORT, "will", this));
    private final WillSlot input = new WillSlot(true);
    private final WillSlot charge = new WillSlot(false);
    private volatile double will;
    private boolean updating;

    private static EnumDemonWillType typeOf(IDemonWillGem gem, ItemStack stack) {
        if (gem instanceof ItemSoulGem soulGem) return soulGem.getCurrentType(stack);
        for (var type : WILL_TYPES) {
            if (gem.getWill(type, stack) > 0) return type;
        }
        return EnumDemonWillType.DEFAULT;
    }

    @Override
    public List<Entry<?>> createStructureComponents(Context context) {
        return ports;
    }

    public double will() {
        return will;
    }

    public void setWill(double amount) {
        will = amount;
        markDirty();
    }

    public ItemStackHandler input() {
        return input;
    }

    public ItemStackHandler charge() {
        return charge;
    }

    public boolean available() {
        return !isInvalid() && world != null && world.isBlockLoaded(pos) && world.getTileEntity(pos) == this;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        transfer();
    }

    public void transfer() {
        if (updating || world == null || world.isRemote) return;
        updating = true;
        try {
            fillGem();
            drainInput();
            if (fillGem()) drainInput();
        } finally {
            updating = false;
        }
    }

    private void drainInput() {
        var stack = input.getStackInSlot(0);
        if (stack.isEmpty()) return;
        if (stack.getItem() instanceof IDemonWillGem gem) {
            var type = typeOf(gem, stack);
            double amount = gem.getWill(type, stack);
            if (!(amount > 0)) return;
            double drained = takeIntoStorage(amount, true);
            if (drained > 0) {
                var empty = stack.copy();
                gem.setWill(type, empty, drained == amount ? 0 : amount - drained);
                input.setStackInSlot(0, empty);
            }
            return;
        }
        double amount;
        if (stack.getItem() instanceof IDemonWill source) amount = source.getWill(stack);
        else if (stack.getItem() == RegistrarBloodMagicItems.ITEM_DEMON_CRYSTAL) amount = 50;
        else return;
        if (amount == 0 || takeIntoStorage(amount, false) > 0) input.setStackInSlot(0, ItemStack.EMPTY);
    }

    private double takeIntoStorage(double amount, boolean partial) {
        if (!(amount > 0)) return 0;
        if (Double.isInfinite(will)) return amount;
        if (Double.isInfinite(amount)) {
            setWill(amount);
            return amount;
        }
        double room = CAPACITY - will;
        if (!partial && amount > room) return 0;
        double accepted = Math.min(amount, room);
        if (accepted > 0) setWill(will + accepted);
        return accepted;
    }

    private boolean fillGem() {
        var stack = charge.getStackInSlot(0);
        if (will == 0 || stack.isEmpty() || !(stack.getItem() instanceof IDemonWillGem gem)) return false;
        var type = typeOf(gem, stack);
        double stored = gem.getWill(type, stack);
        double amount = Math.min(will, gem.getMaxWill(type, stack) - stored);
        if (!(amount > 0)) return false;
        var filled = stack.copy();
        gem.setWill(type, filled, stored + amount);
        setWill(will - amount);
        charge.setStackInSlot(0, filled);
        return true;
    }

    @Override
    public boolean hasCapability(@NotNull Capability<?> capability, @Nullable EnumFacing side) {
        return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(capability, side);
    }

    @Override
    public <T> @Nullable T getCapability(@NotNull Capability<T> capability, @Nullable EnumFacing side) {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
            return CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(input);
        }
        return super.getCapability(capability, side);
    }

    @Override
    public void saveAdditional(@NotNull NBTTagCompound tag) {
        super.saveAdditional(tag);
        tag.setDouble("DemonWill", will);
        tag.setTag("Input", input.getStackInSlot(0).serializeNBT());
        tag.setTag("Charge", charge.getStackInSlot(0).serializeNBT());
    }

    @Override
    public void loadTag(@NotNull NBTTagCompound tag) {
        super.loadTag(tag);
        double stored = tag.getDouble("DemonWill");
        will = stored > 0 ? stored : 0;
        updating = true;
        try {
            input.setStackInSlot(0, new ItemStack(tag.getCompoundTag("Input")));
            charge.setStackInSlot(0, new ItemStack(tag.getCompoundTag("Charge")));
        } finally {
            updating = false;
        }
    }

    private final class WillSlot extends ItemStackHandler {
        private final boolean acceptsSources;

        private WillSlot(boolean acceptsSources) {
            super(1);
            this.acceptsSources = acceptsSources;
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            var item = stack.getItem();
            return item instanceof IDemonWillGem
                || acceptsSources && (item instanceof IDemonWill || item == RegistrarBloodMagicItems.ITEM_DEMON_CRYSTAL);
        }

        @Override
        public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            return isItemValid(slot, stack) ? super.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            if (updating) return;
            markDirty();
            transfer();
        }
    }
}
