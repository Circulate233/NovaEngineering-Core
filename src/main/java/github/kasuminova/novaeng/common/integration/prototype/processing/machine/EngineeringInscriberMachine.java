package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.energy.EnergyHatchConfiguration;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.network.MachineNetworkDevice;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.storage.ReconfigurableHatch;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.structureHatch;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class EngineeringInscriberMachine {
    public static final ResourceLocation ID = id("engineering_inscriber");
    public static final ResourceLocation STRUCTURE_ID = id("engineering_inscriber/structure");
    public static final ResourceLocation POOL_ID = id("engineering_inscriber/recipes");
    private static final BlockPos MODIFIER_HATCH = new BlockPos(0, 1, 0);
    private static final ComponentType<MachineInstance, NetworkRecipeWork> NETWORK_WORK =
        NetworkRecipeWork.component(id("engineering_inscriber/network_work"),
            MachineNetworkDevice.DEFAULT, NetworkWorkRequirements.EMPTY);
    private static final ComponentType<MachineInstance, StructureModifiers> STRUCTURE_MODIFIERS =
        new ComponentType<>(id("engineering_inscriber/structure_modifiers"),
            _ -> new StructureModifiers(), ObjectLists.emptyList());
    private static final MachineComponentCodec<StructureModifiers> STRUCTURE_MODIFIERS_CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, StructureModifiers state) {
            var tag = new NBTTagCompound();
            tag.setByte("Tier", (byte) state.tier);
            return tag;
        }

        @Override
        public StructureModifiers restore(MachineInstance owner, StructureModifiers state, NBTTagCompound tag) {
            state.tier = tag.getByte("Tier");
            return state;
        }
    };

    private static final MachineType TYPE = MachineType.builder(ID,
                                                           () -> "tile.novaeng_core.engineering_inscriber.name", STRUCTURE_ID)
                                                       .saveRevision("engineering-inscriber-v1")
                                                       .attribute(StandardMachineAttributes.PROCESS_PARALLELISM, 8)
                                                       .attribute(StandardMachineAttributes.MAX_PROCESS_PARALLELISM, 256)
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(true)
                                                       .component(STRUCTURE_MODIFIERS, STRUCTURE_MODIFIERS_CODEC)
                                                       .onEvent(MachineStructureUpdateEvent.class, StructureModifiers::structure)
                                                       .onEvent(MachineLifecycleEvent.Loaded.class, event -> StructureModifiers.loaded(event.machine()))
                                                       .recreated(NETWORK_WORK)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private EngineeringInscriberMachine() {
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
            if (binding.energyInput() == null || !(binding.provider() instanceof ReconfigurableHatch hatch)
                || !(hatch.effectiveConfiguration() instanceof EnergyHatchConfiguration energy)
                || energy.input() == null) return;
            int tier = hatch.tier().level();
            if (tier >= 4 && tier <= 6) state.tier = tier;
        }
    }
}
