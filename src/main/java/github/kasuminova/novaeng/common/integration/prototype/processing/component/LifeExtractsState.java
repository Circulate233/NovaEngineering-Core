package github.kasuminova.novaeng.common.integration.prototype.processing.component;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import github.kasuminova.novaeng.common.integration.prototype.processing.controller.BloodAltarController;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

/**
 * Recipe ticks never rescan controller slots.
 */
public final class LifeExtractsState {
    public static final ComponentType<MachineInstance, LifeExtractsState> TYPE =
        new ComponentType<>(id("life_extracts_altar/state"), _ -> new LifeExtractsState(), ObjectLists.emptyList());
    public static final MachineComponentCodec<LifeExtractsState> CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, LifeExtractsState state) {
            var saved = new NBTTagCompound();
            saved.setBoolean("Mode", state.mode);
            return saved;
        }

        @Override
        public LifeExtractsState restore(MachineInstance owner, LifeExtractsState state, NBTTagCompound saved) {
            state.mode = saved.getBoolean("Mode");
            return state;
        }
    };
    private static final ResourceLocation AGONIZER = new ResourceLocation("deepmoblearningbm", "digital_agonizer");
    private static final ResourceLocation COORDINATE_CARD = id("zbk");
    private final GenericStack[] slots = new GenericStack[6];
    private boolean agonizer;
    private @Nullable BlockPos binding;
    private boolean mode;

    public static LifeExtractsState get(MachineInstance machine) {
        return machine.components().get(TYPE);
    }

    public static void loaded(MachineInstance machine) {
        var state = get(machine);
        var inventory = machine.controllerInventory();
        for (int slot = 0; slot < state.slots.length; slot++) state.slots[slot] = inventory.getStack(slot);
        state.refresh();
    }

    public static void changed(MachineInstance machine, int slot) {
        var state = get(machine);
        state.slots[slot] = machine.controllerInventory().getStack(slot);
        state.refresh();
    }

    private void refresh() {
        agonizer = false;
        binding = null;
        for (var stack : slots) {
            if (stack == null || !(stack.what() instanceof AEItemKey key)) continue;
            var item = key.getReadOnlyStack();
            var registry = item.getItem().getRegistryName();
            if (AGONIZER.equals(registry)) agonizer = true;
            if (binding == null && COORDINATE_CARD.equals(registry)) {
                var tag = item.getTagCompound();
                if (tag != null && tag.hasKey("binding"))
                    binding = new BlockPos(tag.getInteger("x"), tag.getInteger("y"), tag.getInteger("z"));
            }
            if (agonizer && binding != null) return;
        }
    }

    public boolean ready() {
        return agonizer && binding != null;
    }

    public @Nullable BloodAltarController altar(MachineInstance machine) {
        var lifecycle = machine.lifecycle();
        return lifecycle == null || binding == null ? null : BloodAltarController.find(lifecycle.host().world(), binding);
    }

    public boolean mode() {
        return mode;
    }

    public void running() {
        mode = true;
    }
}
