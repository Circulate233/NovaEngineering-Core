package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.MAX_PROCESS_PARALLELISM;
import static com.circulation.prototype_eng.api.network.MachineNetworkDevice.DEFAULT;
import static com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements.EMPTY;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class BoardAssemblyRoomMachine {
    public static final ResourceLocation ID = id("board_assembly_room");
    public static final ResourceLocation STRUCTURE_ID = id("board_assembly_room/structure");
    public static final ResourceLocation POOL_ID = id("board_assembly_room/recipes");

    private static final ComponentType<MachineInstance, NetworkRecipeWork> NETWORK_WORK =
        NetworkRecipeWork.component(id("board_assembly_room/network_work"),
            DEFAULT,
            EMPTY);
    private static final MachineType TYPE = MachineType.builder(ID, () -> "tile.novaeng_core.board_assembly_room.name", STRUCTURE_ID)
                                                       .saveRevision("board-assembly-room-v1")
                                                       .attribute(MAX_PROCESS_PARALLELISM, 32)
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(true)
                                                       .recreated(NETWORK_WORK)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private BoardAssemblyRoomMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }
}
