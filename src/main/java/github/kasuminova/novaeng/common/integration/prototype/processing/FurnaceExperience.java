package github.kasuminova.novaeng.common.integration.prototype.processing;

import ae2.api.config.Actionable;
import ae2.api.stacks.AEKey;
import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.component.MachineHatches;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.event.MachineTickEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFinishEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.requirement.RequirementTransaction;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.TextComponentTranslation;

import java.util.Objects;

import static github.kasuminova.novaeng.common.crafttweaker.util.NovaEngUtils.formatDouble;
import static github.kasuminova.novaeng.common.crafttweaker.util.NovaEngUtils.formatPercent;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

public final class FurnaceExperience {
    public static final MachineComponentCodec<FurnaceExperience> CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, FurnaceExperience component) {
            var tag = new NBTTagCompound();
            tag.setDouble("Experience", component.experience);
            return tag;
        }

        @Override
        public FurnaceExperience restore(MachineInstance owner, FurnaceExperience component, NBTTagCompound saved) {
            double value = saved.getDouble("Experience");
            if (!Double.isFinite(value) || value < 0 || value > component.capacity)
                throw new IllegalArgumentException("Invalid saved furnace experience: " + value);
            component.experience = value;
            return component;
        }
    };
    private static final int MILLIBUCKETS_PER_EXPERIENCE = 20;
    private static final int MAX_OUTPUT = 10_000;
    private final double capacity;
    private final ReferenceOpenHashSet<Object> visitedOutputs = new ReferenceOpenHashSet<>();
    private double experience;

    private FurnaceExperience(double capacity) {
        this.capacity = capacity;
    }

    public static ComponentType<MachineInstance, FurnaceExperience> component(String machine, double capacity) {
        return new ComponentType<>(id(machine + "/experience"), _ -> new FurnaceExperience(capacity), ObjectLists.emptyList());
    }

    public static void finished(RecipeFinishEvent event, ComponentType<MachineInstance, FurnaceExperience> type, float experience) {
        if (event.phase() != RecipeEvent.Phase.POST || event.probing() || experience <= 0) return;
        var storage = Objects.requireNonNull(event.machine().components().get(type));
        double amount = (double) experience * event.parallelism();
        event.addTransaction(new RequirementTransaction() {
            private double previous;
            private boolean committed;

            @Override
            public ProcessResult result() {
                return ProcessResult.SUCCESS;
            }

            @Override
            public void commit() {
                previous = storage.experience;
                storage.experience = Math.min(storage.capacity, previous + amount);
                committed = true;
            }

            @Override
            public void rollback() {
                if (committed) storage.experience = previous;
                committed = false;
            }
        });
    }

    public void gui(MachineGuiInfoEvent event) {
        event.addLine(new TextComponentTranslation("novaeng.purpur.gui.experience",
            formatDouble(experience, 2), formatDouble(capacity, 2), formatPercent(experience, capacity)));
    }

    public void output(MachineTickEvent.Post event) {
        long available = Math.min(MAX_OUTPUT, (long) (experience * MILLIBUCKETS_PER_EXPERIENCE));
        if (available == 0) return;
        var machine = event.machine();
        var lifecycle = machine.lifecycle();
        if (lifecycle == null || !lifecycle.processingAllowed()) return;

        long remaining = available;
        var hatches = MachineHatches.get(machine).resources();
        try {
            for (int index = 0; index < hatches.size() && remaining > 0; index++) {
                var hatch = hatches.get(index);
                if (!hatch.isValid()) continue;
                var storage = hatch.output();
                if (storage == null || !visitedOutputs.add(hatch.outputStorageIdentity())) continue;
                remaining -= storage.insert(LiquidExperience.KEY, remaining, Actionable.MODULATE);
            }
        } finally {
            experience = Math.max(0, experience - (available - remaining) / (double) MILLIBUCKETS_PER_EXPERIENCE);
            visitedOutputs.clear();
        }
    }

    private static final class LiquidExperience {
        private static final AEKey KEY = fluid("xpjuice", 1).what();
    }
}
