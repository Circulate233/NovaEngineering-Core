package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.StructureTier;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ElectromagneticGeneratorMachine {
    public static final ResourceLocation POOL_ID = id("di_ci/recipes");
    public static final String TITLE = "tile.novaeng_core.di_ci.name";

    private static final BlockPos OUTPUT_HATCH = new BlockPos(0, 0, 8);
    private static final MachineType TYPE = MachineType.builder(id("di_ci"), () -> TITLE, id("di_ci/structure"))
                                                       .saveRevision("di-ci-v1")
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(false)
                                                       .recreated(StructureTier.TYPE)
                                                       .onEvent(MachineStructureUpdateEvent.class, StructureTier.energy(OUTPUT_HATCH, true))
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private ElectromagneticGeneratorMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }
}
