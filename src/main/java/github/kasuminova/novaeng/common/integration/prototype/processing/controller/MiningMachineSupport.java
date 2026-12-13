package github.kasuminova.novaeng.common.integration.prototype.processing.controller;

import blusunrize.immersiveengineering.api.DimensionChunkCoords;
import blusunrize.immersiveengineering.api.tool.ExcavatorHandler;
import blusunrize.immersiveengineering.common.Config;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.event.ControllerInventoryEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.network.MachineNetworkDevice;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.NovaEngCoreConfig;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.MiningInventory;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.translation.I18n;
import net.minecraftforge.fml.common.Loader;

import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.MAX_CONCURRENT_PROCESSES;
import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.MAX_PROCESS_PARALLELISM;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

public final class MiningMachineSupport {
    private MiningMachineSupport() {
    }

    public static boolean enabled() {
        return NovaEngCoreConfig.SERVER.specialMachine && Loader.isModLoaded("immersiveengineering");
    }

    public static MachineType create(MiningProfile profile) {
        var work = NetworkRecipeWork.component(id(profile.name + "/network_work"),
            MachineNetworkDevice.DEFAULT, NetworkWorkRequirements.EMPTY);
        var builder = MachineType.builder(id(profile.name), () -> "tile.novaeng_core." + profile.name + ".name",
                                     id(profile.name + "/structure"))
                                 .saveRevision(profile.name + "-pe-v1")
                                 .recipePool(id(profile.name + "/recipes"))
                                 .requiresNetwork(true)
                                 .recreated(work)
                                 .component(MiningInventory.TYPE, MiningInventory.CODEC)
                                 .controllerInventorySlots(MiningInventory.SLOT_COUNT)
                                 .onEvent(ControllerInventoryEvent.class, MiningInventory::changed)
                                 .onEvent(MachineLifecycleEvent.Loaded.class, event -> MiningInventory.loaded(event, profile))
                                 .onEvent(MachineGuiInfoEvent.class, event -> gui(event, profile))
                                 .attribute(MAX_CONCURRENT_PROCESSES, profile.range ? 9 : 1)
                                 .attribute(MAX_PROCESS_PARALLELISM, profile.range ? 64 : 4)
                                 .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC)
                                 .processing(RecipeRegistry.INSTANCE, new ScanLimits(32, 32));
        int minimum = profile.range ? -1 : 0;
        int maximum = profile.range ? 1 : 0;
        for (int x = minimum; x <= maximum; x++) {
            for (int z = minimum; z <= maximum; z++) {
                String cell = (x + 1) + "_" + (z + 1);
                builder.workSlot(new WorkSlotDefinition("novaeng.machine.thread.mining_" + cell, ObjectSets.singleton(id(profile.name + "/" + cell))));
            }
        }
        return builder.build();
    }

    private static void gui(MachineGuiInfoEvent event, MiningProfile profile) {
        var machine = event.machine();
        var inventory = MiningInventory.get(machine);
        event.addLine(new TextComponentTranslation("top.drill.status").appendText("§6[")
                                                                      .appendSibling(new TextComponentTranslation("top.drill.research_progress").appendText(Byte.toString(inventory.researchProgress(machine))))
                                                                      .appendText("§6|").appendSibling(new TextComponentTranslation("top.drill.components_amount")
                .appendText(Integer.toString(inventory.componentCount()))).appendText("§6]"));
        if (inventory.rawOre()) event.addLine(new TextComponentTranslation("top.drill.components_raw_ore"));

        if (inventory.target(0) == null) {
            event.addLine(new TextComponentTranslation("novaeng.drill.failed.pos"));
        } else if (profile.range) {
            for (int index = 0; index < 9; index++) vein(event, inventory.target(index), index + 1);
        } else {
            vein(event, inventory.target(0), 0);
        }
    }

    private static void vein(MachineGuiInfoEvent event, DimensionChunkCoords pos, int index) {
        // Inspect known veins without generating chunks or new veins from the GUI callback.
        var info = ExcavatorHandler.mineralCache.get(pos);
        var mix = info == null ? null : info.mineralOverride != null ? info.mineralOverride : info.mineral;
        if (mix == null) {
            event.addLine(index == 0
                ? new TextComponentTranslation(info == null ? "novaeng.drill.mineral.empyt.s" : "novaeng.drill.mineral.empyt")
                : new TextComponentTranslation("novaeng.drill.mineral.empyt.r", index));
            return;
        }
        String remaining = Long.toString(Math.max(0, Config.IEConfig.Machines.excavator_depletion * 3L - info.depletion));
        String key = "desc.immersiveengineering.info.mineral." + mix.name;
        var name = I18n.canTranslate(key) ? new TextComponentTranslation(key) : new TextComponentString(mix.name);
        if (index == 0) {
            event.addLine(new TextComponentTranslation("novaeng.drill.mineral.name").appendSibling(name));
            event.addLine(new TextComponentTranslation("novaeng.drill.mineral.depletion.s").appendText(remaining));
        } else {
            event.addLine(new TextComponentTranslation("novaeng.drill.mineral.depletion.r", index, name).appendText(remaining));
        }
    }
}
