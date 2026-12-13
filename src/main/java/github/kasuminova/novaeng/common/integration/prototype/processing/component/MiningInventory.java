package github.kasuminova.novaeng.common.integration.prototype.processing.component;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import blusunrize.immersiveengineering.api.DimensionChunkCoords;
import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.event.ControllerInventoryEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import github.kasuminova.novaeng.common.integration.prototype.processing.controller.MiningProfile;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

public final class MiningInventory {
    public static final ComponentType<MachineInstance, MiningInventory> TYPE =
        new ComponentType<>(id("mining_inventory"), _ -> new MiningInventory(), ObjectLists.emptyList());
    public static final MachineComponentCodec<MiningInventory> CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, MiningInventory component) {
            return new NBTTagCompound();
        }

        @Override
        public MiningInventory restore(MachineInstance owner, MiningInventory component, NBTTagCompound saved) {
            return component;
        }
    };

    public static final int SLOT_COUNT = 6;
    private static final int RAW_ORE = 1 << 4;
    private static final ResourceLocation[] UTILIZATION_RESEARCH = {
        id("research_mineral_utilization_0"), id("research_mineral_utilization_1"), id("research_mineral_utilization_2")
    };
    private static final ResourceLocation[] PLUGIN_RESEARCH = {
        id("additional_component_loading_0"), id("additional_component_loading_1"), id("additional_component_loading_2"),
        id("additional_component_loading_ex"), id("additional_component_loading_raw_ore")
    };

    private final int[] slotPlugins = new int[SLOT_COUNT];
    private final DimensionChunkCoords[] slotCoordinates = new DimensionChunkCoords[SLOT_COUNT];
    private int plugins;
    private DimensionChunkCoords controller;
    private DimensionChunkCoords center;
    private DimensionChunkCoords[] area;

    private MiningInventory() {
    }

    public static MiningInventory get(MachineInstance machine) {
        return machine.components().get(TYPE);
    }

    public static void loaded(MachineLifecycleEvent.Loaded event, MiningProfile profile) {
        var cache = get(event.machine());
        if (profile.range && cache.area == null) cache.area = new DimensionChunkCoords[9];
        if (!profile.dimensional) {
            var identity = event.context().identity();
            var pos = identity.controllerPos();
            cache.controller = new DimensionChunkCoords(identity.dimension(), pos.getX() >> 4, pos.getZ() >> 4);
        }
        loaded(event);
    }

    public static void loaded(MachineLifecycleEvent.Loaded event) {
        var cache = get(event.machine());
        var inventory = event.context().host().controllerInventory();
        for (int slot = 0; slot < SLOT_COUNT; slot++) cache.updateSlot(slot, inventory.getStack(slot));
        cache.updateSelection();
    }

    public static void changed(ControllerInventoryEvent event) {
        var machine = event.machine();
        var cache = get(machine);
        int slot = event.slot();
        cache.updateSlot(slot, machine.lifecycle().host().controllerInventory().getStack(slot));
        cache.updateSelection();
    }

    public static Object2IntMap<ResourceLocation> completedResearch(MachineInstance machine) {
        var device = machine.networkDevice();
        var view = device == null ? null : device.view();
        var team = view == null ? null : view.team();
        var research = team == null ? null : team.dataCenterResearch();
        return research == null ? Object2IntMaps.emptyMap() : research.storedResearch();
    }

    private void updateSlot(int slot, @Nullable GenericStack stack) {
        slotPlugins[slot] = 0;
        slotCoordinates[slot] = null;
        if (stack == null || !(stack.what() instanceof AEItemKey key)) return;
        var item = key.getItem();
        if (item == RegistryPackItems.ADDITIONAL_COMPONENT_0.item()) slotPlugins[slot] = 1;
        else if (item == RegistryPackItems.ADDITIONAL_COMPONENT_1.item()) slotPlugins[slot] = 1 << 1;
        else if (item == RegistryPackItems.ADDITIONAL_COMPONENT_2.item()) slotPlugins[slot] = 1 << 2;
        else if (item == RegistryPackItems.ADDITIONAL_COMPONENT_3.item()) slotPlugins[slot] = 1 << 3;
        else if (item == RegistryPackItems.ADDITIONAL_COMPONENT_RAW_ORE.item()) slotPlugins[slot] = RAW_ORE;
        if (item != RegistryPackItems.COORDINATE_CARD.item()) return;
        var tag = key.getReadOnlyStack().getTagCompound();
        if (tag == null || !tag.hasKey("binding")) return;
        var position = tag.getIntArray("pos");
        if (position.length == 4) {
            slotCoordinates[slot] = new DimensionChunkCoords(position[3], position[0] >> 4, position[2] >> 4);
        }
    }

    private void updateSelection() {
        plugins = 0;
        var target = controller;
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            plugins |= slotPlugins[slot];
            if (controller == null && slotCoordinates[slot] != null) target = slotCoordinates[slot];
        }
        if (center == target) return;
        center = target;
        if (area == null || center == null) return;
        int index = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                area[index++] = dx == 0 && dz == 0 ? center : center.withOffset(dx, dz);
            }
        }
    }

    public @Nullable DimensionChunkCoords target(int index) {
        return center == null || area == null ? center : area[index];
    }

    private boolean installed(int index) {
        return (plugins & (1 << index)) != 0;
    }

    public boolean rawOre() {
        return (plugins & RAW_ORE) != 0;
    }

    public int componentCount() {
        return Integer.bitCount(plugins & (RAW_ORE - 1));
    }

    public byte researchProgress(MachineInstance machine) {
        return researchProgress(completedResearch(machine));
    }

    public byte researchProgress(Object2IntMap<ResourceLocation> research) {
        int count = installed(3) ? 1 : 0;
        for (var requirement : UTILIZATION_RESEARCH) {
            if (research.getInt(requirement) > 0) count++;
        }
        return (byte) count;
    }

    public double energyMultiplier(Object2IntMap<ResourceLocation> research) {
        double factor = 1;
        for (int index = 0; index < UTILIZATION_RESEARCH.length; index++) {
            if (research.getInt(UTILIZATION_RESEARCH[index]) > 0) factor *= 1 + 0.2 * (index + 1);
            if (installed(index)) factor *= 1 + 0.3 * (index + 1);
        }
        if (installed(3)) factor *= 4;
        if (rawOre()) factor *= 2;
        return factor;
    }

    public boolean missingResearch(Object2IntMap<ResourceLocation> research) {
        if (plugins == 0) return false;
        for (int index = 0; index < PLUGIN_RESEARCH.length; index++) {
            var requirement = PLUGIN_RESEARCH[index];
            if (installed(index) && research.getInt(requirement) <= 0) return true;
        }
        return false;
    }
}
