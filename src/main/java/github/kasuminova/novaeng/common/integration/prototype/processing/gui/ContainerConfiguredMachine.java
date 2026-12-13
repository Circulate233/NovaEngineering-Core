package github.kasuminova.novaeng.common.integration.prototype.processing.gui;

import ae2.container.AEBaseContainer;
import ae2.container.SlotSemantics;
import ae2.container.guisync.GuiSync;
import ae2.container.slot.AppEngSlot;
import com.circulation.prototype_eng.api.gui.MachineGuiRegistry;
import com.circulation.prototype_eng.api.machine.ControllerInventory;
import com.circulation.prototype_eng.api.machine.MachineControllerHost;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.container.ContainerMachine;
import com.circulation.prototype_eng.container.ControllerGuiInventory;
import com.circulation.prototype_eng.container.MachineGuiSnapshot;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public abstract class ContainerConfiguredMachine extends AEBaseContainer {
    private static final String VIEW = "view";
    private final MachineControllerHost tile;
    private final int processRows;
    private final int controllerSlots;
    private final boolean hasLegacySlot;
    private final @Nullable ControllerGuiInventory inventory;
    @GuiSync(0)
    public MachineGuiSnapshot snapshot = MachineGuiSnapshot.EMPTY;
    @GuiSync(1)
    public ITextComponent info = new TextComponentString("");
    private boolean captureQueued;
    private int offset;
    @GuiSync(2)
    private boolean legacyOccupied;

    protected ContainerConfiguredMachine(InventoryPlayer player, MachineControllerHost tile, int settingsRows,
                                         int controllerSlots, boolean hasLegacySlot) {
        super(player, tile.blockEntity());
        this.tile = tile;
        this.processRows = MachineGuiSnapshot.MAX_ROWS - settingsRows;
        this.controllerSlots = controllerSlots;
        this.hasLegacySlot = hasLegacySlot;
        setGuiTitle(tile.type().displayName().text());
        int slots = controllerSlots + (hasLegacySlot ? 1 : 0);
        inventory = slots == 0 ? null : addControllerSlots(slots);
        addPlayerInventorySlots(216, 172);
        registerClientAction(VIEW, Integer.class, 16, value -> {
            if (value != null && value >= 0 && canInteractWith(getPlayer())) offset = value;
        });
    }

    private ControllerGuiInventory addControllerSlots(int slots) {
        var clientInventory = isClientSide() ? new ControllerInventory(null) : null;
        if (clientInventory != null) clientInventory.setAvailableSlots(slots);
        var wrapper = new ControllerGuiInventory(clientInventory != null ? clientInventory : tile.controllerInventory());
        for (int slot = 0; slot < slots; slot++) {
            int index = slot;
            var nativeSlot = new AppEngSlot(wrapper, slot, ContainerMachine.inventoryX(slot), ContainerMachine.inventoryY(slot)) {
                @Override
                public boolean isSlotEnabled() {
                    return showsControllerSlot(index) && super.isSlotEnabled();
                }

                @Override
                public boolean isItemValid(@NotNull ItemStack stack) {
                    return index < controllerSlots && super.isItemValid(stack);
                }
            };
            addSlotToContainer(nativeSlot, SlotSemantics.STORAGE);
        }
        return wrapper;
    }

    public final boolean showsControllerSlot(int slot) {
        return slot < controllerSlots || hasLegacySlot && slot == controllerSlots && legacyOccupied;
    }

    public final int processRows() {
        return processRows;
    }

    public final void requestView(int value) {
        sendClientAction(VIEW, value);
    }

    protected final void updateConfiguration(Consumer<MachineInstance> update) {
        if (!canInteractWith(getPlayer())) return;
        tile.readGuiAtBoundary(() -> {
            if (getPlayer().openContainer != this || !canInteractWith(getPlayer())) return;
            var machine = tile.machine();
            if (machine == null) return;
            update.accept(machine);
            tile.blockEntity().markDirty();
        });
    }

    @Override
    public void onSlotChange(Slot slot) {
        if (inventory != null && slot.slotNumber < controllerSlots + (hasLegacySlot ? 1 : 0))
            inventory.sendChangeNotification(slot.slotNumber);
        super.onSlotChange(slot);
    }

    @Override
    public void broadcastChanges() {
        if (isServerSide() && !captureQueued && canInteractWith(getPlayer())) {
            captureQueued = true;
            tile.readGuiAtBoundary(() -> {
                try {
                    if (getPlayer().openContainer == this && canInteractWith(getPlayer())) capture();
                } finally {
                    captureQueued = false;
                }
            });
        }
        super.broadcastChanges();
    }

    private void capture() {
        var machine = tile.machine();
        var lifecycle = machine == null ? null : machine.lifecycle();
        snapshot = machine == null || !machine.active()
            ? MachineGuiSnapshot.unavailable(tile.formed(), tile.type().structureId().toString(),
            lifecycle == null ? null : lifecycle.structureMismatchPosition())
            : MachineGuiSnapshot.capture(machine, offset, processRows);
        legacyOccupied = hasLegacySlot && tile.controllerInventory().getStack(controllerSlots) != null;
        info = machine == null ? new TextComponentString("") : captureInfo(machine);
        captureSettings(machine);
    }

    protected abstract void captureSettings(@Nullable MachineInstance machine);

    private ITextComponent captureInfo(MachineInstance machine) {
        var lines = new TextComponentString("");
        var event = new MachineGuiInfoEvent(machine, getPlayer(), line -> {
            if (!lines.getSiblings().isEmpty()) lines.appendText("\n");
            lines.appendSibling(line);
        });
        var type = tile.type();
        type.dispatchEvent(event);
        for (var handler : MachineGuiRegistry.infoHandlers(type.id())) handler.accept(event);
        return lines;
    }
}
