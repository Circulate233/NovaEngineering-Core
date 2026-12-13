package github.kasuminova.novaeng.common.integration.prototype.processing.component;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.AEKey;
import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.component.MachineHatches;
import com.circulation.prototype_eng.api.machine.event.ControllerInventoryEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.event.RecipeCheckEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.requirement.MachineRecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.storage.ResourceHatch;
import com.circulation.prototype_eng.api.structure.MachineStructureHost;
import com.circulation.prototype_eng.api.structure.StructureTransform;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.SpecializedAssemblyLineMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.PositionedResourceRequirement;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;

import java.util.List;
import java.util.Map;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

/**
 * Caches positioned ports and the controller's marker at their update boundaries.
 */
public final class AssemblyLineState implements MachineRecipeRequirements {
    public static final ComponentType<MachineInstance, AssemblyLineState> TYPE =
        new ComponentType<>(id("assembly_line/state"), AssemblyLineState::new, ObjectLists.emptyList());
    public static final MachineComponentCodec<AssemblyLineState> CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, AssemblyLineState state) {
            return new NBTTagCompound();
        }

        @Override
        public AssemblyLineState restore(MachineInstance owner, AssemblyLineState state, NBTTagCompound tag) {
            return state;
        }
    };

    private final Map<String, List<ResourceHatch>> ports = new Object2ObjectOpenHashMap<>();
    private final List<RecipeRequirement<?>> requirements;
    private AEItemKey marker;

    private AssemblyLineState(MachineInstance machine) {
        if (machine.type() == SpecializedAssemblyLineMachine.type()) {
            var essence = RegistryPackItems.HXS.genericStack(1).what();
            requirements = ObjectLists.singleton(PositionedResourceRequirement.triggerInput(id("assembly_line_plus/hxs"),
                owner -> triggerPort(owner, essence), essence, 40));
        } else {
            requirements = ObjectLists.emptyList();
        }
    }

    public static AssemblyLineState get(MachineInstance machine) {
        return machine.components().get(TYPE);
    }

    public static void markerLoaded(MachineLifecycleEvent.Loaded event) {
        var stack = event.context().host().controllerInventory().getStack(0);
        get(event.machine()).marker = stack != null && stack.what() instanceof AEItemKey item ? item : null;
    }

    public static void markerChanged(ControllerInventoryEvent event) {
        if (event.slot() != 0) return;
        var machine = event.machine();
        var stack = machine.lifecycle().host().controllerInventory().getStack(0);
        get(machine).marker = stack != null && stack.what() instanceof AEItemKey item ? item : null;
    }

    public static void gui(MachineGuiInfoEvent event) {
        var marker = get(event.machine()).marker;
        if (marker == null) {
            event.addLine(new TextComponentTranslation("novaeng.assembly_line_plus.gui.unmarked"));
            event.addLine(new TextComponentTranslation("novaeng.assembly_line_plus.gui.instructions"));
        } else {
            event.addLine(new TextComponentTranslation("novaeng.assembly_line_plus.gui.marker",
                marker.getReadOnlyStack().getDisplayName()));
        }
    }

    public static void structure(MachineStructureUpdateEvent event) {
        var state = get(event.machine());
        state.ports.clear();
        var lifecycle = event.machine().lifecycle();
        if (!event.formed() || lifecycle == null || !(lifecycle.host() instanceof MachineStructureHost host)) return;
        var configuration = host.structureConfiguration();
        if (configuration == null) return;
        var transform = StructureTransform.of(configuration.orientation());
        var anchor = host.identity().controllerPos();
        int length = 1;
        var match = lifecycle.structureMatch();
        if (match != null) for (var child : match.children())
            if (child.structure().id().getPath().equals("assembly_line/line")) length = child.repetitions();
        for (int i = 0; i < 4; i++) {
            state.bind(host, transform.applyAt(anchor, new BlockPos(0, -3, i + 1)), "input_" + i);
            state.bind(host, transform.applyAt(anchor, new BlockPos(-1, -3, i + 1)), "fluid_input_" + i);
            state.bind(host, transform.applyAt(anchor, new BlockPos(1, -3, i + 1)), "fluid_input_" + i);
        }
        for (int i = 0; i < length; i++)
            state.bind(host, transform.applyAt(anchor, new BlockPos(0, -3, i + 5)), "input_line_" + i);
        state.bind(host, transform.applyAt(anchor, new BlockPos(0, -2, length + 5)), "output_line_end");
        event.machine().attributes().setBase(StandardMachineAttributes.MAX_CONCURRENT_PROCESSES, 4 + length);
    }

    private static ResourceHatch triggerPort(MachineInstance machine, AEKey key) {
        for (var hatch : MachineHatches.get(machine).resources()) {
            var storage = hatch.input();
            if (storage != null && storage.availableAmount(key) >= 1) return hatch;
        }
        return null;
    }

    public static ProcessResult checkMarker(RecipeCheckEvent event) {
        var marker = get(event.machine()).marker;
        if (marker == null) return new ProcessResult.Blocked("novaeng.assembly_line_plus.gui.instructions");
        for (var requirement : event.process().recipe().orderedRequirements()) {
            if (requirement.payload() instanceof PositionedResourceRequirement positioned
                && positioned.output() && positioned.candidates().contains(marker)) {
                return ProcessResult.SUCCESS;
            }
            if (requirement.type() == RecipeRequirements.RESOURCES && requirement.payload() instanceof ResourceRequirement resources) {
                for (var product : resources.outputs()) {
                    if (marker.equals(product.what())) return ProcessResult.SUCCESS;
                }
            }
        }
        return new ProcessResult.Blocked("novaeng.assembly_line_plus.gui.no_matching_recipe");
    }

    @Override
    public List<RecipeRequirement<?>> requirementsFor(MachineRecipe recipe) {
        return requirements;
    }

    public List<ResourceHatch> ports(String tag) {
        return ports.getOrDefault(tag, ObjectLists.emptyList());
    }

    public ResourceHatch port(String tag) {
        var group = ports(tag);
        return group.isEmpty() ? null : group.getFirst();
    }

    private void bind(MachineStructureHost host, BlockPos position, String tag) {
        var hatch = host.hatchesAt(position).resource();
        if (hatch != null) ports.computeIfAbsent(tag, _ -> new ObjectArrayList<>()).add(hatch);
    }
}
