package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.MAX_CONCURRENT_PROCESSES;
import static com.circulation.prototype_eng.api.network.MachineNetworkDevice.DEFAULT;
import static com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements.EMPTY;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class NeutronStatePatternScannerMachine {
    public static final ResourceLocation ID = id("nsemc");
    public static final ResourceLocation STRUCTURE_ID = id("nsemc/structure");
    public static final ResourceLocation POOL_ID = id("nsemc/recipes");

    private static final ComponentType<MachineInstance, NetworkRecipeWork> NETWORK_WORK =
        NetworkRecipeWork.component(id("nsemc/network_work"),
            DEFAULT,
            EMPTY);
    private static final MachineType TYPE = MachineType.builder(ID, () -> "tile.novaeng_core.nsemc.name", STRUCTURE_ID)
                                                       .saveRevision("nsemc-v1")
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.scanning_0"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.scanning_1"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.scanning_2"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.scanning_3"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.scanning_4"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.scanning_5"))
                                                       .attribute(MAX_CONCURRENT_PROCESSES, 6)
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(true)
                                                       .recreated(NETWORK_WORK)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private NeutronStatePatternScannerMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }
}
