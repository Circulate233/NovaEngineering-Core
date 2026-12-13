package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.network.MachineNetworkDevice;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DysonLink;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Locale;

import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.MAX_CONCURRENT_PROCESSES;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class DysonCloudReceiverMachine {
    public static final ResourceLocation ID = id("dyson_cloud_receiver");
    public static final String TITLE = "tile.novaeng_core.dyson_cloud_receiver.name";
    public static final ResourceLocation POOL_ID = id("dyson_cloud_receiver/recipes");
    public static final ResourceLocation RECEIVE = id("dyson_cloud_receiver/receive");
    public static final ResourceLocation OPTICS = id("dyson_cloud_receiver/optics");
    private static final ComponentType<MachineInstance, NetworkRecipeWork> NETWORK =
        NetworkRecipeWork.component(id("dyson_cloud_receiver/network_work"), MachineNetworkDevice.DEFAULT, NetworkWorkRequirements.EMPTY);
    private static final MachineType TYPE = DysonLink.configure(MachineType.builder(ID, () -> TITLE,
                                                                               id("dyson_cloud_receiver/structure"))
                                                                           .saveRevision("quantum-ray-receiver-v1").recipePool(POOL_ID).requiresNetwork(true).recreated(NETWORK)
                                                                           .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC).attribute(MAX_CONCURRENT_PROCESSES, 2)
                                                                           .workSlot(new WorkSlotDefinition("novaeng.dyson_cloud_receiver.thread.reception", ObjectSets.singleton(RECEIVE)))
                                                                           .workSlot(new WorkSlotDefinition("novaeng.dyson_cloud_receiver.thread.optics", ObjectSets.singleton(OPTICS)))
                                                                           .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16)), 3)
                                                     .onEvent(MachineGuiInfoEvent.class, event -> {
                                                         var link = DysonLink.get(event.machine());
                                                         link.gui(event, true);
                                                         event.addLine(new TextComponentTranslation("novaeng.dyson.gui.receiver_mode." + link.mode().name().toLowerCase(Locale.ROOT)));
                                                     }).build();

    private DysonCloudReceiverMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }
}
