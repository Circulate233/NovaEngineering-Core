package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import ae2.api.config.Actionable;
import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.component.MachineHatches;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.event.MachineTickEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.network.MachineNetworkDevice;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class TokamakReactorMk2Machine {
    public static final String TITLE = "tile.novaeng_core.mk2.name";
    public static final ResourceLocation POOL_ID = id("mk2/recipes");
    private static final long HATCH_CAPACITY = 100_000_000;
    private static final long HATCH_CHARGE_RATE = 10_000;
    private static final ComponentType<MachineInstance, Ignition> IGNITION =
        new ComponentType<>(id("mk2/ignition"), _ -> new Ignition(), ObjectLists.emptyList());
    private static final ComponentType<MachineInstance, NetworkRecipeWork> NETWORK =
        NetworkRecipeWork.component(id("mk2/network_work"), MachineNetworkDevice.DEFAULT, NetworkWorkRequirements.EMPTY);
    private static final MachineComponentCodec<Ignition> CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, Ignition state) {
            var saved = new NBTTagCompound();
            saved.setLong("Charge", state.charge);
            saved.setLong("Ignition", state.level);
            return saved;
        }

        @Override
        public Ignition restore(MachineInstance owner, Ignition state, NBTTagCompound saved) {
            state.charge = saved.getLong("Charge");
            state.level = saved.getLong("Ignition");
            return state;
        }
    };
    private static final MachineType TYPE = MachineType.builder(id("mk2"), () -> TITLE, id("mk2/structure"))
                                                       .saveRevision("tokamak-reactor-mk2-v1").recipePool(POOL_ID).requiresNetwork(true).recreated(NETWORK)
                                                       .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC).component(IGNITION, CODEC)
                                                       .onEvent(MachineStructureUpdateEvent.class, event -> {
                                                           if (!event.formed()) get(event.machine()).level = 0;
                                                       })
                                                       .onEvent(MachineTickEvent.Post.class, CallbackThread.ASYNC, TokamakReactorMk2Machine::tick)
                                                       .onEvent(MachineGuiInfoEvent.class, event -> {
                                                           var state = get(event.machine());
                                                           long capacity = MachineHatches.get(event.machine()).energyInputs().size() * HATCH_CAPACITY;
                                                           event.addLine(new TextComponentTranslation("novaeng.mk2.gui.charge", state.charge, capacity));
                                                       })
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16)).build();

    private TokamakReactorMk2Machine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static Ignition get(MachineInstance machine) {
        return machine.components().get(IGNITION);
    }

    private static void tick(MachineTickEvent.Post event) {
        var machine = event.machine();
        var state = get(machine);
        if (!machine.canProcessRecipes()) {
            state.level = 0;
            return;
        }
        var hatches = MachineHatches.get(machine).energyInputs();
        long capacity = HATCH_CAPACITY * hatches.size();
        state.charge = Math.min(state.charge, capacity);
        for (var hatch : hatches) {
            long request = Math.min(capacity - state.charge, HATCH_CHARGE_RATE);
            if (request == 0) break;
            state.charge += hatch.extractEnergy(request, Actionable.MODULATE);
        }
        if (state.continued) {
            state.idleTicks = 0;
            state.continued = false;
        } else if (state.level != 0 && ++state.idleTicks >= 2) {
            state.level = 0;
        }
    }

    public static final class Ignition {
        private long charge;
        private long level;
        private int idleTicks;
        private boolean continued;

        public boolean canStart(long required) {
            return level >= required || charge >= required;
        }

        public void start(long required) {
            if (level < required) {
                charge -= required;
                level = required;
            }
            continueReaction();
        }

        public void continueReaction() {
            continued = true;
        }
    }
}
