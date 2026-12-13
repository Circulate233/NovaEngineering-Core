package github.kasuminova.novaeng.common.integration.prototype.processing.component;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.AEKey;
import ae2.api.stacks.GenericStack;
import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.data.DataComponents;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.component.MachineHatches;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.event.MachineTickEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.requirement.RequirementTransaction;
import com.circulation.prototype_eng.api.storage.ReservationResult;
import com.circulation.prototype_eng.api.storage.ResourceReservation;
import com.circulation.prototype_eng.api.storage.ResourceStorage;
import com.circulation.prototype_eng.api.storage.ResourceTransactions;
import com.circulation.prototype_eng.api.storage.StorageContext;
import github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.oredict.OreDictionary;

import java.util.List;
import java.util.function.Consumer;

import static github.kasuminova.novaeng.common.crafttweaker.util.NovaEngUtils.formatNumber;
import static github.kasuminova.novaeng.common.crafttweaker.util.NovaEngUtils.formatPercent;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

/**
 * Owner-thread state for the three original virtual matter operation phases.
 */
public final class SpaceGeneratorState {
    public static final ComponentType<MachineInstance, SpaceGeneratorState> TYPE =
        new ComponentType<>(id("space_generator/state"), _ -> new SpaceGeneratorState(), ObjectLists.emptyList());
    public static final MachineComponentCodec<SpaceGeneratorState> CODEC = new MachineComponentCodec<>() {
        public NBTTagCompound encode(MachineInstance owner, SpaceGeneratorState state) {
            var saved = state.data.copy();
            saved.setInteger("TransferTicks", state.transferTicks);
            return saved;
        }

        public SpaceGeneratorState restore(MachineInstance owner, SpaceGeneratorState state, NBTTagCompound saved) {
            state.data = saved.copy();
            state.transferTicks = saved.getInteger("TransferTicks");
            state.data.removeTag("TransferTicks");
            state.setFluidSpeed(saved.hasKey("speed") ? saved.getInteger("speed") : 1);
            state.setEnergySpeed(saved.hasKey("speeds") ? saved.getDouble("speeds") : 1);
            return state;
        }
    };
    private static final Conversion CRYSTALLOID = new Conversion("@crystalloid", 1, 0);
    private static final Conversion LIQUID_ENERGY = new Conversion("@liquid_energy", 1, 0);
    private static final Reference2ObjectOpenHashMap<Item, Int2ObjectOpenHashMap<Conversion>> ITEM_INPUTS =
        new Reference2ObjectOpenHashMap<>();
    private static List<Product> products = ObjectLists.emptyList();
    private static AEKey crystalloid;
    private static AEKey liquidEnergy;
    private NBTTagCompound data = new NBTTagCompound();
    private int transferTicks;

    private SpaceGeneratorState() {
        setFluidSpeed(1);
        setEnergySpeed(1);
    }

    public static SpaceGeneratorState get(MachineInstance machine) {
        return machine.components().get(TYPE);
    }

    public static void products(List<Product> values) {
        products = values;
        crystalloid = ProcessingSupport.fluid("crystalloid", 1).what();
        liquidEnergy = ProcessingSupport.fluid("liquid_energy", 1).what();
    }

    public static void registerOre(String ore, String type, int input, int output) {
        var conversion = new Conversion("Ore" + type, input, output);
        for (var stack : OreDictionary.getOres(ore, false)) {
            if (stack.isEmpty()) continue;
            ITEM_INPUTS.computeIfAbsent(stack.getItem(), _ -> new Int2ObjectOpenHashMap<>(1))
                       .putIfAbsent(stack.getMetadata(), conversion);
        }
    }

    private static float ratioFactor(float ratio) {
        if (!(ratio > .75F)) return 0;
        if (ratio >= .95F && ratio < 1.05F) return 2;
        return 2F - .25F * Math.clamp((int) Math.floor(Math.abs(ratio - 1F) / .05F), 1, 4);
    }

    public static void change(RecipeEvent event, Consumer<SpaceGeneratorState> operation) {
        if (event.probing() || event.phase() != RecipeEvent.Phase.POST) return;
        var state = get(event.machine());
        event.addTransaction(new RequirementTransaction() {
            private NBTTagCompound previous;

            public ProcessResult result() {
                return ProcessResult.SUCCESS;
            }

            public void commit() {
                previous = state.data.copy();
                operation.accept(state);
            }

            public void complete() {
                if (state.mode() != 1) state.transferTicks = 0;
                syncMode(event.machine());
            }

            public void rollback() {
                if (previous != null) state.data = previous;
            }
        });
    }

    public static void syncMode(MachineInstance machine) {
        machine.components().get(DataComponents.MACHINE).set("SpaceCore", new NBTTagByte((byte) get(machine).mode()));
    }

