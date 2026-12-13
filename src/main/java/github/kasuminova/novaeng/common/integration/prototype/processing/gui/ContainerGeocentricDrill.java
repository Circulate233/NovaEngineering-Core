package github.kasuminova.novaeng.common.integration.prototype.processing.gui;

import ae2.container.AEBaseContainer;
import ae2.container.SlotSemantics;
import ae2.container.guisync.GuiSync;
import ae2.container.slot.AppEngSlot;
import com.circulation.prototype_eng.api.machine.ControllerInventory;
import com.circulation.prototype_eng.container.ControllerGuiInventory;
import com.circulation.prototype_eng.container.MachineGuiSnapshot;
import github.kasuminova.novaeng.common.integration.prototype.NetworkControllerInfo;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.GeocentricDrillState;
import github.kasuminova.novaeng.common.integration.prototype.processing.controller.GeocentricDrillBlockEntity;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.GeocentricDrillRecipes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;

public final class ContainerGeocentricDrill extends AEBaseContainer {
    private static final String TARGET = "depth", ORE = "ore";
    private final GeocentricDrillBlockEntity tile;
    private final ControllerGuiInventory controllerSlots;
    @GuiSync(0)
    public float depth;
    @GuiSync(1)
    public int targetDepth = GeocentricDrillState.MIN_DEPTH;
    @GuiSync(2)
    public String acceleratedOres = "";
    @GuiSync(3)
    public MachineGuiSnapshot snapshot = MachineGuiSnapshot.EMPTY;
    @GuiSync(4)
    public boolean networkConnected;
    @GuiSync(5)
    public double computeDemand;
    private boolean captureQueued;

    public ContainerGeocentricDrill(GeocentricDrillBlockEntity tile, EntityPlayer player) {
        super(player.inventory, tile);
        this.tile = tile;
        setGuiTitle(tile.type().displayName().text());
        ControllerInventory inventory = isClientSide() ? new ControllerInventory(null) : tile.controllerInventory();
        inventory.setAvailableSlots(6);
        controllerSlots = new ControllerGuiInventory(inventory);
        for (int slot = 0; slot < 6; slot++)
            addSlotToContainer(new AppEngSlot(controllerSlots, slot, 145 + slot % 3 * 18, 180 + slot / 3 * 18), SlotSemantics.STORAGE);
        for (int row = 0; row < 3; row++)
            for (int column = 0; column < 9; column++)
                addSlotToContainer(new Slot(player.inventory, 9 + row * 9 + column, 216 + column * 18, 172 + row * 18),
                    SlotSemantics.PLAYER_INVENTORY);
        for (int column = 0; column < 9; column++)
            addSlotToContainer(new Slot(player.inventory, column, 216 + column * 18, 230), SlotSemantics.PLAYER_HOTBAR);
        registerClientAction(TARGET, Integer.class, 16, value -> {
            if (value == null || !canInteractWith(getPlayer())) return;
            tile.readGuiAtBoundary(() -> {
                var machine = tile.machine();
                if (getPlayer().openContainer != this || machine == null) return;
                GeocentricDrillState.get(machine).setTargetDepth(value);
                tile.markDirty();
            });
        });
        registerClientAction(ORE, String.class, 256, name -> {
            if (name == null || !GeocentricDrillRecipes.ores().containsKey(name) || !canInteractWith(getPlayer()))
                return;
            tile.readGuiAtBoundary(() -> {
                var machine = tile.machine();
                if (getPlayer().openContainer != this || machine == null) return;
                GeocentricDrillState.get(machine).toggleOre(name);
                tile.markDirty();
            });
        });
    }

    public void targetDepth(int value) {
        sendClientAction(TARGET, value);
    }

    public void toggleOre(String value) {
        sendClientAction(ORE, value);
    }

    @Override
    public void onSlotChange(Slot slot) {
        if (slot.slotNumber < 6) controllerSlots.sendChangeNotification(slot.slotNumber);
        super.onSlotChange(slot);
    }

    @Override
    public void broadcastChanges() {
        if (isServerSide() && !captureQueued && canInteractWith(getPlayer())) {
            captureQueued = true;
            tile.readGuiAtBoundary(() -> {
                try {
                    if (getPlayer().openContainer != this || !canInteractWith(getPlayer())) return;
                    var machine = tile.machine();
                    if (machine == null) {
                        snapshot = MachineGuiSnapshot.unavailable(tile.formed(), tile.type().structureId().toString());
                        networkConnected = false;
                        computeDemand = 0;
                        return;
                    }
                    snapshot = MachineGuiSnapshot.capture(machine, 0, 1);
                    var device = machine.networkDevice();
                    networkConnected = device != null && device.allowsNetworkWork();
                    computeDemand = networkConnected ? NetworkControllerInfo.computeDemand(machine) : 0;
                    var state = GeocentricDrillState.get(machine);
                    depth = state.depth();
                    targetDepth = state.targetDepth();
                    acceleratedOres = state.acceleratedNames();
                } finally {
                    captureQueued = false;
                }
            });
        }
        super.broadcastChanges();
    }
}
