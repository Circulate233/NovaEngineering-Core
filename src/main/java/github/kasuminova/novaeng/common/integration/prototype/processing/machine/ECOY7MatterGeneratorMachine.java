package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.energy.EnergyHatchConfiguration;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.network.MachineNetworkDevice;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import com.circulation.prototype_eng.api.storage.ReconfigurableHatch;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.jetbrains.annotations.Nullable;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.legacyCircuit;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.structureHatch;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ECOY7MatterGeneratorMachine {
    public static final ResourceLocation ID = id("eco_y7");
    public static final int REMOVAL_MODE = 6;
    public static final String TITLE = "tile.novaeng_core.eco_y7.name";
    public static final ResourceLocation POOL_ID = id("eco_y7/recipes");
    private static final BlockPos POWER_HATCH = new BlockPos(0, -1, 0);
    private static final ComponentType<MachineInstance, State> STATE =
        new ComponentType<>(id("eco_y7/energy_field"), _ -> new State(), ObjectLists.emptyList());
    private static final ComponentType<MachineInstance, NetworkRecipeWork> NETWORK =
        NetworkRecipeWork.component(id("eco_y7/network_work"), MachineNetworkDevice.DEFAULT, NetworkWorkRequirements.EMPTY);
    private static final MachineComponentCodec<State> CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, State state) {
            var tag = new NBTTagCompound();
            if (state.capacitor != null) tag.setString("Capacitor", state.capacitor.name());
            tag.setInteger("Durability", state.durability);
            tag.setDouble("Field", state.field);
            tag.setDouble("FractionalOutput", state.fractionalOutput);
            tag.setInteger("Mode", state.mode);
            return tag;
        }

        @Override
        public State restore(MachineInstance owner, State state, NBTTagCompound tag) {
            var name = tag.getString("Capacitor");
            state.capacitor = name.isEmpty() ? null : Capacitor.valueOf(name);
            state.durability = tag.getInteger("Durability");
            state.field = tag.getDouble("Field");
            state.fractionalOutput = tag.getDouble("FractionalOutput");
            state.loadCircuit = !tag.hasKey("Mode", 99);
            state.mode = Math.clamp(tag.getInteger("Mode"), 0, REMOVAL_MODE);
            return state;
        }
    };
    private static final MachineType TYPE = MachineType.builder(ID, () -> TITLE, id("eco_y7/structure"))
                                                       .saveRevision("eco-y7-v1").recipePool(POOL_ID).requiresNetwork(true).recreated(NETWORK)
                                                       .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC).controllerInventorySlots(1).component(STATE, CODEC)
                                                       .onEvent(MachineLifecycleEvent.Loaded.class, ECOY7MatterGeneratorMachine::loadCircuit)
                                                       .onEvent(MachineStructureUpdateEvent.class, ECOY7MatterGeneratorMachine::structure)
                                                       .onEvent(MachineGuiInfoEvent.class, ECOY7MatterGeneratorMachine::gui)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(32, 16)).build();

    private ECOY7MatterGeneratorMachine() {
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
        state.selectMode(switch (circuit) {
            case '0' -> REMOVAL_MODE;
            case 'b', 'c', 'd', 'e', 'f' -> circuit - 'a';
            default -> 0;
        });
        state.loadCircuit = false;
    }

    private static void structure(MachineStructureUpdateEvent event) {
        var state = get(event.machine());
        state.energyTier = 0;
        if (!event.formed()) {
            state.field = 0;
            return;
        }
        var binding = structureHatch(event.machine(), POWER_HATCH);
        if (binding.energyInput() != null && binding.provider() instanceof ReconfigurableHatch hatch
            && hatch.effectiveConfiguration() instanceof EnergyHatchConfiguration energy && energy.input() != null) {
            state.energyTier = hatch.tier().level();
        }
    }

    private static void gui(MachineGuiInfoEvent event) {
        var state = get(event.machine());
        var cap = state.capacitor;
        if (cap == null) {
            event.addLine(new TextComponentTranslation("novaeng.eco_y7.capacitor_missing"));
            return;
        }
        event.addLine(new TextComponentTranslation("novaeng.eco_y7.gui.capacitor", cap.efficiency, state.durability, cap.durability));
        event.addLine(new TextComponentTranslation("novaeng.eco_y7.gui.energy", state.lastEnergy));
        if (state.overload() > 0) {
            event.addLine(new TextComponentTranslation("novaeng.eco_y7.gui.field", state.field, state.overload(), state.lastOutput));
        } else if (!state.removal()) {
            event.addLine(new TextComponentTranslation("novaeng.eco_y7.gui.yield", cap.efficiency * state.hatchYield()));
        }
    }

    public enum Capacitor {
        WYVERN("draconicevolution:wyvern_energy_core", 0, .25, 5_000),
        STELLAR("enderio:item_capacitor_stellar", 0, .5, 15_000),
        LAPOTRON("mets:te", 24, .75, 100_000),
        DRACONIC("draconicevolution:draconic_energy_core", 0, 1, 40_000),
        CHAOTIC("draconicadditions:chaotic_energy_core", 0, 2, 200_000),
        INFINITE("avaritiaio:infinitecapacitor", 0, 10, 1_000_000);

        public final String item;
        public final int meta;
        public final double efficiency;
        public final int durability;

        Capacitor(String item, int meta, double efficiency, int durability) {
            this.item = item;
            this.meta = meta;
            this.efficiency = efficiency;
            this.durability = durability;
        }
    }

    public static final class State {
        private @Nullable Capacitor capacitor;
        private int durability;
        private int mode;
        private boolean loadCircuit;
        private int energyTier;
        private double field;
        private double fractionalOutput;
        private long lastEnergy;
        private double lastOutput;

        public void selectMode(int value) {
            if (overload() > 0 && value == REMOVAL_MODE) field = 0;
            mode = value;
        }

        public int mode() {
            return mode;
        }

        public @Nullable Capacitor capacitor() {
            return capacitor;
        }

        public int durability() {
            return durability;
        }

        public int overload() {
            return removal() ? 0 : mode;
        }

        public boolean removal() {
            return mode == REMOVAL_MODE;
        }

        public double field() {
            return field;
        }

        public double fractionalOutput() {
            return fractionalOutput;
        }

        public double hatchEnergy() {
            return switch (energyTier) {
                case 6 -> .75;
                case 7 -> 3;
                case 8 -> 1.75;
                default -> 1;
            };
        }

        public double hatchYield() {
            return switch (energyTier) {
                case 7 -> 1.5;
                case 8 -> 2;
                default -> 1;
            };
        }

        public void install(Capacitor cap) {
            capacitor = cap;
            durability = cap.durability;
            field = 0;
        }

        public void wear(int amount) {
            durability = Math.max(0, durability - amount);
            if (durability == 0) capacitor = null;
        }

        public void track(double field, double fractional, long energy, double output) {
            this.field = field;
            this.fractionalOutput = fractional;
            lastEnergy = energy;
            lastOutput = output;
        }
    }
}