    public static void tick(MachineTickEvent.Normal event) {
        var machine = event.machine();
        var state = get(machine);
        if (state.mode() != 1 || !machine.canProcessRecipes()) return;
        if (++state.transferTicks < 20) return;
        state.transferTicks = 0;
        state.transferEnergy(machine, (long) (2_000_000 * state.energySpeed()));
        state.acceptBatch(machine);
    }

    public static void gui(MachineGuiInfoEvent event) {
        var state = get(event.machine());
        if (state.mode() == 2) {
            event.addLine(new TextComponentTranslation("novaeng.space_generator.gui.mode.singularity"));
        } else if (state.mode() == 1) {
            long ore = state.oreTotal();
            long fluid = state.fluid();
            event.addLine(new TextComponentTranslation("novaeng.space_generator.gui.mode.ore"));
            event.addLine(new TextComponentTranslation("novaeng.space_generator.gui.storge.fluid")
                .appendText(fluid + "§a(" + formatPercent(100D * fluid, ore) + ")"));
            long energy = state.energy();
            event.addLine(new TextComponentTranslation("novaeng.space_generator.gui.storge.energy")
                .appendText(formatNumber(energy) + "§a(" + formatPercent(energy / 100_000D, ore) + ")"));
            event.addLine(new TextComponentTranslation("novaeng.space_generator.gui.storge.ore").appendText(Long.toString(ore)));
        }
    }

    private static Conversion conversion(AEKey key) {
        if (key instanceof AEItemKey item) {
            var variants = ITEM_INPUTS.get(item.getItem());
            if (variants == null) return null;
            var exact = variants.get(item.getReadOnlyStack().getMetadata());
            return exact != null ? exact : variants.get(OreDictionary.WILDCARD_VALUE);
        }
        if (key.equals(crystalloid)) return CRYSTALLOID;
        return key.equals(liquidEnergy) ? LIQUID_ENERGY : null;
    }

    private void transferEnergy(MachineInstance machine, long requested) {
        long stored = energy();
        if (requested > Long.MAX_VALUE - stored) return;
        var tokens = new ObjectArrayList<ResourceReservation>();
        var visited = new ReferenceOpenHashSet<StorageContext>();
        long remaining = machine.networkEnergy(requested);
        try {
            for (var source : MachineHatches.get(machine).energyInputs()) {
                var context = source.context();
                if (!source.isValid() || !visited.add(context)) continue;
                context.lock();
                try {
                    var snapshot = source.energySnapshot();
                    long amount = Math.min(remaining, snapshot.availableEnergy());
                    if (amount <= 0) continue;
                    var reserved = source.reserveExtractEnergy(snapshot, amount);
                    if (reserved.status() != ReservationResult.Status.ACCEPTED) continue;
                    tokens.add(reserved.reservation());
                    remaining -= amount;
                } finally {
                    context.unlock();
                }
                if (remaining == 0) break;
            }
        } catch (RuntimeException | Error failure) {
            ResourceTransactions.rollback(tokens);
            throw failure;
        }
        if (remaining != 0) ResourceTransactions.rollback(tokens);
        else ResourceTransactions.commit(tokens, () -> data.setLong("Energy", stored + requested),
            () -> {
            }, () -> data.setLong("Energy", stored));
    }

    private long energy() {
        return data.getLong("Energy");
    }

    public int mode() {
        return data.getByte("hxzt");
    }

    public long fluid() {
        return data.getLong("fluid");
    }

    public long oreTotal() {
        return data.getLong("kwzl");
    }

    public int fluidSpeed() {
        return data.getInteger("speed");
    }

    public double energySpeed() {
        return data.getDouble("speeds");
    }

    public float energyFactor() {
        return data.getFloat("cq1");
    }

    public float fluidFactor() {
        return data.getFloat("cq2");
    }

    public long ore(String name) {
        return data.getLong(name);
    }

    public void setFluidSpeed(int speed) {
        data.setInteger("speed", Math.clamp(speed, 1, 100_000_000));
    }

    public void setEnergySpeed(double speed) {
        data.setDouble("speeds", Double.isFinite(speed) ? Math.clamp(speed, 1, 40_000_000) : 1);
    }

    public void ore(String name, long amount) {
        data.setLong(name, amount);
    }

    public void mode(int mode) {
        data.setByte("hxzt", (byte) mode);
    }

    public void finishOre() {
        double energy = energy();
        double total = oreTotal();
        data.setFloat("cq1", ratioFactor((float) ((energy / 100_000F) / total)));
        data.setFloat("cq2", ratioFactor((float) ((fluid() * 100F) / total)));
        mode(3);
        data.setLong("Energy", 0);
        data.setLong("fluid", 0);
        data.setLong("kwzl", 0);
    }

