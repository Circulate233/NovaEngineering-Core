package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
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
import com.circulation.prototype_eng.api.network.MachineNetworkDevice;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.requirement.RequirementTransaction;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DysonLink;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;

import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.MAX_CONCURRENT_PROCESSES;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class DysonBallManagementCenterMachine {
    public static final String TITLE = "tile.novaeng_core.dyson_ball_management_center.name";
    public static final ResourceLocation POOL_ID = id("dyson_ball_management_center/recipes");
    public static final ResourceLocation LINK = id("dyson_ball_management_center/link");
    public static final ResourceLocation CONTROL = id("dyson_ball_management_center/control");
    private static final ComponentType<MachineInstance, Orbit> ORBIT =
        new ComponentType<>(id("dyson_ball_management_center/orbit"), Orbit::new, ObjectLists.emptyList());
    private static final ComponentType<MachineInstance, NetworkRecipeWork> NETWORK =
        NetworkRecipeWork.component(id("dyson_ball_management_center/network_work"), MachineNetworkDevice.DEFAULT, NetworkWorkRequirements.EMPTY);
    private static final MachineComponentCodec<Orbit> CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, Orbit orbit) {
            var saved = new NBTTagCompound();
            saved.setInteger("Framework", orbit.tier);
            saved.setIntArray("Sails", orbit.sails.clone());
            saved.setInteger("PoweredTicks", orbit.poweredTicks);
            return saved;
        }

        @Override
        public Orbit restore(MachineInstance owner, Orbit orbit, NBTTagCompound saved) {
            orbit.tier = saved.getInteger("Framework");
            var sails = saved.getIntArray("Sails");
            System.arraycopy(sails, 0, orbit.sails, 0, Math.min(orbit.sails.length, sails.length));
            orbit.poweredTicks = saved.getInteger("PoweredTicks");
            return orbit;
        }
    };
    public static final MachineType TYPE = MachineType.builder(id("dyson_ball_management_center"), () -> TITLE,
                                                          id("dyson_ball_management_center/structure"))
                                                      .saveRevision("dyson-center-v1").recipePool(POOL_ID).requiresNetwork(true).recreated(NETWORK)
                                                      .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC).component(ORBIT, CODEC).controllerInventorySlots(1)
                                                      .attribute(MAX_CONCURRENT_PROCESSES, 2)
                                                      .workSlot(new WorkSlotDefinition("novaeng.dyson_ball_management_center.thread.link", ObjectSets.singleton(LINK)))
                                                      .workSlot(new WorkSlotDefinition("novaeng.dyson_ball_management_center.thread.sail_control", ObjectSets.singleton(CONTROL)))
                                                      .onEvent(ControllerInventoryEvent.class, event -> updateKey(event.machine(),
                                                          event.machine().lifecycle().host().controllerInventory().getStack(0)))
                                                      .onEvent(MachineLifecycleEvent.Loaded.class, event -> {
                                                          updateKey(event.machine(), event.context().host().controllerInventory().getStack(0));
                                                          DysonLink.loadedCenter(event);
                                                      })
                                                      .onEvent(MachineLifecycleEvent.Unloaded.class, DysonLink::removeCenter)
                                                      .onEvent(MachineLifecycleEvent.ControllerBroken.class, DysonLink::removeCenter)
                                                      .onEvent(MachineTickEvent.Post.class, CallbackThread.ASYNC, DysonBallManagementCenterMachine::tick)
                                                      .onEvent(MachineGuiInfoEvent.class, DysonBallManagementCenterMachine::gui)
                                                      .processing(RecipeRegistry.INSTANCE, new ScanLimits(12, 16)).build();

    private DysonBallManagementCenterMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static Orbit orbit(MachineInstance machine) {
        return machine.components().get(ORBIT);
    }

    private static void updateKey(MachineInstance machine, @Nullable GenericStack stack) {
        var key = stack != null && stack.what() instanceof AEItemKey item ? item : null;
        var frequency = DysonLink.frequency(key);
        orbit(machine).setKey(frequency);
    }

    private static void tick(MachineTickEvent.Post event) {
        orbit(event.machine()).tick();
    }

    private static void gui(MachineGuiInfoEvent event) {
        var orbit = orbit(event.machine());
        if (!orbit.online()) {
            event.addLine(new TextComponentTranslation("gui.dyson.tooltip.0"));
            return;
        }
        event.addLine(new TextComponentTranslation("novaeng.dyson.gui.frequency", orbit.frequency));
        event.addLine(new TextComponentTranslation("novaeng.dyson.gui.framework", orbit.tier));
        event.addLine(new TextComponentTranslation("novaeng.dyson.gui.sails", orbit.sails[0], orbit.sails[1], orbit.sails[2]));
        event.addLine(new TextComponentTranslation("novaeng.dyson.gui.capacity", orbit.used(), orbit.capacity()));
    }

    public static final class Orbit {
        private final MachineInstance owner;
        private final int[] sails = new int[3];
        private int tier;
        private int poweredTicks;
        private boolean linkTick;
        private boolean powered;
        private boolean keyPresent;
        private long frequency;
        private @Nullable WeakReference<MachineInstance> receiver;
        private int receiverLease;
        private boolean receiving;
        private boolean upgrading;
        private int reservedWeight;
        private @Nullable Supply supply;

        private Orbit(MachineInstance owner) {
            this.owner = owner;
        }

        private synchronized void setKey(@Nullable Long value) {
            keyPresent = value != null;
            frequency = value == null ? 0 : value;
            if (!keyPresent) {
                powered = false;
                receiver = null;
            }
        }

        private synchronized void tick() {
            powered = linkTick;
            linkTick = false;
            if (receiverLease > 0) receiverLease--;
            if (powered && ++poweredTicks >= 20_000) {
                poweredTicks = 0;
                decay();
            }
        }

        public boolean available() {
            return owner.canProcessRecipes() && online();
        }

        public synchronized boolean keyPresent() {
            return keyPresent;
        }

        public synchronized boolean online() {
            return keyPresent && powered;
        }

        public synchronized long frequency() {
            return frequency;
        }

        public synchronized void poweredTick() {
            linkTick = keyPresent;
        }

        public synchronized int tier() {
            return tier;
        }

        public synchronized int used() {
            return sails[0] + 80 * sails[1] + 100 * sails[2];
        }

        public synchronized int capacity() {
            return tier == 0 ? 0 : 4_000 + 2_000 * (Math.min(tier, 7) - 1);
        }

        public synchronized boolean upgrade(int nextTier, @Nullable RecipeEvent finish, DysonLink link) {
            if (upgrading || tier != nextTier - 1) return false;
            if (finish != null) {
                upgrading = true;
                reserve(finish, () -> upgrading = false, () -> {
                    tier++;
                    link.setChannel(false);
                });
            }
            return true;
        }

        public synchronized ProcessResult launch(int requiredTier, int weight, int sail, @Nullable RecipeEvent finish) {
            if (tier < requiredTier) return new ProcessResult.Blocked("novaeng.dyson.failed.18");
            if (weight > capacity() - used() - reservedWeight)
                return new ProcessResult.Blocked("novaeng.dyson.failed.17");
            if (finish != null) {
                reservedWeight += weight;
                reserve(finish, () -> reservedWeight -= weight, () -> sails[sail]++);
            }
            return ProcessResult.SUCCESS;
        }

        public synchronized int sails(int sail) {
            return sails[sail];
        }

        public synchronized void discard(int sail) {
            sails[sail] = 0;
        }

        public synchronized boolean canReceive(MachineInstance machine) {
            var current = receiver == null ? null : receiver.get();
            return !receiving && used() > 0 && (receiverLease <= 0 || current == null || current == machine);
        }

        public synchronized Supply supply() {
            if (supply == null || supply.tier != tier || supply.used != used() || supply.arkSails != sails[2])
                supply = new Supply(tier, used(), sails[2]);
            return supply;
        }

        public synchronized @Nullable Supply reserveReceiver(RecipeEvent event) {
            var machine = event.machine();
            if (!canReceive(machine)) return null;
            receiving = true;
            reserve(event, () -> receiving = false, () -> {
                if (receiver == null || receiver.get() != machine) receiver = new WeakReference<>(machine);
                receiverLease = 30;
            });
            return supply();
        }

        // Reserve and settle under the same center's monitor. Never wait for the server while holding it.
        private void reserve(RecipeEvent event, Runnable release, Runnable apply) {
            event.addTransaction(CallbackThread.ASYNC, new RequirementTransaction() {
                @Override
                public ProcessResult result() {
                    return ProcessResult.SUCCESS;
                }

                @Override
                public void commit() {
                }

                @Override
                public void complete() {
                    synchronized (Orbit.this) {
                        release.run();
                        apply.run();
                    }
                }

                @Override
                public void rollback() {
                    synchronized (Orbit.this) {
                        release.run();
                    }
                }
            });
        }

        private void decay() {
            sails[0] = retain(sails[0], .10, .015, 1);
            sails[1] = retain(sails[1], .05, .007, 4);
            sails[2] = retain(sails[2], .01, .002, 7);
        }

        private int retain(int count, double loss, double protection, int minimumTier) {
            double fraction = loss - protection * Math.max(0, tier - minimumTier);
            return (int) (count * (1 - fraction));
        }

        public record Supply(int tier, int used, int arkSails) {
        }
    }
}
