package github.kasuminova.novaeng.common.integration.prototype.processing.component;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.storage.ReconfigurableHatch;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.util.math.BlockPos;

import java.util.function.Consumer;
import java.util.function.ToIntFunction;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.structureHatch;

public final class StructureTier {
    public static final ComponentType<MachineInstance, StructureTier> TYPE =
        new ComponentType<>(id("structure_tier"), _ -> new StructureTier(), ObjectLists.emptyList());
    private int level;

    private StructureTier() {
    }

    public static int get(MachineInstance machine) {
        return machine.components().get(TYPE).level;
    }

    public static Consumer<MachineStructureUpdateEvent> capture(ToIntFunction<MachineInstance> read) {
        return event -> {
            var machine = event.machine();
            machine.components().get(TYPE).level = event.formed() ? read.applyAsInt(machine) : 0;
        };
    }

    public static Consumer<MachineStructureUpdateEvent> energy(BlockPos offset, boolean output) {
        return capture(machine -> {
            var binding = structureHatch(machine, offset);
            if (output ? binding.energyOutput() == null : binding.energyInput() == null) return 0;
            return binding.provider() instanceof ReconfigurableHatch hatch ? hatch.tier().level() : 0;
        });
    }
}