    /**
     * One source snapshot and one atomic input batch replace the old per-material recipe threads.
     */
    private void acceptBatch(MachineInstance machine) {
        var tokens = new ObjectArrayList<ResourceReservation>();
        var groups = new Object2ObjectLinkedOpenHashMap<Conversion, ObjectArrayList<Supply>>();
        var visited = new ReferenceOpenHashSet<StorageContext>();
        long liquidEnergyLimit = (Long.MAX_VALUE - energy()) / 5_000_000_000L;
        boolean settling = false;
        try {
            for (var root : MachineHatches.get(machine).resources())
                for (var hatch : root.inputPartitions()) {
                    var storage = hatch.input();
                    if (!hatch.isValid() || storage == null || !visited.add(storage.context())) continue;
                    var context = storage.context();
                    context.lock();
                    try {
                        var available = storage.snapshot().available();
                        for (var entry : available.object2LongEntrySet()) {
                            var key = entry.getKey();
                            var conversion = conversion(key);
                            if (conversion == null || entry.getLongValue() <= 0) continue;
                            groups.computeIfAbsent(conversion, _ -> new ObjectArrayList<>())
                                  .add(new Supply(storage, key, entry.getLongValue()));
                        }
                    } finally {
                        context.unlock();
                    }
                }
            // Whole conversions are selected after gathering every alias and hatch. A 3 -> 2
            // conversion may use two items from one source and the third from another source.
            var before = data;
            var updated = before;
            for (var group : groups.object2ObjectEntrySet()) {
                var conversion = group.getKey();
                long limit = conversion == CRYSTALLOID ? fluidSpeed()
                    : conversion == LIQUID_ENERGY ? liquidEnergyLimit : 2_000_000_000L * conversion.input();
                long available = 0;
                for (var supply : group.getValue())
                    available += Math.min(limit - available, supply.available());
                long requested = available / conversion.input() * conversion.input();
                if (requested == 0) continue;
                long remaining = requested;
                for (var supply : group.getValue()) {
                    long portion = Math.min(remaining, supply.available());
                    if (portion == 0) continue;
                    var storage = supply.storage();
                    var context = storage.context();
                    boolean accepted;
                    context.lock();
                    try {
                        var reserved = storage.reserveExtract(storage.snapshotFor(supply.key()), supply.key(), portion);
                        accepted = reserved.status() == ReservationResult.Status.ACCEPTED;
                        if (accepted) tokens.add(reserved.reservation());
                    } finally {
                        context.unlock();
                    }
                    if (!accepted) {
                        settling = true;
                        ResourceTransactions.rollback(tokens);
                        return;
                    }
                    remaining -= portion;
                    if (remaining == 0) break;
                }
                if (updated == before) updated = before.copy();
                if (conversion == LIQUID_ENERGY) {
                    updated.setLong("Energy", energy() + requested * 5_000_000_000L);
                } else if (conversion == CRYSTALLOID) {
                    updated.setLong("fluid", fluid() + requested);
                } else {
                    long units = requested / conversion.input() * conversion.output();
                    updated.setLong(conversion.type(), updated.getLong(conversion.type()) + units);
                    updated.setLong("kwzl", updated.getLong("kwzl") + units);
                }
            }
            if (tokens.isEmpty()) return;
            var committed = updated;
            settling = true;
            ResourceTransactions.commit(tokens, () -> data = committed, () -> {
            }, () -> data = before);
        } catch (RuntimeException | Error error) {
            if (!settling) ResourceTransactions.rollback(tokens);
            throw error;
        }
    }

    /**
     * Pure final output group; PE owns its insertion, retry and persistence.
     */
    public void appendOutputs(List<GenericStack> outputs) {
        float multiplier = 4F * energyFactor() * fluidFactor();
        for (var product : products) {
            long remaining = ore(product.name());
            double factor = multiplier
                * (product.name().equals("OreLapis") ? 5 : product.name().equals("OreRedstone") ? 6 : 1);
            if (factor == 0 || remaining == 0) continue;
            if (product.singularity() != null && product.singularityCost() > 0) {
                double maximum = product.singularityCost() / factor;
                if (remaining > maximum) {
                    long count = (long) Math.floor(remaining / maximum);
                    outputs.add(new GenericStack(product.singularity().what(), Math.min(count, Integer.MAX_VALUE)));
                    remaining = (long) (remaining - product.singularityCost() * count / factor);
                }
            }
            long count = Math.min((long) (remaining * factor), Integer.MAX_VALUE);
            if (count > 0) outputs.add(new GenericStack(product.product().what(), count));
        }
    }

    public void clearOutputs() {
        for (var product : products) ore(product.name(), 0);
        mode(0);
    }

    public record Product(String name, GenericStack product, GenericStack singularity, long singularityCost) {
    }

    private record Conversion(String type, int input, int output) {
    }

    private record Supply(ResourceStorage storage, AEKey key, long available) {
    }
}
