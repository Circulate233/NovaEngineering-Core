package github.kasuminova.novaeng.common.integration.prototype;

import ae2.core.localization.LocalizationEnum;
import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.event.MachineEvent;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.event.MachineTickEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import com.circulation.prototype_eng.api.scheduler.Sync;
import github.kasuminova.novaeng.common.block.ecotech.ecalculator.BlockECalculatorController;
import github.kasuminova.novaeng.common.block.ecotech.efabricator.BlockEFabricatorController;
import github.kasuminova.novaeng.common.block.ecotech.estorage.BlockEStorageController;
import github.kasuminova.novaeng.common.tile.ecotech.EPartController;
import github.kasuminova.novaeng.common.tile.ecotech.efabricator.EFabricatorController;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Map;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ECOMachines {
    private static final String[] FAMILIES = {"digital_storage", "fabricator", "calculator"};
    private static final int[] TIERS = {4, 6, 9};
    private static final ComponentType<MachineInstance, Binding> CONTROLLER =
        new ComponentType<>(id("eco/controller"), _ -> new Binding(), ObjectLists.emptyList());
    private static final Map<String, MachineType> TYPES = definitions();

    private ECOMachines() {
    }

    private static Map<String, MachineType> definitions() {
        var result = new Object2ObjectLinkedOpenHashMap<String, MachineType>(FAMILIES.length * TIERS.length);
        for (String family : FAMILIES) {
            for (int tier : TIERS) {
                String name = "extendable_" + family + "_subsystem_l" + tier;
                var builder = MachineType.builder(id(name), text("tile.novaeng_core." + name + ".name"), id(name + "/shape"))
                                         .saveRevision("eco-pe-v1").controllerModel(id(name)).recreated(CONTROLLER)
                                         .onEvent(MachineLifecycleEvent.Loaded.class, ECOMachines::bind)
                                         .onEvent(MachineStructureUpdateEvent.class, event -> controller(event).structureUpdated())
                                         .onEvent(MachineLifecycleEvent.Unloaded.class, ECOMachines::detach)
                                         .onEvent(MachineLifecycleEvent.ControllerBroken.class, ECOMachines::detach);
                if (family.equals("fabricator")) {
                    builder.executionPolicy(ControllerExecutionPolicy.FULL_ASYNC)
                           .onEvent(MachineTickEvent.Normal.class, CallbackThread.ASYNC, ECOMachines::fabricate);
                } else {
                    builder.executionPolicy(ControllerExecutionPolicy.SYNCHRONOUS)
                           .onEvent(MachineTickEvent.Normal.class, event -> controller(event).tickECO());
                }
                result.put(name, builder.build());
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

    private static void bind(MachineLifecycleEvent.Loaded event) {
        var host = event.context().host();
        event.machine().components().get(CONTROLLER).tile =
            (EPartController<?>) host.world().getTileEntity(host.identity().controllerPos());
    }

    private static EPartController<?> controller(MachineEvent event) {
        return event.machine().components().get(CONTROLLER).tile;
    }

    private static void detach(MachineLifecycleEvent event) {
        var binding = event.machine().components().get(CONTROLLER);
        if (binding.tile != null) {
            binding.tile.disassemble();
            binding.tile = null;
        }
    }

    private static void fabricate(MachineTickEvent.Normal event) {
        var tile = (EFabricatorController) controller(event);
        if (Sync.callSync(tile::tickECO)) tile.finishFabrication();
    }

    private static final class Binding {
        private EPartController<?> tile;
    }
}
