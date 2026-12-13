package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class NeutronAccretionPlateMachine {
    public static final ResourceLocation POOL_ID = id("neutron_accretion_plate/recipes");
    public static final String TITLE = "tile.novaeng_core.neutron_accretion_plate.name";

    private static final MachineType TYPE = buildType("neutron_accretion_plate", TITLE, 1);
    private static final MachineType FACTORY_TYPE =
        buildType("neutron_accretion_plate_factory", "tile.novaeng_core.neutron_accretion_plate_factory.name", 16);

    private NeutronAccretionPlateMachine() {
    }

    private static MachineType buildType(String name, String title, int workSlots) {
        var builder = MachineType.builder(id(name), () -> title, id("neutron_accretion_plate/structure"))
                                 .saveRevision(name.replace('_', '-') + "-v1")
                                 .recipePool(POOL_ID)
                                 .requiresNetwork(false)
                                 .attribute(StandardMachineAttributes.MAX_CONCURRENT_PROCESSES, workSlots)
                                 .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16));
        for (int index = 0; index < workSlots; index++) {
            builder.workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_" + index));
        }
        return builder.build();
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
        event.registry().register(FACTORY_TYPE);
    }
}
