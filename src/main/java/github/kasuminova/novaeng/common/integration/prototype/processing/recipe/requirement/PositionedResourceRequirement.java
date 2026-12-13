package github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.AEKey;
import ae2.api.stacks.GenericStack;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.recipe.matching.NamedResourceMatcher;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.process.RecipeParallelism;
import com.circulation.prototype_eng.api.recipe.process.RecipeProcess;
import com.circulation.prototype_eng.api.recipe.requirement.DynamicInputGroup;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirementSystem;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirementType;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.RequirementTransaction;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.storage.ReservationResult;
import com.circulation.prototype_eng.api.storage.ResourceHatch;
import com.circulation.prototype_eng.api.storage.ResourceReservation;
import com.circulation.prototype_eng.api.storage.ResourceStorage;
import com.circulation.prototype_eng.api.storage.ResourceTransactions;
import com.circulation.prototype_eng.api.storage.StorageContext;
import github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.SpecializedAssemblyLineMachine;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.oredict.OreDictionary;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Resource IO restricted to a structure port, rather than the aggregate machine inventory.
 */
public record PositionedResourceRequirement(Function<MachineInstance, List<ResourceHatch>> ports,
                                            RecipeRequirement<ResourceRequirement> display,
                                            List<AEKey> candidates, long amount, boolean output,
                                            boolean parallelScaled, double chancePercent) {
    public static final RecipeRequirementType<PositionedResourceRequirement> TYPE =
        new RecipeRequirementType<>(ProcessingSupport.id("positioned_resource"), new System());

    public static RecipeRequirement<PositionedResourceRequirement> input(ResourceLocation id,
                                                                         Function<MachineInstance, ResourceHatch> port, List<AEKey> candidates, long amount) {
        return TYPE.requirement(id, new PositionedResourceRequirement(machine -> singleton(port.apply(machine)),
            RecipeRequirements.RESOURCES.requirement(id,
                new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
                    ObjectLists.emptyList(), false, ResourceChance.ALWAYS,
                    null, ObjectLists.emptyList(), ObjectLists.singleton(new DynamicInputGroup(
                    new NamedResourceMatcher(id, (actual, _) -> {
                        for (var candidate : candidates) if (System.matches(actual, candidate)) return true;
                        return false;
                    }), candidates.getFirst(), amount, candidates, Integer.MAX_VALUE)))),
            candidates, amount, false, true, 100));
    }

    public static RecipeRequirement<PositionedResourceRequirement> output(ResourceLocation id,
                                                                          Function<MachineInstance, ResourceHatch> port, GenericStack stack) {
        return TYPE.requirement(id, new PositionedResourceRequirement(machine -> singleton(port.apply(machine)),
            RecipeRequirements.RESOURCES.requirement(id,
                new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.singleton(stack))),
            ObjectLists.singleton(stack.what()), stack.amount(), true, true, 100));
    }

    public static RecipeRequirement<PositionedResourceRequirement> triggerInput(ResourceLocation id,
                                                                                Function<MachineInstance, ResourceHatch> port, AEKey key, double chancePercent) {
        var base = input(id, port, ObjectLists.singleton(key), 1).payload();
        return TYPE.requirement(id, new PositionedResourceRequirement(machine -> singleton(port.apply(machine)), base.display(), base.candidates(),
            1, false, false, chancePercent));
    }

    public static RecipeRequirement<PositionedResourceRequirement> groupedInput(ResourceLocation id,
                                                                                Function<MachineInstance, List<ResourceHatch>> ports, List<AEKey> candidates, long amount) {
        var base = input(id, _ -> null, candidates, amount).payload();
        return TYPE.requirement(id, new PositionedResourceRequirement(ports, base.display(), candidates, amount, false, true, 100));
    }

    private static List<ResourceHatch> singleton(ResourceHatch hatch) {
        return hatch == null ? ObjectLists.emptyList() : ObjectLists.singleton(hatch);
    }

    private static final class System implements RecipeRequirementSystem<PositionedResourceRequirement> {
        private static boolean unordered(RecipeProcess process, PositionedResourceRequirement requirement) {
            return requirement.parallelScaled() && process.owner().type() == SpecializedAssemblyLineMachine.type();
        }

        private static RequirementTransaction acquire(RecipeProcess process,
                                                      RecipeRequirement<PositionedResourceRequirement> requirement) {
            var payload = requirement.payload();
            var storages = new ObjectArrayList<ResourceStorage>();
            var seen = new ReferenceOpenHashSet<StorageContext>();
            for (var hatch : payload.ports().apply(process.owner())) {
                var storage = !hatch.isValid() ? null : payload.output() ? hatch.output() : hatch.input();
                if (storage != null && seen.add(storage.context())) storages.add(storage);
            }
            if (storages.isEmpty()) return rejected(requirement.id());
            long remaining = Math.multiplyExact(payload.amount(), payload.parallelScaled() ? RecipeParallelism.effective(process) : 1);
            var reservations = new ObjectArrayList<ResourceReservation>();
            boolean consume = payload.output() || process.random("positioned:" + requirement.id()).nextDouble() * 100 < payload.chancePercent();
            try {
                for (var storage : storages) {
                    var context = storage.context();
                    context.lock();
                    try {
                        var snapshot = storage.snapshot();
                        if (payload.output()) {
                            var result = storage.reserveInsert(snapshot, payload.candidates().getFirst(), remaining);
                            if (result.status() == ReservationResult.Status.ACCEPTED) {
                                reservations.add(Objects.requireNonNull(result.reservation()));
                                remaining = 0;
                            }
                        } else {
                            for (var entry : snapshot.available().object2LongEntrySet()) {
                                boolean accepted = false;
                                for (var candidate : payload.candidates())
                                    if (matches(entry.getKey(), candidate)) {
                                        accepted = true;
                                        break;
                                    }
                                if (!accepted) continue;
                                long amount = Math.min(remaining, entry.getLongValue());
                                if (amount <= 0) continue;
                                if (consume) {
                                    var result = storage.reserveExtract(storage.snapshot(), entry.getKey(), amount);
                                    if (result.status() != ReservationResult.Status.ACCEPTED) continue;
                                    reservations.add(Objects.requireNonNull(result.reservation()));
                                }
                                remaining -= amount;
                                if (remaining == 0) break;
                            }
                        }
                    } finally {
                        context.unlock();
                    }
                    if (remaining == 0) break;
                }
                return new Reserved(remaining == 0 ? ProcessResult.SUCCESS : new ProcessResult.Blocked(requirement.id().toString()), reservations);
            } catch (RuntimeException | Error failure) {
                try {
                    ResourceTransactions.rollback(reservations);
                } catch (RuntimeException | Error cleanup) {
                    failure.addSuppressed(cleanup);
                }
                throw failure;
            }
        }

        private static boolean matches(AEKey actual, AEKey expected) {
            if (actual instanceof AEItemKey a && expected instanceof AEItemKey e) {
                var first = a.getReadOnlyStack();
                var second = e.getReadOnlyStack();
                return first.getItem() == second.getItem() && (second.getMetadata() == OreDictionary.WILDCARD_VALUE || first.getMetadata() == second.getMetadata());
            }
            return actual.equals(expected);
        }

        private static RequirementTransaction rejected(ResourceLocation id) {
            return new Reserved(new ProcessResult.Blocked(id.toString()), ObjectLists.emptyList());
        }

        @Override
        public Object crossRecipeTickIo(PositionedResourceRequirement payload) {
            return null;
        }

        @Override
        public List<RecipeRequirement<?>> children(PositionedResourceRequirement payload) {
            return ObjectLists.singleton(payload.display());
        }

        @Override
        public List<StorageContext> storageContexts(RecipeProcess process,
                                                    RecipeRequirement<PositionedResourceRequirement> requirement) {
            if (unordered(process, requirement.payload())) return ObjectLists.emptyList();
            var contexts = new ObjectArrayList<StorageContext>();
            var seen = new ReferenceOpenHashSet<StorageContext>();
            for (var hatch : requirement.payload().ports().apply(process.owner())) {
                var storage = requirement.payload().output() ? hatch.output() : hatch.input();
                if (storage != null && seen.add(storage.context())) contexts.add(storage.context());
            }
            return contexts;
        }

        @Override
        public RequirementTransaction start(RecipeProcess process,
                                            RecipeRequirement<PositionedResourceRequirement> requirement) {
            var payload = requirement.payload();
            if (payload.output()) return RequirementTransaction.SUCCESS;
            if (!unordered(process, payload)) return acquire(process, requirement);
            var resource = payload.display();
            return process.acquireRequirement(resource, () -> RecipeRequirements.RESOURCES.system().start(process, resource));
        }

        @Override
        public RequirementTransaction end(RecipeProcess process,
                                          RecipeRequirement<PositionedResourceRequirement> requirement) {
            var payload = requirement.payload();
            if (!payload.output()) return RequirementTransaction.SUCCESS;
            if (!unordered(process, payload)) return acquire(process, requirement);
            var resource = payload.display();
            return process.acquireRequirement(resource, () -> RecipeRequirements.RESOURCES.system().end(process, resource));
        }
    }

    private record Reserved(ProcessResult result,
                            List<ResourceReservation> reservations) implements RequirementTransaction {
        @Override
        public void commit() {
        }

        @Override
        public void rollback() {
        }
    }
}
