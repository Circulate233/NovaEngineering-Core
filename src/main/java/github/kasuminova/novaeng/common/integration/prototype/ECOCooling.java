package github.kasuminova.novaeng.common.integration.prototype;

import ae2.api.config.Actionable;
import ae2.api.stacks.AEFluidKey;
import ae2.api.stacks.AEKeyType;
import com.circulation.prototype_eng.api.storage.ReservationResult;
import com.circulation.prototype_eng.api.storage.ResourceReservation;
import com.circulation.prototype_eng.api.storage.ResourceStorage;
import com.circulation.prototype_eng.api.storage.ResourceTransactions;
import com.circulation.prototype_eng.api.storage.SlottedResourceStorage;
import com.circulation.prototype_eng.api.storage.StorageContext;
import github.kasuminova.novaeng.common.util.MachineCoolants;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;

public final class ECOCooling {
    private ECOCooling() {
    }

    public static int consume(ResourceStorage input, @Nullable ResourceStorage output, MachineCoolants.Coolant coolant, int required) {
        if (required <= 0 || !input.isValid() || coolant.output() != null && (output == null || !output.isValid())) return 0;
        var contexts = new ObjectArrayList<StorageContext>();
        contexts.add(input.context());
        if (output != null && output.context() != input.context()) contexts.add(output.context());
        contexts.sort(Comparator.comparingLong(StorageContext::order));
        var reservations = new ObjectArrayList<ResourceReservation>();
        int units = 0;
        StorageContext.lockAll(contexts);
        try {
            var in = AEFluidKey.of(coolant.input());
            var out = coolant.output() == null ? null : AEFluidKey.of(coolant.output());
            long batches = Math.min(((long) required + coolant.coolantUnit() - 1) / coolant.coolantUnit(),
                input.extract(in, Long.MAX_VALUE, Actionable.SIMULATE) / coolant.input().amount);
            if (out != null) batches = Math.min(batches, output.insert(out, batches * coolant.output().amount,
                Actionable.SIMULATE) / coolant.output().amount);
            if (batches > 0) {
                var consumed = input.reserveExtract(input.snapshotFor(in), in, batches * coolant.input().amount);
                if (consumed.status() == ReservationResult.Status.ACCEPTED) {
                    reservations.add(consumed.reservation());
                    if (out == null) units = Math.toIntExact(batches * coolant.coolantUnit());
                    else {
                        var produced = output.reserveInsert(output.snapshotFor(out), out, batches * coolant.output().amount);
                        if (produced.status() == ReservationResult.Status.ACCEPTED) {
                            reservations.add(produced.reservation());
                            units = Math.toIntExact(batches * coolant.coolantUnit());
                        }
                    }
                }
            }
        } catch (RuntimeException | Error failure) {
            for (int i = reservations.size() - 1; i >= 0; i--) reservations.get(i).rollback();
            throw failure;
        } finally {
            for (int i = contexts.size() - 1; i >= 0; i--) contexts.get(i).unlock();
        }
        if (units == 0) {
            ResourceTransactions.rollback(reservations);
            return 0;
        }
        return ResourceTransactions.commit(reservations) ? units : 0;
    }

    public static int capacity(List<ResourceStorage> storages) {
        long total = 0;
        for (var storage : storages) {
            if (!(storage instanceof SlottedResourceStorage slots)) return Integer.MAX_VALUE;
            total = Math.min(Integer.MAX_VALUE, total + Math.min(Integer.MAX_VALUE, slots.getCapacity(AEKeyType.fluids())) * slots.size());
        }
        return (int) total;
    }

    public static int amount(List<ResourceStorage> storages, boolean coolantOnly) {
        long total = 0;
        for (var storage : storages) {
            storage.context().lock();
            try {
                for (var entry : storage.snapshot().available().object2LongEntrySet()) {
                    if (entry.getKey() instanceof AEFluidKey fluid
                        && (!coolantOnly || MachineCoolants.INSTANCE.getCoolant(fluid.getFluid()) != null))
                        total = Math.min(Integer.MAX_VALUE, total + entry.getLongValue());
                }
            } finally {
                storage.context().unlock();
            }
        }
        return (int) total;
    }
}
