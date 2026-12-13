package github.kasuminova.novaeng.common.integration.prototype;

import ae2.api.config.Actionable;
import ae2.api.stacks.AEFluidKey;
import ae2.api.stacks.AEKeyType;
import com.circulation.prototype_eng.api.storage.ReservationResult;
import com.circulation.prototype_eng.api.storage.ResourceStorage;
import com.circulation.prototype_eng.api.storage.ResourceTransactions;
import com.circulation.prototype_eng.api.storage.SlottedResourceStorage;
import github.kasuminova.novaeng.common.util.MachineCoolants;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;

import javax.annotation.Nullable;

import java.util.List;

public final class ECOCooling {
    private ECOCooling() {
    }

    public static int consume(ResourceStorage input, List<ResourceStorage> outputs, int required) {
        int supplied = 0;
        var coolants = MachineCoolants.INSTANCE.getCoolants();
        for (int index = 0; index < coolants.size() && supplied < required; index++) {
            var coolant = coolants.get(index);
            if (coolant.output() != null && outputs.isEmpty()) continue;
            long available = input.availableAmount(coolant.inputKey()) / coolant.input().amount;
            if (available <= 0) continue;
            int unit = coolant.coolantUnit();
            long remaining = Math.min(available, Math.ceilDiv(required - supplied, unit));
            if (coolant.output() == null) {
                if (transfer(input, null, coolant, remaining)) supplied += (int) (remaining * unit);
                continue;
            }
            int volume = coolant.output().amount;
            for (int i = 0; i < outputs.size() && remaining > 0; i++) {
                var output = outputs.get(i);
                long batches = output.insert(coolant.outputKey(), remaining * volume, Actionable.SIMULATE) / volume;
                if (batches > 0 && transfer(input, output, coolant, batches)) {
                    remaining -= batches;
                    supplied += (int) (batches * unit);
                }
            }
        }
        return supplied;
    }

    private static boolean transfer(ResourceStorage input, @Nullable ResourceStorage output,
                                    MachineCoolants.Coolant coolant, long batches) {
        var in = coolant.inputKey();
        var consumed = input.reserveExtract(input.snapshotFor(in), in, batches * coolant.input().amount);
        if (consumed.status() != ReservationResult.Status.ACCEPTED) return false;
        var source = consumed.reservation();
        if (output == null) return ResourceTransactions.commit(ObjectLists.singleton(source));
        var out = coolant.outputKey();
        ReservationResult produced;
        try {
            produced = output.reserveInsert(output.snapshotFor(out), out, batches * coolant.output().amount);
        } catch (RuntimeException | Error failure) {
            ResourceTransactions.rollback(ObjectLists.singleton(source));
            throw failure;
        }
        if (produced.status() != ReservationResult.Status.ACCEPTED) {
            ResourceTransactions.rollback(ObjectLists.singleton(source));
            return false;
        }
        return ResourceTransactions.commit(ObjectList.of(source, produced.reservation()));
    }

    public static int capacity(List<ResourceStorage> storages) {
        long total = 0;
        for (var storage : storages) {
            if (!(storage instanceof SlottedResourceStorage slots)) return Integer.MAX_VALUE;
            total = Math.min(Integer.MAX_VALUE, total + Math.min(Integer.MAX_VALUE, slots.getCapacity(AEKeyType.fluids())) * slots.size());
        }
        return (int) total;
    }

    public static int coolantAmount(List<ResourceStorage> inputs) {
        var coolants = MachineCoolants.INSTANCE.getCoolants();
        long total = 0;
        for (var input : inputs) {
            for (int i = 0; i < coolants.size(); i++) {
                long available = input.availableAmount(coolants.get(i).inputKey());
                if (available >= Integer.MAX_VALUE - total) return Integer.MAX_VALUE;
                total += available;
            }
        }
        return (int) total;
    }

    public static int fluidAmount(List<ResourceStorage> outputs) {
        long total = 0;
        for (var output : outputs) {
            for (var entry : output.snapshot().available().object2LongEntrySet()) {
                if (!(entry.getKey() instanceof AEFluidKey)) continue;
                if (entry.getLongValue() >= Integer.MAX_VALUE - total) return Integer.MAX_VALUE;
                total += entry.getLongValue();
            }
        }
        return (int) total;
    }
}
