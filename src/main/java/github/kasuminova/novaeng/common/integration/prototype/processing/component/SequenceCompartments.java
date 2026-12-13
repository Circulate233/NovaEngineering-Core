package github.kasuminova.novaeng.common.integration.prototype.processing.component;

import com.circulation.prototype_eng.api.HatchCapabilities;
import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.storage.ResourceHatch;
import com.circulation.prototype_eng.api.structure.StructureMatch;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

/**
 * Captures the six accepted chamber ports at the structure publication boundary.
 */
public final class SequenceCompartments {
    public static final ComponentType<MachineInstance, SequenceCompartments> TYPE =
        new ComponentType<>(id("material_sequence_processing/compartments"),
            _ -> new SequenceCompartments(), ObjectLists.emptyList());
    private final Object2ObjectOpenHashMap<String, ResourceHatch> ports = new Object2ObjectOpenHashMap<>();

    public static @Nullable ResourceHatch port(MachineInstance machine, String name) {
        return machine.components().get(TYPE).ports.get(name);
    }

    public static void refresh(MachineInstance machine) {
        var component = machine.components().get(TYPE);
        component.ports.clear();
        var lifecycle = machine.lifecycle();
        if (!lifecycle.formed()) return;
        var match = lifecycle.structureMatch();
        if (match != null) component.capture(lifecycle.host().world(), match);
    }

    private void capture(World world, StructureMatch match) {
        String path = match.structure().id().getPath();
        if (path.startsWith("material_sequence_processing/compartment_") && !match.blocks().isEmpty()) {
            var position = match.blocks().getFirst();
            if (world.isBlockLoaded(position)) {
                var hatch = HatchCapabilities.findResource(world.getTileEntity(position), null);
                if (hatch != null) ports.put(path.substring(path.lastIndexOf('_') + 1), hatch);
            }
        }
        for (var child : match.children()) capture(world, child);
    }
}
