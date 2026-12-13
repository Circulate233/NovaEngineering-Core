package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.storage.ReconfigurableHatch;
import com.circulation.prototype_eng.api.storage.ResourceHatchConfiguration;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import me.ramidzkh.mekae2.ae2.AEGasKeyType;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.structureHatch;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class NeutronActivatorMachine {
    public static final ResourceLocation ID = id("neutron_activator");
    public static final ResourceLocation STRUCTURE_ID = id("neutron_activator/structure");
    public static final ResourceLocation POOL_ID = id("neutron_activator/recipes");
    private static final BlockPos MODIFIER_HATCH = new BlockPos(-2, 0, 0);
    private static final ComponentType<MachineInstance, StructureModifiers> STRUCTURE_MODIFIERS =
        new ComponentType<>(id("neutron_activator/structure_modifiers"),
            _ -> new StructureModifiers(), ObjectLists.emptyList());
    private static final MachineComponentCodec<StructureModifiers> STRUCTURE_MODIFIERS_CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, StructureModifiers state) {
            var tag = new NBTTagCompound();
            tag.setInteger("Tier", state.tier);
            return tag;
        }

        @Override
        public StructureModifiers restore(MachineInstance owner, StructureModifiers state, NBTTagCompound tag) {
            state.tier = tag.getInteger("Tier");
            return state;
        }
    };

    private static final MachineType TYPE = MachineType.builder(ID,
                                                           () -> "tile.novaeng_core.neutron_activator.name", STRUCTURE_ID)
                                                       .saveRevision("neutron-activator-v1")
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(false)
                                                       .attribute(StandardMachineAttributes.PROCESS_PARALLELISM, 8)
                                                       .attribute(StandardMachineAttributes.MAX_PROCESS_PARALLELISM, 8)
                                                       .component(STRUCTURE_MODIFIERS, STRUCTURE_MODIFIERS_CODEC)
                                                       .onEvent(MachineStructureUpdateEvent.class, StructureModifiers::structure)
                                                       .onEvent(MachineLifecycleEvent.Loaded.class, event -> StructureModifiers.loaded(event.machine()))
                                                       .crossRecipeProcessing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private NeutronActivatorMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }

    public static int modifierTier(MachineInstance machine) {
        return machine.components().get(STRUCTURE_MODIFIERS).tier;
    }

    public static final class StructureModifiers {
        private int tier;

        private StructureModifiers() {
        }

        private static void structure(MachineStructureUpdateEvent event) {
            refresh(event.machine(), event.formed());
        }

        private static void loaded(MachineInstance machine) {
            refresh(machine, true);
        }

        private static void refresh(MachineInstance machine, boolean formed) {
            var state = machine.components().get(STRUCTURE_MODIFIERS);
            state.tier = 0;
            if (!formed) return;
            var binding = structureHatch(machine, MODIFIER_HATCH);
            if (binding.resource() == null || !(binding.provider() instanceof ReconfigurableHatch hatch)
                || !(hatch.effectiveConfiguration() instanceof ResourceHatchConfiguration resource)
                || resource.output() == null
                || !resource.output().capacities().containsKey(AEGasKeyType.TYPE)) return;

            int tier = hatch.tier().level();
            if (tier >= 6 && tier <= 8) state.tier = tier;
        }
    }
}
