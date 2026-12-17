package github.kasuminova.novaeng.mixin.minecraft.forge;

import net.minecraftforge.fml.common.DummyModContainer;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.ModMetadata;
import net.minecraftforge.fml.common.toposort.TopologicalSort;
import net.minecraftforge.fml.common.versioning.ArtifactVersion;
import net.minecraftforge.fml.common.versioning.DefaultArtifactVersion;
import org.junit.jupiter.api.Test;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OnlyOneItemLoadOrderTest {
    private static ModContainer mod(String id, String... after) {
        var metadata = new ModMetadata();
        metadata.modId = id;
        metadata.dependencies = new ArrayList<>();
        metadata.dependants = new ArrayList<>();
        for (var dependency : after) metadata.dependencies.add(new DefaultArtifactVersion(dependency, true));
        return new DummyModContainer(metadata) {
            @Override
            public List<ArtifactVersion> getDependencies() {
                return metadata.dependencies;
            }

            @Override
            public List<ArtifactVersion> getDependants() {
                return metadata.dependants;
            }
        };
    }

    private static void apply(List<ModContainer> mods) throws Exception {
        Map<String, ModContainer> byId = new LinkedHashMap<>();
        for (var mod : mods) byId.put(mod.getModId(), mod);
        var handler = MixinOnlyOneItemLoadOrder.class.getDeclaredMethod("nova$orderUnificationBeforeThermal",
            List.class, Map.class, CallbackInfo.class);
        handler.setAccessible(true);
        handler.invoke(new MixinOnlyOneItemLoadOrder() {
        }, mods, byId, new CallbackInfo("buildGraph", false));
    }

    private static List<ModContainer> sort(List<ModContainer> mods) {
        var graph = new TopologicalSort.DirectedGraph<ModContainer>();
        Map<String, ModContainer> byId = new LinkedHashMap<>();
        for (var mod : mods) {
            graph.addNode(mod);
            byId.put(mod.getModId(), mod);
        }
        for (var mod : mods) {
            for (var dependency : mod.getDependencies()) graph.addEdge(byId.get(dependency.getLabel()), mod);
            for (var dependant : mod.getDependants()) graph.addEdge(mod, byId.get(dependant.getLabel()));
        }
        return TopologicalSort.topologicalSort(graph);
    }

    @Test
    void unificationPrecedesThermalDespiteLateDiscoveryAndCoreDependencies() throws Exception {
        var thermal = mod("thermalexpansion");
        var prototype = mod("prototype_eng", "thermalexpansion");
        var core = mod("novaeng_core", "prototype_eng");
        var ooi = mod("only_one_item");
        var mods = List.of(thermal, prototype, core, ooi);
        assertTrue(sort(mods).indexOf(thermal) < sort(mods).indexOf(ooi));

        apply(mods);
        var sorted = sort(mods);
        assertTrue(sorted.indexOf(ooi) < sorted.indexOf(thermal));
        assertTrue(sorted.indexOf(thermal) < sorted.indexOf(prototype));
        assertTrue(sorted.indexOf(prototype) < sorted.indexOf(core));
        apply(mods);
        assertEquals(1, ooi.getDependants().size());
    }

    @Test
    void absentThermalLeavesOtherUnificationOrderingAlone() throws Exception {
        var ooi = mod("only_one_item");
        apply(List.of(ooi, mod("novaeng_core")));
        assertTrue(ooi.getDependants().isEmpty());
        apply(List.of(mod("thermalexpansion")));
    }
}
