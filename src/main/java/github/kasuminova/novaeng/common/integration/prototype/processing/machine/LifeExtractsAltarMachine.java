package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.LifeExtractsState;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class LifeExtractsAltarMachine {
    public static final ResourceLocation ID = id("life_extracts_altar");
    public static final ResourceLocation POOL_ID = id("life_extracts_altar/recipes");
    private static final MachineType TYPE = MachineType.builder(ID,
                                                           () -> "tile.novaeng_core.life_extracts_altar.name", id("life_extracts_altar/structure"))
                                                       .saveRevision("life-extracts-altar-v1")
                                                       .requiresNetwork(false)
                                                       .controllerInventorySlots(6)
                                                       .component(LifeExtractsState.TYPE, LifeExtractsState.CODEC)
                                                       .onControllerInsert((machine, _, _, slot) -> LifeExtractsState.changed(machine, slot))
                                                       .onControllerExtract((machine, _, _, slot) -> LifeExtractsState.changed(machine, slot))
                                                       .onEvent(MachineLifecycleEvent.Loaded.class, event -> LifeExtractsState.loaded(event.machine()))
                                                       .onEvent(MachineGuiInfoEvent.class, LifeExtractsAltarMachine::gui)
                                                       .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC)
                                                       .recipePool(POOL_ID)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private LifeExtractsAltarMachine() {
    }

    private static void gui(MachineGuiInfoEvent event) {
        event.addLine(new TextComponentTranslation("gui.life_extracts_altar.tooltip.name"));
        event.addLine(new TextComponentTranslation("gui.life_extracts_altar.tooltip." + LifeExtractsState.get(event.machine()).mode()));
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }
}
