package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.AdvancedLiquidConversionState;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class AdvancedLiquidConversionMachine {
    public static final ResourceLocation ID = id("advanced_liquid_conversion_machine");
    public static final ResourceLocation STRUCTURE_ID = id("advanced_liquid_conversion_machine/structure");
    public static final ResourceLocation POOL_ID = id("advanced_liquid_conversion_machine/recipes");

    private static final MachineType TYPE = MachineType.builder(ID,
                                                           () -> "tile.novaeng_core.advanced_liquid_conversion_machine.name", STRUCTURE_ID)
                                                       .saveRevision("advanced-liquid-conversion-v1")
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(false)
                                                       .attribute(StandardMachineAttributes.PROCESS_PARALLELISM, 256)
                                                       .attribute(StandardMachineAttributes.MAX_PROCESS_PARALLELISM, 256)
                                                       .component(AdvancedLiquidConversionState.TYPE, AdvancedLiquidConversionState.CODEC)
                                                       .onEvent(MachineStructureUpdateEvent.class, AdvancedLiquidConversionState::structure)
                                                       .onEvent(MachineLifecycleEvent.Loaded.class, event -> AdvancedLiquidConversionState.loaded(event.machine()))
                                                       .crossRecipeProcessing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private AdvancedLiquidConversionMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }
}
