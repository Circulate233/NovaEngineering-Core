package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.event.MachineTickEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.requirement.RequirementTransaction;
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
public final class AlfheimPortalMachine {
    public static final String TITLE = "tile.novaeng_core.alfheim_portal.name";
    public static final ResourceLocation POOL_ID = id("alfheim_portal/recipes");
    public static final ResourceLocation CHARGE = id("alfheim_portal/charge"), TRADE = id("alfheim_portal/trade");
    public static final long CAPACITY = 10_000_000;
    private static final long START_COST = 2_000_000, LINK_COST = 100_000;
    private static final int LINK_INTERVAL = 200;
    private static final ComponentType<MachineInstance, State> STATE =
        new ComponentType<>(id("alfheim_portal/portal"), _ -> new State(), ObjectLists.emptyList());
    private static final MachineComponentCodec<State> CODEC = new MachineComponentCodec<>() {
        public NBTTagCompound encode(MachineInstance owner, State state) {
            var tag = new NBTTagCompound();
            tag.setLong("Mana", state.mana);
            tag.setInteger("LinkTicks", state.linkTicks);
            return tag;
        }

        public State restore(MachineInstance owner, State state, NBTTagCompound tag) {
            state.mana = Math.clamp(tag.getLong("Mana"), 0, CAPACITY);
            state.linkTicks = Math.clamp(tag.getInteger("LinkTicks"), 0, LINK_INTERVAL);
            return state;
        }
    };
    private static final MachineType TYPE = create();

    private AlfheimPortalMachine() {
    }

    private static MachineType create() {
        var builder = MachineType.builder(id("alfheim_portal"), () -> TITLE, id("alfheim_portal/structure"))
                                 .saveRevision("alfheim-portal-v1").recipePool(POOL_ID).requiresNetwork(false).executionPolicy(ControllerExecutionPolicy.FULL_ASYNC)
                                 .component(STATE, CODEC)
                                 .attribute(MAX_CONCURRENT_PROCESSES, 8).attribute(PROCESS_PARALLELISM, 64).attribute(MAX_PROCESS_PARALLELISM, 64)
                                 .workSlot(new WorkSlotDefinition("novaeng.alfheim_portal.thread.mana", ObjectSets.singleton(CHARGE)))
                                 .onEvent(MachineStructureUpdateEvent.class, event -> {
                                     if (!event.formed()) state(event.machine()).linkTicks = 0;
                                 })
                                 .onEvent(MachineTickEvent.Normal.class, CallbackThread.ASYNC, AlfheimPortalMachine::tick)
                                 .onEvent(MachineGuiInfoEvent.class, AlfheimPortalMachine::gui)
                                 .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16));
        for (int slot = 1; slot <= 7; slot++)
            builder.workSlot(new WorkSlotDefinition("novaeng.alfheim_portal.thread.trade_" + slot, ObjectSets.singleton(TRADE)));
        return builder.build();
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    private static State state(MachineInstance machine) {
        return machine.components().get(STATE);
    }

    private static void tick(MachineTickEvent.Normal event) {
        var machine = event.machine();
        if (!machine.canProcessRecipes()) return;
        var state = state(machine);
        if (state.linkTicks == 0) {
            if (state.mana < START_COST) return;
            state.mana -= START_COST;
            state.linkTicks = LINK_INTERVAL;
        } else if (--state.linkTicks == 0 && state.mana >= LINK_COST) {
            state.mana -= LINK_COST;
            state.linkTicks = LINK_INTERVAL;
        }
    }

    private static void gui(MachineGuiInfoEvent event) {
        var state = state(event.machine());
        event.addLine(new TextComponentTranslation("novaeng.alfheim_portal.gui.mana", state.mana, CAPACITY));
        event.addLine(new TextComponentTranslation(state.linkTicks > 0
            ? "novaeng.alfheim_portal.gui.linked" : "novaeng.alfheim_portal.gui.unlinked"));
    }

    public static int chargeParallelism(MachineInstance machine) {
        return (int) Math.min(10, (CAPACITY - state(machine).mana) / LINK_COST);
    }

    public static int tradeParallelism(MachineInstance machine, long cost) {
        return (int) Math.min(64, state(machine).mana / cost);
    }

    public static ProcessResult charge(RecipeEvent event, boolean infinite) {
        if (event.phase() != RecipeEvent.Phase.POST) return ProcessResult.SUCCESS;
        var state = state(event.machine());
        long value = infinite ? CAPACITY : state.mana + LINK_COST * event.parallelism();
        if (value > CAPACITY || state.mana == CAPACITY) return new ProcessResult.Blocked("novaeng.alfheim_portal.full");
        change(event, state, value - state.mana);
        return ProcessResult.SUCCESS;
    }

    public static ProcessResult buy(RecipeEvent event, long cost) {
        if (event.phase() != RecipeEvent.Phase.POST) return ProcessResult.SUCCESS;
        var state = state(event.machine());
        if (state.linkTicks == 0) return new ProcessResult.Blocked("novaeng.alfheim_portal.gui.unlinked");
        long price = cost * event.parallelism();
        if (state.mana < price) return new ProcessResult.Blocked("novaeng.alfheim_portal.low");
        change(event, state, -price);
        return ProcessResult.SUCCESS;
    }

    private static void change(RecipeEvent event, State state, long delta) {
        event.addTransaction(new RequirementTransaction() {
            private boolean committed;

            public ProcessResult result() {
                return ProcessResult.SUCCESS;
            }

            public void commit() {
                state.mana += delta;
                committed = true;
            }

            public void rollback() {
                if (committed) state.mana -= delta;
            }
        });
    }

    private static final class State {
        private long mana;
        private int linkTicks;
    }
}
