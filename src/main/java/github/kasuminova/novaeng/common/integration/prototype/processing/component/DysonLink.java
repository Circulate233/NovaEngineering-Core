package github.kasuminova.novaeng.common.integration.prototype.processing.component;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import ae2.core.definitions.AEItems;
import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.event.ControllerInventoryEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineIdentity;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.DysonBallManagementCenterMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.DysonBallManagementCenterMachine.Orbit;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import org.jetbrains.annotations.Nullable;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.legacyCircuit;

public final class DysonLink {
    private static final Object2ObjectMap<MachineIdentity, Orbit> CENTERS =
        Object2ObjectMaps.synchronize(new Object2ObjectOpenHashMap<>());
    private static final ComponentType<MachineInstance, DysonLink> TYPE =
        new ComponentType<>(id("dyson/link"), _ -> new DysonLink(), ObjectLists.emptyList());
    private static final MachineComponentCodec<DysonLink> CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, DysonLink link) {
            var data = new NBTTagCompound();
            data.setLong("LensTicks", link.lensTicks);
            data.setBoolean("Channel", link.channel);
            data.setInteger("Mode", link.mode.ordinal());
            return data;
        }

        @Override
        public DysonLink restore(MachineInstance owner, DysonLink link, NBTTagCompound data) {
            link.lensTicks = data.getLong("LensTicks");
            link.channel = data.getBoolean("Channel");
            link.loadCircuit = !data.hasKey("Mode", 99);
            link.mode = Mode.OPTIONS.get(Math.clamp(data.getInteger("Mode"), 0, Mode.OPTIONS.size() - 1));
            return link;
        }
    };

    private @Nullable MachineIdentity center;
    private long frequency;
    private boolean hasFrequency;
    private Mode mode = Mode.NONE;
    private boolean loadCircuit;
    private long lensTicks;
    private boolean channel;

    private DysonLink() {
    }

    public static MachineType.Builder configure(MachineType.Builder builder, int slots) {
        return builder.controllerInventorySlots(slots).component(TYPE, CODEC)
                      .onEvent(ControllerInventoryEvent.class, DysonLink::inventoryChanged)
                      .onEvent(MachineLifecycleEvent.Loaded.class, event -> {
                          var inventory = event.context().host().controllerInventory();
                          var link = get(event.machine());
                          for (int slot = 0; slot < Math.min(slots, 2); slot++)
                              link.update(slot, inventory.getStack(slot));
                          if (slots > 2 && link.loadCircuit) {
                              link.mode = switch (legacyCircuit(inventory.getStack(2))) {
                                  case 'a' -> Mode.ENERGY;
                                  case 'b' -> Mode.PHOTONS;
                                  default -> Mode.NONE;
                              };
                              link.loadCircuit = false;
                          }
                      });
    }

    private static void inventoryChanged(ControllerInventoryEvent event) {
        var machine = event.machine();
        int slot = event.slot();
        if (slot < 2) get(machine).update(slot, machine.lifecycle().host().controllerInventory().getStack(slot));
    }

    public static void clearCenters() {
        CENTERS.clear();
    }

    public static void loadedCenter(MachineLifecycleEvent.Loaded event) {
        CENTERS.put(event.context().identity(), DysonBallManagementCenterMachine.orbit(event.machine()));
    }

    public static void removeCenter(MachineLifecycleEvent event) {
        CENTERS.remove(event.context().identity(), DysonBallManagementCenterMachine.orbit(event.machine()));
    }

    private static @Nullable MachineIdentity address(@Nullable AEItemKey key) {
        if (key == null || key.getItem() != RegistryPackItems.COORDINATE_CARD.item()) return null;
        var tag = key.getReadOnlyStack().getTagCompound();
        if (tag == null || !tag.hasKey("binding")) return null;
        if (tag.hasKey("dim", 99)) {
            return new MachineIdentity(DysonBallManagementCenterMachine.TYPE.id(), tag.getInteger("dim"),
                new BlockPos(tag.getInteger("x"), tag.getInteger("y"), tag.getInteger("z")));
        }
        int[] position = tag.getIntArray("pos");
        return position.length == 4 ? new MachineIdentity(DysonBallManagementCenterMachine.TYPE.id(), position[3],
            new BlockPos(position[0], position[1], position[2])) : null;
    }

    public static @Nullable Long frequency(@Nullable AEItemKey key) {
        if (key == null || key.getItem() != AEItems.QUANTUM_ENTANGLED_SINGULARITY.item()) return null;
        var tag = key.getReadOnlyStack().getTagCompound();
        if (tag == null) return null;
        if (tag.hasKey("entangled_singularity_id", 99)) return tag.getLong("entangled_singularity_id");
        return tag.hasKey("freq", 99) ? tag.getLong("freq") : null;
    }

    public static DysonLink get(MachineInstance machine) {
        return machine.components().get(TYPE);
    }

    public static boolean daylight(RecipeEvent event) {
        if (event.machine().lifecycle().host().identity().dimension() == -2) return false;
        var environment = event.process().environment();
        return environment != null && environment.daytime();
    }

    private void update(int slot, @Nullable GenericStack stack) {
        var key = stack != null && stack.what() instanceof AEItemKey item ? item : null;
        if (slot == 0) {
            center = address(key);
        } else if (slot == 1) {
            var channel = frequency(key);
            hasFrequency = channel != null;
            frequency = channel == null ? 0 : channel;
        }
    }

    public @Nullable Orbit orbit(boolean checkFrequency) {
        if (center == null) return null;
        var orbit = CENTERS.get(center);
        if (orbit == null || !orbit.available() || checkFrequency && !matches(orbit)) return null;
        return orbit;
    }

    private boolean matches(Orbit orbit) {
        return hasFrequency && frequency == orbit.frequency();
    }

    public boolean channel() {
        return channel;
    }

    public void setChannel(boolean value) {
        channel = value;
    }

    public long lensTicks() {
        return lensTicks;
    }

    public void addLens(long ticks) {
        lensTicks += ticks;
    }

    public void useLens(long ticks) {
        lensTicks = Math.max(0, lensTicks - ticks);
    }

    public Mode mode() {
        return mode;
    }

    public void selectMode(Mode mode) {
        this.mode = mode;
    }

    public void gui(MachineGuiInfoEvent event, boolean checkFrequency) {
        if (checkFrequency && hasFrequency) {
            event.addLine(new TextComponentTranslation("novaeng.dyson.gui.frequency", frequency));
        }
        if (center == null) {
            event.addLine(new TextComponentTranslation("gui.dyson.tooltip.14"));
            return;
        }
        var orbit = orbit(false);
        if (orbit == null) {
            event.addLine(new TextComponentTranslation("gui.dyson.tooltip.10"));
            return;
        }
        if (checkFrequency && !matches(orbit)) {
            event.addLine(new TextComponentTranslation("gui.dyson.tooltip.13"));
            return;
        }
        event.addLine(new TextComponentTranslation("novaeng.dyson.gui.framework", orbit.tier()));
        event.addLine(new TextComponentTranslation("novaeng.dyson.gui.capacity", orbit.used(), orbit.capacity()));
        if (lensTicks > 0) event.addLine(new TextComponentTranslation("novaeng.dyson.gui.lens", lensTicks));
    }

    public enum Mode {
        NONE, ENERGY, PHOTONS;

        public static final ObjectList<Mode> OPTIONS = ObjectList.of(NONE, ENERGY, PHOTONS);
    }
}
