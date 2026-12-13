package github.kasuminova.novaeng.common.integration.prototype.processing.component;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.AEKey;
import com.circulation.circulation_networks.api.EnergyAmount;
import com.circulation.circulation_networks.utils.FormatNumberUtils;
import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineControllerHost;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.event.ControllerInventoryEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.event.MachineTickEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.structure.StructureTransform;
import com.meteor.extrabotany.common.item.ModItems;
import github.kasuminova.novaeng.common.integration.prototype.processing.controller.DreamEnergyCoreController;
import github.kasuminova.novaeng.common.tile.TileDreamEnergyPort;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;

import static github.kasuminova.novaeng.common.crafttweaker.util.NovaEngUtils.formatNumber;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

/**
 * The circulation port and recipe transactions use the same exact integer balance.
 */
public final class DreamEnergyState {
    public static final long BASE_TRANSFER = 100_000_000L;
    public static final double MIN_SPEED = .01;
    public static final double MAX_SPEED = 200_000;
    public static final ComponentType<MachineInstance, DreamEnergyState> TYPE =
        new ComponentType<>(id("dream_energy_core/buffer"), _ -> new DreamEnergyState(), ObjectLists.emptyList());
    public static final MachineComponentCodec<DreamEnergyState> CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, DreamEnergyState value) {
            var tag = new NBTTagCompound();
            ((DreamEnergyCoreController) owner).saveEnergy(tag);
            tag.setDouble("Speed", value.speed);
            return tag;
        }

        @Override
        public DreamEnergyState restore(MachineInstance owner, DreamEnergyState value, NBTTagCompound saved) {
            ((DreamEnergyCoreController) owner).restoreEnergy(saved);
            value.speed = saved.hasKey("Speed") ? checkedSpeed(saved.getDouble("Speed")) : 1;
            return value;
        }
    };
    private static final int SAMPLE_INTERVAL = 40;
    private final EnergyAmount[] history = new EnergyAmount[1200 / SAMPLE_INTERVAL];
    private final EnergyAmount average = EnergyAmount.obtain(0);
    private int oldestSample;
    private int sampleCount;
    private int sampleTicks;
    private double speed = 1;
    private long dreamVoidCount;
    private long eternalDreamCount;
    private boolean wireless;

    public static DreamEnergyState get(MachineInstance owner) {
        return owner.components().get(TYPE);
    }

    private static double checkedSpeed(double value) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException("Invalid dream transfer speed");
        return Math.clamp(value, MIN_SPEED, MAX_SPEED);
    }

    public static void inventory(ControllerInventoryEvent event) {
        long delta = event instanceof ControllerInventoryEvent.Insert ? event.amount() : -event.amount();
        get(event.machine()).updateItem(event.key(), delta);
    }

    public static void loaded(MachineLifecycleEvent.Loaded event) {
        var machine = event.machine();
        var state = get(machine);
        for (int i = 0; i < state.history.length; i++) {
            if (state.history[i] == null) state.history[i] = EnergyAmount.obtain(0);
        }
        ((DreamEnergyCoreController) machine).copyEnergy(state.history[0]);
        state.oldestSample = 0;
        state.sampleCount = 1;
        state.sampleTicks = 0;
        state.average.setZero();
        state.dreamVoidCount = 0;
        state.eternalDreamCount = 0;
        var lifecycle = machine.lifecycle();
        var inventory = lifecycle.host().controllerInventory();
        for (int slot = 0; slot < inventory.size(); slot++) {
            var stack = inventory.getStack(slot);
            if (stack != null) state.updateItem(stack.what(), stack.amount());
        }
        bindPort(machine);
    }

    public static void structure(MachineStructureUpdateEvent event) {
        bindPort(event.machine());
    }

    private static void bindPort(MachineInstance machine) {
        var lifecycle = machine.lifecycle();
        var host = lifecycle.host();
        var position = host.identity().controllerPos();
        var tile = host.world().getTileEntity(position);
        var state = get(machine);
        state.wireless = false;
        if (!(tile instanceof MachineControllerHost controller)) return;
        var portPosition = StructureTransform.of(controller.orientation()).applyAt(position, new BlockPos(2, 0, 2));
        if (host.world().getTileEntity(portPosition) instanceof TileDreamEnergyPort port) {
            port.setCtrlPos(position);
            state.wireless = true;
        }
    }

    public static void tick(MachineTickEvent.Normal event) {
        var state = get(event.machine());
        if (++state.sampleTicks < SAMPLE_INTERVAL) return;
        state.sampleTicks = 0;
        long elapsed = (long) SAMPLE_INTERVAL * state.sampleCount;
        ((DreamEnergyCoreController) event.machine()).copyEnergy(state.average);
        state.average.subtract(state.history[state.oldestSample]);
        if (state.sampleCount < state.history.length) {
            state.history[state.sampleCount++].copyFrom(state.history[state.oldestSample]).add(state.average);
        } else {
            state.history[state.oldestSample].add(state.average);
            state.oldestSample = (state.oldestSample + 1) % state.history.length;
        }
        state.average.divide(elapsed);
    }

    public static void gui(MachineGuiInfoEvent event) {
        var state = get(event.machine());
        event.addLine(new TextComponentTranslation("novaeng.dream_energy_core.gui.heading"));
        event.addLine(new TextComponentTranslation("novaeng.dream_energy_core.gui.stored", ((DreamEnergyCoreController) event.machine()).formattedEnergy()));
        if (state.wireless) {
            event.addLine(new TextComponentTranslation("novaeng.dream_energy_core.gui.wireless"));
        } else {
            event.addLine(new TextComponentTranslation("novaeng.dream_energy_core.gui.speed",
                formatNumber((long) (BASE_TRANSFER * state.speed), 1)));
        }
        event.addLine(new TextComponentTranslation("novaeng.dream_energy_core.gui.average",
            FormatNumberUtils.formatNumber(state.average)));
        event.addLine("§b///////////////////////////////////");
    }

    private void updateItem(AEKey key, long delta) {
        if (!(key instanceof AEItemKey item)) return;
        if (item.getItem() == ModItems.relics) dreamVoidCount += delta;
        else if (item.getItem() == ModItems.silenteternity) eternalDreamCount += delta;
    }

    public long transfer() {
        // Original transfer recipes clamp the smart-interface multiplier to at least one.
        return (long) (Math.max(1, speed) * BASE_TRANSFER);
    }

    public boolean dreamVoid() {
        return dreamVoidCount > 0;
    }

    public boolean eternalDream() {
        return eternalDreamCount > 0;
    }

    public boolean wireless() {
        return wireless;
    }
}
