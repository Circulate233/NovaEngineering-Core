package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class UltraZeroPointVacuumCasingMachine {
    public static final ResourceLocation ID = id("ultra_zero_point_vacuum_displacer_casing");
    public static final ResourceLocation STRUCTURE_ID = id("ultra_zero_point_vacuum_displacer_casing/structure");
    public static final ResourceLocation POOL_ID = id("ultra_zero_point_vacuum_displacer_casing/recipes");

    private static final MachineType TYPE = MachineType.builder(ID, () -> "tile.novaeng_core.ultra_zero_point_vacuum_displacer_casing.name", STRUCTURE_ID)
                                                       .saveRevision("ultra-zero-point-vacuum-displacer-casing-v1")
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(false)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private UltraZeroPointVacuumCasingMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }
}
