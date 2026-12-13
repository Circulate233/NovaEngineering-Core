package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.event.ControllerInventoryEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.event.MachineTickEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DraconicEquipment;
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
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class MoltenCastingMachine {
    public static final String TITLE = "tile.novaeng_core.molten_casting.name";
    public static final ResourceLocation POOL_ID = id("molten_casting/recipes");
    public static final ResourceLocation HEAT = id("molten_casting/heat");
    public static final ResourceLocation CAST = id("molten_casting/cast");
    public static final ResourceLocation COOL = id("molten_casting/cool");
    private static final ComponentType<MachineInstance, State> STATE =
        new ComponentType<>(id("molten_casting/thermal"), _ -> new State(), ObjectLists.emptyList());
    private static final MachineComponentCodec<State> CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, State state) {
            var data = new NBTTagCompound();
            data.setDouble("Temperature", state.temperature);
            data.setInteger("Cooling", state.cooling);
            return data;
        }

        @Override
        public State restore(MachineInstance owner, State state, NBTTagCompound data) {
            state.temperature = Math.max(300, data.getDouble("Temperature"));
            state.cooling = data.getInteger("Cooling");
            return state;
        }
    };
    private static final MachineType TYPE = MachineType.builder(id("molten_casting"), () -> TITLE, id("molten_casting/structure"))
                                                       .saveRevision("molten-casting-v1").recipePool(POOL_ID).component(STATE, CODEC).controllerInventorySlots(2)
                                                       .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC).attribute(MAX_CONCURRENT_PROCESSES, 3).attribute(MAX_PROCESS_PARALLELISM, 512)
                                                       .workSlot(new WorkSlotDefinition("novaeng.molten_casting.thread.heating", ObjectSets.singleton(HEAT)))
                                                       .workSlot(new WorkSlotDefinition("novaeng.molten_casting.thread.casting", ObjectSets.singleton(CAST)))
                                                       .workSlot(new WorkSlotDefinition("novaeng.molten_casting.thread.cooling", ObjectSets.singleton(COOL)))
                                                       .onEvent(ControllerInventoryEvent.class, event -> get(event.machine()).equipment.update(event))
                                                       .onEvent(MachineLifecycleEvent.Loaded.class, event -> get(event.machine()).equipment.load(event))
                                                       .onEvent(MachineTickEvent.Normal.class, CallbackThread.ASYNC, event -> {
                                                           var state = get(event.machine());
                                                           if (!state.heated) state.cool(20);
                                                           state.heated = false;
                                                       })
                                                       .onEvent(MachineGuiInfoEvent.class, event -> {
                                                           var state = get(event.machine());
                                                           event.addLine(new TextComponentTranslation("novaeng.molten_casting.gui.temperature", Math.round(state.effectiveTemperature())));
                                                           if (state.cooling > 0)
                                                               event.addLine(new TextComponentTranslation("novaeng.molten_casting.failed.cooling.0", state.cooling));
                                                           int level = state.equipmentLevel();
                                                           if (level > 0)
                                                               event.addLine(new TextComponentTranslation(level == 2 ? "jei.ctrl.ex.chaos" : "jei.ctrl.ex.dragon"));
                                                       })
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(48, 16))
                                                       .build();

    private MoltenCastingMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static State get(MachineInstance machine) {
        return machine.components().get(STATE);
    }

    public static final class State {
        private final DraconicEquipment equipment = new DraconicEquipment();
        private double temperature = 300;
        private int cooling;
        private boolean heated;

        public int equipmentLevel() {
            return equipment.level();
        }

        public double temperature() {
            return temperature;
        }

        public double effectiveTemperature() {
            return temperature + equipmentLevel() * 500;
        }

        public int cooling() {
            return cooling;
        }

        public void prepareCooling(int amount) {
            cooling = amount;
        }

        public void finishCoolingCycle() {
            cooling--;
            cool(temperature * 0.005);
        }

        public void cool(double amount) {
            temperature = Math.max(300, temperature - amount);
        }

        public void heat(double rate, double target) {
            temperature = temperature < target ? Math.min(temperature + rate, target) : Math.max(target, temperature - 1);
            heated = true;
        }
    }
}
