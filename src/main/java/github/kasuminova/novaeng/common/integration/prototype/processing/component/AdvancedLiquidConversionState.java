package github.kasuminova.novaeng.common.integration.prototype.processing.component;

import ae2.api.stacks.AEKeyType;
import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.storage.ReconfigurableHatch;
import com.circulation.prototype_eng.api.storage.ResourceHatchConfiguration;
import com.circulation.prototype_eng.api.structure.MachineStructureHost;
import com.circulation.prototype_eng.api.structure.StructureTransform;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

/**
 * Captures the four legacy vacuum-hatch modifiers at PE structure-update boundaries.
 */
public final class AdvancedLiquidConversionState {
    public static final int INPUT_A = 1;
    public static final int INPUT_B = 1 << 1;
    public static final int OUTPUT_A = 1 << 2;
    public static final int OUTPUT_B = 1 << 3;
    public static final ComponentType<MachineInstance, AdvancedLiquidConversionState> TYPE =
        new ComponentType<>(id("advanced_liquid_conversion_machine/structure_modifiers"),
            _ -> new AdvancedLiquidConversionState(), ObjectLists.emptyList());
    public static final MachineComponentCodec<AdvancedLiquidConversionState> CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, AdvancedLiquidConversionState state) {
            var tag = new NBTTagCompound();
            tag.setInteger("Hatches", state.hatches);
            return tag;
        }

        @Override
        public AdvancedLiquidConversionState restore(MachineInstance owner, AdvancedLiquidConversionState state, NBTTagCompound tag) {
            state.hatches = tag.getInteger("Hatches");
            return state;
        }
    };
    private static final BlockPos INPUT_A_POSITION = new BlockPos(-1, 1, 0);
    private static final BlockPos INPUT_B_POSITION = new BlockPos(1, 0, 0);
    private static final BlockPos OUTPUT_A_POSITION = new BlockPos(1, 1, 0);
    private static final BlockPos OUTPUT_B_POSITION = new BlockPos(-1, 0, 0);
    private int hatches;

    private AdvancedLiquidConversionState() {
    }

    public static boolean has(MachineInstance machine, int hatch) {
        var state = machine.components().get(TYPE);
        return state != null && (state.hatches & hatch) != 0;
    }

    public static void structure(MachineStructureUpdateEvent event) {
        refresh(event.machine(), event.formed());
    }

    public static void loaded(MachineInstance machine) {
        refresh(machine, true);
    }

    private static void refresh(MachineInstance machine, boolean formed) {
        var state = machine.components().get(TYPE);
        state.hatches = 0;
        if (!formed || !(machine.lifecycle().host() instanceof MachineStructureHost host)) return;

        var configuration = host.structureConfiguration();
        if (configuration == null) return;
        var transform = StructureTransform.of(configuration.orientation());
        var anchor = host.identity().controllerPos();
        state.hatches |= check(host, transform.applyAt(anchor, INPUT_A_POSITION), true) ? INPUT_A : 0;
        state.hatches |= check(host, transform.applyAt(anchor, INPUT_B_POSITION), true) ? INPUT_B : 0;
        state.hatches |= check(host, transform.applyAt(anchor, OUTPUT_A_POSITION), true) ? OUTPUT_A : 0;
        state.hatches |= check(host, transform.applyAt(anchor, OUTPUT_B_POSITION), false) ? OUTPUT_B : 0;
    }

    private static boolean check(MachineStructureHost host, BlockPos position, boolean input) {
        var binding = host.hatchesAt(position);
        if (binding.resource() == null || !(binding.provider() instanceof ReconfigurableHatch hatch)
            || hatch.tier().level() != 8 || !(hatch.effectiveConfiguration() instanceof ResourceHatchConfiguration(
            ResourceHatchConfiguration.Side input1, ResourceHatchConfiguration.Side output
        )))
            return false;
        var side = input ? input1 : output;
        return side != null && side.capacities().containsKey(AEKeyType.fluids());
    }
}
