package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.brandon3055.draconicevolution.DEFeatures;
import com.brandon3055.draconicevolution.blocks.reactor.tileentity.TileReactorCore;
import com.brandon3055.draconicevolution.blocks.reactor.tileentity.TileReactorCore.ReactorState;
import com.brandon3055.draconicevolution.blocks.tileentity.TileEnergyStorageCore;
import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.jetbrains.annotations.Nullable;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class XiheStarCreationDeviceMachine {
    public static final String TITLE = "tile.novaeng_core.xihe_star_creation_device.name";
    public static final ResourceLocation POOL_ID = id("xihe_star_creation_device/recipes");
    private static final ComponentType<MachineInstance, Core> CORE =
        new ComponentType<>(id("xihe_star_creation_device/core"), _ -> new Core(), ObjectLists.emptyList());
    private static final MachineType TYPE = MachineType.builder(id("xihe_star_creation_device"), () -> TITLE,
                                                           id("xihe_star_creation_device/structure"))
                                                       .saveRevision("xihe-star-creation-v1").recipePool(POOL_ID).executionPolicy(ControllerExecutionPolicy.FULL_ASYNC)
                                                       .recreated(CORE)
                                                       .onEvent(MachineLifecycleEvent.Loaded.class, event -> event.machine().components().get(CORE).tile = null)
                                                       .onEvent(MachineGuiInfoEvent.class, event -> {
                                                           var core = reactor(event.machine());
                                                           if (core != null)
                                                               event.addLine(new TextComponentTranslation("novaeng.xihe.gui.countdown", core.explosionCountdown.value));
                                                       })
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(12, 16)).build();

    private XiheStarCreationDeviceMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static @Nullable TileEnergyStorageCore storage(MachineInstance machine) {
        return machine.components().get(CORE).resolve(machine) instanceof TileEnergyStorageCore storage ? storage : null;
    }

    public static @Nullable TileReactorCore reactor(MachineInstance machine) {
        var tile = machine.components().get(CORE).resolve(machine);
        return tile instanceof TileReactorCore core && core.reactorState.value == ReactorState.BEYOND_HOPE ? core : null;
    }

    public static void ignite(TileEnergyStorageCore storage) {
        if (storage.isInvalid()) return;
        var world = storage.getWorld();
        var pos = storage.getPos();
        var state = DEFeatures.reactorCore.getDefaultState();
        world.setBlockState(pos, state);
        if (!(world.getTileEntity(pos) instanceof TileReactorCore core)) return;
        core.reactorState.value = ReactorState.BEYOND_HOPE;
        core.reactableFuel.value = 60_000;
        core.explosionCountdown.value = 2_400;
        core.temperature.value = 7_000;
        core.markDirty();
        world.notifyBlockUpdate(pos, state, state, 3);
    }

    public static void stabilize(TileReactorCore core) {
        if (!core.isInvalid())
            core.getWorld().setBlockState(core.getPos(), DEFeatures.energyStorageCore.getDefaultState());
    }

    private static final class Core {
        private TileEntity tile;

        private TileEntity resolve(MachineInstance machine) {
            if (tile == null || tile.isInvalid()) {
                var host = machine.lifecycle().host();
                tile = host.world().getTileEntity(host.identity().controllerPos().up(13));
            }
            return tile;
        }
    }
}
