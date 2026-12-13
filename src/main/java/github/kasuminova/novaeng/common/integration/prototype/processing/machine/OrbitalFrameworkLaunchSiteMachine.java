package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.network.MachineNetworkDevice;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DysonLink;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class OrbitalFrameworkLaunchSiteMachine {
    public static final String TITLE = "tile.novaeng_core.orbital_framework_launch_site.name";
    public static final ResourceLocation POOL_ID = id("orbital_framework_launch_site/recipes");
    private static final ComponentType<MachineInstance, NetworkRecipeWork> NETWORK =
        NetworkRecipeWork.component(id("orbital_framework_launch_site/network_work"), MachineNetworkDevice.DEFAULT, NetworkWorkRequirements.EMPTY);
    private static final MachineType TYPE = DysonLink.configure(MachineType.builder(id("orbital_framework_launch_site"), () -> TITLE,
                                                                               id("orbital_framework_launch_site/structure"))
                                                                           .saveRevision("orbital-framework-v1").recipePool(POOL_ID).requiresNetwork(true).recreated(NETWORK)
                                                                           .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC).processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16)), 1)
                                                     .onEvent(MachineGuiInfoEvent.class, event -> {
                                                         var link = DysonLink.get(event.machine());
                                                         link.gui(event, false);
                                                         if (link.channel())
                                                             event.addLine(new TextComponentTranslation("novaeng.dyson.failed.11"));
                                                     }).build();

    private OrbitalFrameworkLaunchSiteMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }
}
