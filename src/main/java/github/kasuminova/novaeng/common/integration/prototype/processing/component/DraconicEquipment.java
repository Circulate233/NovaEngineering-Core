package github.kasuminova.novaeng.common.integration.prototype.processing.component;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import com.circulation.prototype_eng.api.machine.event.ControllerInventoryEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import org.jetbrains.annotations.Nullable;

public final class DraconicEquipment {
    private final int[] slots = new int[2];

    private static int part(@Nullable GenericStack stack) {
        if (stack == null || !(stack.what() instanceof AEItemKey key)) return 0;
        if (RegistryPackItems.AWAKENED_DRACONIUM_PLASMA_NOZZLE.is(key)) return 1;
        return RegistryPackItems.CHAOSTIC_DRACONIUM_RESONANT_TUBE.is(key) ? 2 : 0;
    }

    public void load(MachineLifecycleEvent.Loaded event) {
        var inventory = event.context().host().controllerInventory();
        slots[0] = part(inventory.getStack(0));
        slots[1] = part(inventory.getStack(1));
    }

    public void update(ControllerInventoryEvent event) {
        int slot = event.slot();
        slots[slot] = part(event.machine().lifecycle().host().controllerInventory().getStack(slot));
    }

    public int level() {
        return switch (slots[0] | slots[1]) {
            case 1 -> 1;
            case 3 -> 2;
            default -> 0;
        };
    }
}
