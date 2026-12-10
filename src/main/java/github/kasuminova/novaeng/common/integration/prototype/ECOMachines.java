package github.kasuminova.novaeng.common.integration.prototype;

import ae2.core.localization.LocalizationEnum;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.MachineRuntimeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.event.MachineEvent;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.event.MachineTickEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineAssembly;
import com.circulation.prototype_eng.api.scheduler.ExecutionMode;
import github.kasuminova.novaeng.common.block.ecotech.estorage.BlockEStorageController;
import github.kasuminova.novaeng.common.block.ecotech.efabricator.BlockEFabricatorController;
import github.kasuminova.novaeng.common.block.ecotech.ecalculator.BlockECalculatorController;
import github.kasuminova.novaeng.common.tile.ecotech.EPartController;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ECOMachines {
    private static final Map<String, MachineType> TYPES = definitions();

    private ECOMachines() {
    }

    private static Map<String, MachineType> definitions() {
        var result = new Object2ObjectLinkedOpenHashMap<String, MachineType>();
        for (String family : new String[]{"digital_storage", "fabricator", "calculator"}) {
            for (int tier : new int[]{4, 6, 9}) {
                String name = "extendable_" + family + "_subsystem_l" + tier;
                result.put(name, MachineType.builder(id(name), text("tile.novaeng_core." + name + ".name"), id(name + "/shape"))
                    .controllerModel(id(name)).executionMode(ExecutionMode.MAIN_THREAD).onEvent(MachineEvent.class, ECOMachines::event).build());
            }
        }
        return result;
    }

    static ResourceLocation id(String path) {
        return new ResourceLocation(Tags.MOD_ID, path);
    }

    private static LocalizationEnum text(String key) {
        return () -> key;
    }

    public static MachineType type(String name) {
        var type = TYPES.get(name);
        if (type == null) throw new IllegalArgumentException("Unknown ECO machine: " + name);
        return type;
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        for (var type : TYPES.values()) {
            event.registry().register(type);
            String path = type.id().getPath();
            if (path.contains("digital_storage"))
                event.controllerFactory(type.id(), _ -> BlockEStorageController.REGISTRY.get(type.id()));
            else if (path.contains("fabricator"))
                event.controllerFactory(type.id(), _ -> BlockEFabricatorController.REGISTRY.get(type.id()));
            else event.controllerFactory(type.id(), _ -> BlockECalculatorController.REGISTRY.get(type.id()));
        }
    }

    @SubscribeEvent
    public static void runtime(MachineRuntimeRegistrationEvent event) {
        for (var type : TYPES.values()) {
            event.structure(ECOStructures.create(type.id().getPath()));
            event.assembly(MachineAssembly.builder(type, "eco-pe-v1").build());
        }
    }

    private static void event(MachineEvent event) {
        var machine = event.machine();
        var lifecycle = machine.lifecycle();
        var host = lifecycle.host();
        var world = host.world();
        var position = host.identity().controllerPos();
        if (!world.isBlockLoaded(position) || !(world.getTileEntity(position) instanceof EPartController<?> tile)) return;
        if (tile.machine() != machine) return;
        switch (event) {
            case MachineStructureUpdateEvent ignored -> tile.structureUpdated();
            case MachineTickEvent.Normal ignored -> tile.tickECO();
            case MachineLifecycleEvent.Unloaded ignored -> tile.disassemble();
            case MachineLifecycleEvent.ControllerBroken ignored -> tile.disassemble();
            default -> { }
        }
    }
}
