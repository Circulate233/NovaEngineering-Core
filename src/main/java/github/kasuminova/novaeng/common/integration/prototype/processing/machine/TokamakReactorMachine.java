package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.event.MachineTickEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.network.MachineNetworkDevice;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.MAX_CONCURRENT_PROCESSES;
import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.MAX_PROCESS_PARALLELISM;
import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.PROCESS_PARALLELISM;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class TokamakReactorMachine {
    public static final String TITLE = "tile.novaeng_core.tokmak_reactor.name";
    public static final ResourceLocation POOL_ID = id("tokmak_reactor/recipes");
    public static final ResourceLocation REACTION = id("tokmak_reactor/reaction");
    public static final ResourceLocation HEATING = id("tokmak_reactor/heating");
    public static final int IGNITION = 20_000;
    public static final int LIMIT = 80_000;
    private static final ComponentType<MachineInstance, ThermalCore> CORE =
        new ComponentType<>(id("tokmak_reactor/core"), _ -> new ThermalCore(), ObjectLists.emptyList());
    private static final ComponentType<MachineInstance, NetworkRecipeWork> NETWORK =
        NetworkRecipeWork.component(id("tokmak_reactor/network_work"), MachineNetworkDevice.DEFAULT, NetworkWorkRequirements.EMPTY);
    private static final MachineComponentCodec<ThermalCore> CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, ThermalCore core) {
            var saved = new NBTTagCompound();
            saved.setInteger("Temperature", core.temperature);
            return saved;
        }

        @Override
        public ThermalCore restore(MachineInstance owner, ThermalCore core, NBTTagCompound saved) {
            core.temperature = Math.clamp(saved.getInteger("Temperature"), 300, LIMIT);
            return core;
        }
    };
    private static final MachineType TYPE = MachineType.builder(id("tokmak_reactor"), () -> TITLE, id("tokmak_reactor/structure"))
                                                       .saveRevision("tokamak-reactor-v1").recipePool(POOL_ID).requiresNetwork(true).recreated(NETWORK)
                                                       .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC).component(CORE, CODEC)
                                                       .attribute(MAX_CONCURRENT_PROCESSES, 2).attribute(PROCESS_PARALLELISM, 20).attribute(MAX_PROCESS_PARALLELISM, 20)
                                                       .workSlot(new WorkSlotDefinition("novaeng.tokmak_reactor.thread.heating", ObjectSets.singleton(HEATING)))
                                                       .workSlot(new WorkSlotDefinition("novaeng.tokmak_reactor.thread.fusion", ObjectSets.singleton(REACTION)))
                                                       .onEvent(MachineTickEvent.Post.class, CallbackThread.ASYNC, event -> get(event.machine()).passiveCooling())
                                                       .onEvent(MachineGuiInfoEvent.class, event -> {
                                                           int temperature = get(event.machine()).temperature();
                                                           event.addLine(new TextComponentTranslation("novaeng.tokmak_reactor.gui.temperature", temperature));
                                                           if (temperature < 10_000)
                                                               event.addLine(new TextComponentTranslation("novaeng.tokmak_reactor.cold"));
                                                       })
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(12, 16)).build();

    private TokamakReactorMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static ThermalCore get(MachineInstance machine) {
        return machine.components().get(CORE);
    }

    public static final class ThermalCore {
        private int temperature = 300;
        private boolean heated;

        public int temperature() {
            return temperature;
        }

        public void warm() {
            int rate = temperature >= 20_000 ? 10 : temperature >= 15_000 ? 12
                : temperature >= 10_000 ? 24 : temperature >= 5_000 ? 36 : 48;
            temperature = Math.min(IGNITION + 20, temperature + rate / 2);
            heated = true;
        }

        public void fuse(int parallelism) {
            temperature = Math.min(LIMIT, temperature + 10 * parallelism);
            heated = true;
        }

        private void passiveCooling() {
            if (!heated) {
                int rate = temperature >= 20_000 ? 8 : temperature >= 15_000 ? 6
                    : temperature >= 10_000 ? 4 : temperature >= 5_000 ? 2 : 1;
                temperature = Math.max(300, temperature - rate);
            }
            heated = false;
        }
    }
}
