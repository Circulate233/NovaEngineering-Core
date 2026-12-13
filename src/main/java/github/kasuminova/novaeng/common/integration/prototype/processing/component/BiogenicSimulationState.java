package github.kasuminova.novaeng.common.integration.prototype.processing.component;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.ControllerInventory;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.event.ControllerInventoryEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import mustapelto.deepmoblearning.common.metadata.MetadataManager;
import mustapelto.deepmoblearning.common.util.DataModelHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.common.util.Constants;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

public final class BiogenicSimulationState {
    public static final int SLOT_COUNT = ControllerInventory.CAPACITY;
    public static final ComponentType<MachineInstance, BiogenicSimulationState> TYPE =
        new ComponentType<>(id("biogenic_simulation_computer/state"), _ -> new BiogenicSimulationState(), ObjectLists.emptyList());
    public static final MachineComponentCodec<BiogenicSimulationState> CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, BiogenicSimulationState state) {
            return new NBTTagCompound();
        }

        @Override
        public BiogenicSimulationState restore(MachineInstance owner, BiogenicSimulationState state, NBTTagCompound saved) {
            for (int slot = 0; slot < 4; slot++) {
                if (!saved.hasKey("Model" + slot, Constants.NBT.TAG_COMPOUND)) continue;
                var stack = new ItemStack(saved.getCompoundTag("Model" + slot));
                if (stack.isEmpty()) continue;
                restoreLegacyProgress(stack, saved.getLong("Count" + slot));
                if (state.legacyModels == null) state.legacyModels = new ObjectArrayList<>();
                state.legacyModels.add(new Model(slot, Objects.requireNonNull(AEItemKey.of(stack))));
            }
            return state;
        }
    };

    private final Model[] slots = new Model[SLOT_COUNT];
    private @Nullable ObjectList<Model> legacyModels;
    private @Nullable ObjectList<Model> roster;

    private BiogenicSimulationState() {
    }

    public static BiogenicSimulationState get(MachineInstance machine) {
        return machine.components().get(TYPE);
    }

    public static void loaded(MachineLifecycleEvent.Loaded event) {
        var state = get(event.machine());
        var inventory = event.context().host().controllerInventory();
        // The old controller had no accessible slots. Move its stored models to their corresponding slots.
        if (state.legacyModels != null) {
            for (var model : state.legacyModels) inventory.setStack(model.slot(), new GenericStack(model.key(), 1));
            state.legacyModels = null;
        }
        for (int slot = 0; slot < SLOT_COUNT; slot++) state.refresh(slot, inventory.getStack(slot));
    }

    public static void changed(ControllerInventoryEvent event) {
        var machine = event.machine();
        int slot = event.slot();
        get(machine).refresh(slot, machine.controllerInventory().getStack(slot));
    }

    public static void gui(MachineGuiInfoEvent event) {
        var models = get(event.machine()).models();
        event.addLine(new TextComponentTranslation("novaeng.biogenic_simulation_computer.gui.models", models.size(), SLOT_COUNT));
        for (var model : models) {
            var stack = model.key().getReadOnlyStack();
            String name = stack.getDisplayName();
            int tier = name.indexOf('(');
            if (tier >= 0) name = name.substring(0, tier).stripTrailing();
            event.addLine(new TextComponentTranslation("novaeng.biogenic_simulation_computer.gui.model", model.slot() + 1, name));
            event.addLine(new TextComponentTranslation("novaeng.biogenic_simulation_computer.gui.iterations",
                DataModelHelper.getTotalSimulationCount(stack)));
        }
    }

    private static void restoreLegacyProgress(ItemStack model, long savedCount) {
        int tier = DataModelHelper.getTier(model);
        int data = DataModelHelper.getCurrentTierDataCount(model);
        long oldBase = tier <= 1 ? 32L * tier : 32L + 10_000L * (tier - 1);
        long earned = Math.clamp(savedCount - oldBase - data, 0, Integer.MAX_VALUE);
        if (earned > 0) advance(model, (int) earned);
    }

    public static void advance(ItemStack model, int earned) {
        int tier = DataModelHelper.getTier(model);
        long progress = (long) DataModelHelper.getCurrentTierDataCount(model) + earned;
        while (!DataModelHelper.isMaxTier(model)) {
            int required = DataModelHelper.getTierRequiredData(model);
            if (progress < required) break;
            progress -= required;
            tier = MetadataManager.getNextDataModelTier(tier);
            DataModelHelper.setTierLevel(model, tier);
        }
        DataModelHelper.setCurrentTierDataCount(model, (int) Math.min(progress, Integer.MAX_VALUE));
        long simulations = (long) DataModelHelper.getTotalSimulationCount(model) + earned;
        DataModelHelper.setTotalSimulationCount(model, (int) Math.min(simulations, Integer.MAX_VALUE));
    }

    public ObjectList<Model> models() {
        if (roster == null) {
            var installed = new ObjectArrayList<Model>();
            for (var model : slots) {
                if (model != null) installed.add(model);
            }
            roster = installed;
        }
        return roster;
    }

    private void refresh(int slot, @Nullable GenericStack stack) {
        var model = stack != null && stack.what() instanceof AEItemKey key
            && DataModelHelper.getDataModelMetadata(key.getReadOnlyStack()).isPresent() ? new Model(slot, key) : null;
        if (Objects.equals(slots[slot], model)) return;
        slots[slot] = model;
        roster = null;
    }

    public record Model(int slot, AEItemKey key) {
        public boolean initial() {
            return DataModelHelper.getTier(key.getReadOnlyStack()) == 0;
        }
    }
}
