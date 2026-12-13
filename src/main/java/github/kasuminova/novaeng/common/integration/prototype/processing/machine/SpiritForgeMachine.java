package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.network.MachineNetworkDevice;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DemonWillHatch;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.jetbrains.annotations.Nullable;

import static github.kasuminova.novaeng.common.crafttweaker.util.NovaEngUtils.formatDouble;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class SpiritForgeMachine {
    public static final ResourceLocation ID = id("spirit_forge");
    public static final String TITLE = "tile.novaeng_core.spirit_forge.name";
    public static final ResourceLocation POOL_ID = id("spirit_forge/recipes");
    public static final ResourceLocation FORGING = id("spirit_forge/forging");
    public static final ResourceLocation CRYSTALLIZING = id("spirit_forge/crystallizing");
    public static final ResourceLocation RELEASING = id("spirit_forge/releasing");
    public static final ResourceLocation INFUSING = id("spirit_forge/infusing");

    private static final MachineType TYPE = MachineType.builder(ID, () -> TITLE, id("spirit_forge/structure"))
                                                       .saveRevision("spirit-forge-v1")
                                                       .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC)
                                                       .requiresNetwork(true)
                                                       .recreated(NetworkRecipeWork.component(id("spirit_forge/network_work"), MachineNetworkDevice.DEFAULT,
                                                           NetworkWorkRequirements.EMPTY))
                                                       .recipePool(POOL_ID)
                                                       .attribute(StandardMachineAttributes.MAX_CONCURRENT_PROCESSES, 4)
                                                       .onEvent(MachineGuiInfoEvent.class, SpiritForgeMachine::gui)
                                                       .workSlot(new WorkSlotDefinition("novaeng.spirit_forge.thread.forging", ObjectSets.singleton(FORGING)))
                                                       .workSlot(new WorkSlotDefinition("novaeng.spirit_forge.thread.crystallizing", ObjectSets.singleton(CRYSTALLIZING)))
                                                       .workSlot(new WorkSlotDefinition("novaeng.spirit_forge.thread.releasing", ObjectSets.singleton(RELEASING)))
                                                       .workSlot(new WorkSlotDefinition("novaeng.spirit_forge.thread.infusing", ObjectSets.singleton(INFUSING)))
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private SpiritForgeMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    private static void gui(MachineGuiInfoEvent event) {
        var hatch = hatch(event.machine());
        if (hatch == null) {
            event.addLine(new TextComponentTranslation("novaeng.spirit_forge.no_hatch"));
        } else if (Double.isInfinite(hatch.will())) {
            event.addLine(new TextComponentTranslation("novaeng.spirit_forge.gui.infinite"));
        } else {
            event.addLine(new TextComponentTranslation("novaeng.spirit_forge.gui.stored",
                formatDouble(hatch.will(), 2), formatDouble(DemonWillHatch.CAPACITY, 0)));
        }
    }

    public static @Nullable DemonWillHatch hatch(MachineInstance machine) {
        var ports = machine.structureComponents().get(DemonWillHatch.PORT);
        if (ports.isEmpty()) return null;
        var hatch = ports.getFirst().entry().component();
        return hatch.available() ? hatch : null;
    }
}
