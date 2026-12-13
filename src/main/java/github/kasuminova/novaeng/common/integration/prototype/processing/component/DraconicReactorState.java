package github.kasuminova.novaeng.common.integration.prototype.processing.component;

import ae2.api.config.Actionable;
import com.brandon3055.draconicevolution.blocks.reactor.tileentity.TileReactorComponent;
import com.brandon3055.draconicevolution.blocks.reactor.tileentity.TileReactorCore;
import com.brandon3055.draconicevolution.blocks.reactor.tileentity.TileReactorCore.ReactorState;
import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.component.MachineHatches;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.event.MachineTickEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.scheduler.Sync;
import com.circulation.prototype_eng.api.structure.MachineStructureHost;
import com.circulation.prototype_eng.api.structure.StructureTransform;
import github.kasuminova.novaeng.common.block.BlockRedstoneLogicalPort;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.afterCommit;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

public final class DraconicReactorState {
    public static final long MAX_FIELD = 5_000_000_000L;
    public static final long ENERGY_PER_FUEL = 250_000_000L;
    public static final int FUEL_BATCH_LIMIT = 1_000;
    public static final int FUEL_PER_SHARD = 44;
    public static final ComponentType<MachineInstance, DraconicReactorState> TYPE =
        new ComponentType<>(id("draconic_reactor/state"), _ -> new DraconicReactorState(), ObjectLists.emptyList());
    public static final MachineComponentCodec<DraconicReactorState> CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, DraconicReactorState state) {
            var tag = new NBTTagCompound();
            tag.setByte("Mode", state.mode);
            tag.setLong("Field", state.field);
            tag.setDouble("Fuel", state.fuel);
            tag.setDouble("Reacted", state.reacted);
            tag.setInteger("Products", state.products);
            return tag;
        }

        @Override
        public DraconicReactorState restore(MachineInstance owner, DraconicReactorState state, NBTTagCompound tag) {
            state.mode = tag.getByte("Mode");
            state.field = tag.getLong("Field");
            state.fuel = tag.getDouble("Fuel");
            state.reacted = tag.getDouble("Reacted");
            state.products = tag.getInteger("Products");
            return state;
        }
    };
    private static final long STABILITY_PER_FUEL = 250_000L;
    private static final int REACTED_LIMIT = 10_000;
    private static final BlockPos CORE_OFFSET = new BlockPos(0, 8, 3);
    private static final BlockPos REDSTONE_OFFSET = new BlockPos(0, 2, 16);
    private static final BlockPos[] STABILIZERS = {
        new BlockPos(0, 8, -4), new BlockPos(0, 8, 10), new BlockPos(-7, 8, 3), new BlockPos(7, 8, 3)
    };
    private static final ProcessResult NO_FUEL = new ProcessResult.Blocked("novaeng.draconic_reactor.no_fuel");
    private static final ProcessResult BUSY = new ProcessResult.Blocked("novaeng.draconic_reactor.busy");
    private static final ProcessResult NO_PRODUCTS = new ProcessResult.Blocked("novaeng.draconic_reactor.no_products");
    private static final ProcessResult FUEL_FULL = new ProcessResult.Blocked("novaeng.draconic_reactor.fuel_full");
    private static final byte IDLE = 0;
    private static final byte VARIABLE = 1;
    private static final byte FIXED = 2;
    private static final byte SETTLING = 3;

    private byte mode;
    private long field;
    private double fuel;
    private double reacted;
    private int products;
    private World world;
    private BlockPos corePos;
    private BlockPos redstonePos;
    private boolean displayingReaction;
    private int displayedPower = -1;
    private int displayTicks;

    private DraconicReactorState() {
    }

    public static DraconicReactorState get(MachineInstance machine) {
        return machine.components().get(TYPE);
    }

    public static ProcessResult start(RecipeEvent event, boolean fixedRate) {
        var state = get(event.machine());
        if (state.mode != IDLE) return BUSY;
        if (state.fuel <= 0) return NO_FUEL;
        afterCommit(event, () -> {
            state.field = 100_000;
            state.mode = fixedRate ? FIXED : VARIABLE;
        });
        return ProcessResult.SUCCESS;
    }

    public static ProcessResult checkFuel(RecipeEvent event) {
        return get(event.machine()).fuel >= FUEL_BATCH_LIMIT
            ? FUEL_FULL : ProcessResult.SUCCESS;
    }

    public static ProcessResult receiveFuel(RecipeEvent event) {
        var state = get(event.machine());
        int amount = event.parallelism();
        afterCommit(event, () -> state.fuel += amount);
        return ProcessResult.SUCCESS;
    }

    public static ProcessResult checkSettlement(RecipeEvent event) {
        return get(event.machine()).mode != SETTLING
            ? NO_PRODUCTS : ProcessResult.SUCCESS;
    }

    public static ProcessResult settle(RecipeEvent event) {
        var state = get(event.machine());
        afterCommit(event, () -> {
            state.products = 0;
            state.mode = IDLE;
        });
        return ProcessResult.SUCCESS;
    }

    public static void tick(MachineTickEvent.Normal event) {
        var machine = event.machine();
        var state = get(machine);
        if (state.world == null) return;
        boolean active = machine.canProcessRecipes() && state.running();
        int power = active ? state.react(MachineHatches.get(machine)) : 0;
        boolean display = active && state.running();
        if (display != state.displayingReaction || state.displayedPower != power || display && ++state.displayTicks >= 20) {
            state.displayTicks = 0;
            var lifecycle = machine.lifecycle();
            long generation = lifecycle.formationGeneration();
            Sync.addSyncTask(() -> {
                if (lifecycle.retired() || !lifecycle.formed() || lifecycle.formationGeneration() != generation) return;
                state.setPower(power);
                state.updateCore(display);
            });
        }
    }

    public static void structure(MachineStructureUpdateEvent event) {
        var machine = event.machine();
        var state = get(machine);
        if (!event.formed()) {
            state.clearEffects();
            state.world = null;
            return;
        }
        var host = (MachineStructureHost) machine.lifecycle().host();
        var transform = StructureTransform.of(host.structureConfiguration().orientation());
        var anchor = host.identity().controllerPos();
        var nextCore = transform.applyAt(anchor, CORE_OFFSET);
        if (state.world != host.world() || !nextCore.equals(state.corePos)) state.clearEffects();
        state.world = host.world();
        state.corePos = nextCore;
        state.redstonePos = transform.applyAt(anchor, REDSTONE_OFFSET);
        state.displayedPower = -1;
        for (var offset : STABILIZERS) {
            var pos = transform.applyAt(anchor, offset);
            if (!state.world.isBlockLoaded(pos)) continue;
            if (state.world.getTileEntity(pos) instanceof TileReactorComponent component) {
                var inward = nextCore.subtract(pos);
                component.facing.value = EnumFacing.getFacingFromVector(inward.getX(), inward.getY(), inward.getZ());
            }
        }
    }

    public static void gui(MachineGuiInfoEvent event) {
        var state = get(event.machine());
        if (state.mode == SETTLING) {
            event.addLine(new TextComponentTranslation("novaeng.draconic_reactor.gui.settling", state.products));
        } else if (state.running()) {
            event.addLine(new TextComponentTranslation("novaeng.draconic_reactor.gui.fuel_type"));
            event.addLine(new TextComponentTranslation("novaeng.draconic_reactor.gui.field", state.field, MAX_FIELD));
            event.addLine(new TextComponentTranslation("novaeng.draconic_reactor.gui.reacted", (long) state.reacted));
        } else {
            event.addLine(new TextComponentTranslation("novaeng.draconic_reactor.gui.idle"));
        }
        event.addLine(new TextComponentTranslation("novaeng.draconic_reactor.gui.fuel", (long) state.fuel));
    }

    public int products() {
        return products;
    }

    private boolean running() {
        return mode == VARIABLE || mode == FIXED;
    }

    private int react(MachineHatches hatches) {
        if (fuel <= 0 || reacted >= REACTED_LIMIT) {
            products = (int) ((reacted + 0.001) / FUEL_PER_SHARD);
            reacted = 0;
            field = 0;
            mode = SETTLING;
            return 0;
        }

        double instability = reacted * STABILITY_PER_FUEL / field;
        int power = Math.min(15, (int) (instability * 15));
        if (instability >= 1) reacted = 0;

        long needed = MAX_FIELD - field;
        for (var input : hatches.energyInputs()) {
            if (needed < 10) break;
            long available = input.extractEnergy(needed, Actionable.SIMULATE);
            if (available < 10) continue;
            long charged = input.extractEnergy(available - available % 10, Actionable.MODULATE);
            needed -= charged;
            field += charged;
        }

        double rate = mode == FIXED ? 0.8 : Math.clamp(1.2 * ((89.0 / 60) * MAX_FIELD / field - 1.45), 0.04, 4.0);
        if (mode == VARIABLE && fuel < 800) rate *= 1 - (800 - Math.max(fuel, 300)) / 555.5556;
        double consumed = Math.min(fuel, rate);
        fuel -= consumed;
        reacted += consumed;
        field = (long) (field * (1 - consumed * 0.001));
        long energy = (long) (ENERGY_PER_FUEL * consumed);
        for (var output : hatches.energyOutputs()) {
            if (energy == 0) break;
            energy -= output.receiveEnergy(energy, Actionable.MODULATE);
        }
        return power;
    }

    private void updateCore(boolean active) {
        if (!active && !displayingReaction) return;
        if (!world.isBlockLoaded(corePos)) return;
        if (!(world.getTileEntity(corePos) instanceof TileReactorCore core)) return;
        if (core.reactorState.value != ReactorState.INVALID && core.reactorState.value != ReactorState.COLD) return;
        core.temperature.value = active ? 8_000 : 20;
        displayingReaction = active;
    }

    private void setPower(int power) {
        if (displayedPower == power || !world.isBlockLoaded(redstonePos)) return;
        var block = world.getBlockState(redstonePos);
        var port = BlockRedstoneLogicalPort.INSTANCE;
        if (block.getBlock() == port && port.getMetaFromState(block) != power)
            world.setBlockState(redstonePos, port.getStateFromMeta(power), 3);
        displayedPower = power;
    }

    public void clearEffects() {
        if (world == null) return;
        updateCore(false);
        setPower(0);
    }
}
