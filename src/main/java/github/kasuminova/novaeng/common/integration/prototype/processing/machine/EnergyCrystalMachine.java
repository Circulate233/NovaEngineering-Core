package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.storage.ReconfigurableHatch;
import com.circulation.prototype_eng.api.storage.ResourceHatchConfiguration;
import com.circulation.prototype_eng.api.structure.MachineStructureHost;
import com.circulation.prototype_eng.api.structure.StructureTransform;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class EnergyCrystalMachine {
    public static final ResourceLocation ID = id("energy_crystal");
    public static final ResourceLocation STRUCTURE_ID = id("energy_crystal/structure");
    public static final ResourceLocation POOL_ID = id("energy_crystal/recipes");
    public static final int VACUUM_INPUT_LEFT = 1;
    public static final int VACUUM_INPUT_RIGHT = 1 << 1;
    public static final int SUPER_INPUT_BUS = 1 << 2;
    public static final ComponentType<MachineInstance, StructureModifiers> MODIFIERS =
        new ComponentType<>(id("energy_crystal/structure_modifiers"), _ -> new StructureModifiers(), ObjectLists.emptyList());
    public static final MachineComponentCodec<StructureModifiers> MODIFIERS_CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, StructureModifiers state) {
            var tag = new NBTTagCompound();
            tag.setInteger("Hatches", state.hatches);
            return tag;
        }

        @Override
        public StructureModifiers restore(MachineInstance owner, StructureModifiers state, NBTTagCompound tag) {
            state.hatches = tag.getInteger("Hatches");
            return state;
        }
    };
    private static final BlockPos LEFT_VACUUM_INPUT = new BlockPos(-4, 12, 4);
    private static final BlockPos RIGHT_VACUUM_INPUT = new BlockPos(4, 12, 4);
    private static final BlockPos SUPER_INPUT = new BlockPos(0, 0, 1);
    private static final MachineType TYPE = MachineType.builder(ID,
                                                           () -> "tile.novaeng_core.energy_crystal.name", STRUCTURE_ID)
                                                       .saveRevision("energy-crystal-v1")
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(false)
                                                       .component(MODIFIERS, MODIFIERS_CODEC)
                                                       .onEvent(MachineStructureUpdateEvent.class, StructureModifiers::structure)
                                                       .onEvent(MachineLifecycleEvent.Loaded.class, event -> StructureModifiers.loaded(event.machine()))
                                                       .crossRecipeProcessing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private EnergyCrystalMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }

    public static boolean hasModifier(MachineInstance machine, int modifier) {
        return (machine.components().get(MODIFIERS).hatches & modifier) != 0;
    }

    public static final class StructureModifiers {
        private int hatches;

        private StructureModifiers() {
        }

        private static void structure(MachineStructureUpdateEvent event) {
            refresh(event.machine(), event.formed());
        }

        private static void loaded(MachineInstance machine) {
            refresh(machine, true);
        }

        private static void refresh(MachineInstance machine, boolean formed) {
            var state = machine.components().get(MODIFIERS);
            state.hatches = 0;
            if (!formed || !(machine.lifecycle().host() instanceof MachineStructureHost host)) return;
            var configuration = host.structureConfiguration();
            if (configuration == null) return;
            var transform = StructureTransform.of(configuration.orientation());
            var anchor = host.identity().controllerPos();
            if (hatch(host, transform.applyAt(anchor, LEFT_VACUUM_INPUT), 8))
                state.hatches |= VACUUM_INPUT_LEFT;
            if (hatch(host, transform.applyAt(anchor, RIGHT_VACUUM_INPUT), 8))
                state.hatches |= VACUUM_INPUT_RIGHT;
            if (hatch(host, transform.applyAt(anchor, SUPER_INPUT), 7))
                state.hatches |= SUPER_INPUT_BUS;
        }

        private static boolean hatch(MachineStructureHost host, BlockPos position, int tier) {
            var binding = host.hatchesAt(position);
            return binding.resource() != null && binding.provider() instanceof ReconfigurableHatch hatch
                && hatch.tier().level() == tier
                && hatch.effectiveConfiguration() instanceof ResourceHatchConfiguration configuration
                && configuration.input() != null;
        }
    }
}
