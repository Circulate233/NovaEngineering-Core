package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.network.MachineNetworkDevice;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.MAX_CONCURRENT_PROCESSES;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.legacyCircuit;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class StrongColdFissionReactorMachine {
    public static final ResourceLocation ID = id("reactor_ic2_2");
    public static final IntList RATES = IntList.of(1, 2, 5, 10, 20, 30, 40);
    public static final String TITLE = "tile.novaeng_core.reactor_ic2_2.name";
    public static final ResourceLocation POOL_ID = id("reactor_ic2_2/recipes");
    public static final ResourceLocation REACTION = id("reactor_ic2_2/reaction");
    public static final ResourceLocation COOLANT = id("reactor_ic2_2/coolant");
    public static final int COOLANT_CAPACITY = 750_000;
    private static final ComponentType<MachineInstance, State> STATE =
        new ComponentType<>(id("reactor_ic2_2/core"), _ -> new State(), ObjectLists.emptyList());
    private static final ComponentType<MachineInstance, NetworkRecipeWork> NETWORK =
        NetworkRecipeWork.component(id("reactor_ic2_2/network_work"), MachineNetworkDevice.DEFAULT, NetworkWorkRequirements.EMPTY);
    private static final MachineComponentCodec<State> CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, State state) {
            var saved = new NBTTagCompound();
            saved.setInteger("Fuel", state.fuel);
            saved.setInteger("FuelType", state.fuelType);
            saved.setInteger("Coolant", state.coolant);
            saved.setInteger("RateSetting", state.rateSetting);
            return saved;
        }

        @Override
        public State restore(MachineInstance owner, State state, NBTTagCompound saved) {
            state.fuel = saved.getInteger("Fuel");
            state.fuelType = saved.getInteger("FuelType");
            state.coolant = saved.getInteger("Coolant");
            state.loadCircuit = !saved.hasKey("RateSetting", 99);
            state.rateSetting = Math.clamp(saved.getInteger("RateSetting"), 0, RATES.size() - 1);
            return state;
        }
    };
    private static final MachineType TYPE = MachineType.builder(ID, () -> TITLE, id("reactor_ic2_2/structure"))
                                                       .saveRevision("strong-cold-fission-v1").recipePool(POOL_ID).requiresNetwork(true).recreated(NETWORK)
                                                       .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC).component(STATE, CODEC).controllerInventorySlots(1)
                                                       .attribute(MAX_CONCURRENT_PROCESSES, 2)
                                                       .workSlot(new WorkSlotDefinition("novaeng.strong_cold_fission_reactor.thread.reaction", ObjectSets.singleton(REACTION)))
                                                       .workSlot(new WorkSlotDefinition("novaeng.strong_cold_fission_reactor.thread.coolant", ObjectSets.singleton(COOLANT)))
                                                       .onEvent(MachineLifecycleEvent.Loaded.class, StrongColdFissionReactorMachine::loadCircuit)
                                                       .onEvent(MachineGuiInfoEvent.class, StrongColdFissionReactorMachine::gui)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(24, 16)).build();

    private StrongColdFissionReactorMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static State get(MachineInstance machine) {
        return machine.components().get(STATE);
    }

    private static void loadCircuit(MachineLifecycleEvent.Loaded event) {
        var state = get(event.machine());
        if (!state.loadCircuit) return;
        char circuit = legacyCircuit(event.context().host().controllerInventory().getStack(0));
        state.rateSetting = circuit >= 'a' && circuit <= 'f' ? circuit - 'a' + 1 : 0;
        state.loadCircuit = false;
    }

    private static void gui(MachineGuiInfoEvent event) {
        var state = get(event.machine());
        event.addLine(new TextComponentTranslation("novaeng.reactor_ic2_2.gui.fuel", state.fuel,
            new TextComponentTranslation("novaeng.reactor_ic2_2.fuel." + state.fuelType)));
        event.addLine(new TextComponentTranslation("novaeng.reactor_ic2_2.gui.coolant", state.coolant, COOLANT_CAPACITY));
        if (state.coolant < 25_000)
            event.addLine(new TextComponentTranslation("novaeng.reactor_ic2_2.gui.coolant_low"));
        event.addLine(new TextComponentTranslation("novaeng.reactor_ic2_2.gui.rate", state.rate(), 500_000 * state.rate()));
    }

    public static final class State {
        private int fuel;
        private int fuelType;
        private int coolant;
        private int rateSetting;
        private boolean loadCircuit;

        public int fuel() {
            return fuel;
        }

        public int fuelType() {
            return fuelType;
        }

        public int coolant() {
            return coolant;
        }

        public int rate() {
            return RATES.getInt(rateSetting);
        }

        public int rateSetting() {
            return rateSetting;
        }

        public void selectRate(int setting) {
            rateSetting = setting;
        }

        public void load(int type, int amount) {
            fuelType = type;
            fuel = amount;
        }

        public void addCoolant(int amount) {
            coolant = Math.min(COOLANT_CAPACITY, coolant + amount);
        }

        public void burn(int amount) {
            fuel -= amount * 50;
            coolant -= amount * 150;
            if (fuel == 0 && fuelType == 1) fuelType = 0;
        }
    }
}
