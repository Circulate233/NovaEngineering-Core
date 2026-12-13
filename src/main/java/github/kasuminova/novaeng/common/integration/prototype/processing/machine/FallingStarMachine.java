package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.network.MachineNetworkDevice;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.storage.ResourceHatch;
import com.circulation.prototype_eng.api.structure.MachineStructureHost;
import com.circulation.prototype_eng.api.structure.StructureTransform;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.PROCESS_SPEED;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.structureHatch;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class FallingStarMachine {
    public static final String TITLE = "tile.novaeng_core.falling_star.name";
    public static final ResourceLocation POOL_ID = id("falling_star/recipes");
    private static final ResourceLocation CLUSTER = new ResourceLocation("bloodmagic", "decorative_brick");
    private static final BlockPos MATERIAL = new BlockPos(3, -4, 5);
    private static final BlockPos CATALYST = new BlockPos(-3, -4, 5);
    private static final ComponentType<MachineInstance, Ports> PORTS =
        new ComponentType<>(id("falling_star/ports"), _ -> new Ports(), ObjectLists.emptyList());
    private static final MachineType TYPE = MachineType.builder(id("falling_star"), () -> TITLE, id("falling_star/structure"))
                                                       .saveRevision("falling-star-v1").recipePool(POOL_ID).requiresNetwork(true)
                                                       .recreated(NetworkRecipeWork.component(id("falling_star/network_work"), MachineNetworkDevice.DEFAULT,
                                                           NetworkWorkRequirements.EMPTY))
                                                       .recreated(PORTS)
                                                       .onEvent(MachineStructureUpdateEvent.class, FallingStarMachine::structure)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16)).build();

    private FallingStarMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static ResourceHatch material(MachineInstance machine) {
        return machine.components().get(PORTS).material;
    }

    public static ResourceHatch catalyst(MachineInstance machine) {
        return machine.components().get(PORTS).catalyst;
    }

    private static void structure(MachineStructureUpdateEvent event) {
        var machine = event.machine();
        var ports = machine.components().get(PORTS);
        ports.material = event.formed() ? structureHatch(machine, MATERIAL).resource() : null;
        ports.catalyst = event.formed() ? structureHatch(machine, CATALYST).resource() : null;
        double speed = 1;
        if (event.formed() && machine.lifecycle().host() instanceof MachineStructureHost host
            && host.structureConfiguration() != null) {
            var transform = StructureTransform.of(host.structureConfiguration().orientation());
            for (int x = -3; x <= 3; x += 6) {
                for (int z = 2; z <= 8; z += 6) {
                    var position = transform.applyAt(host.identity().controllerPos(), new BlockPos(x, -3, z));
                    var state = host.world().getBlockState(position);
                    var block = state.getBlock();
                    if (CLUSTER.equals(block.getRegistryName()) && block.getMetaFromState(state) == 2) speed /= .84;
                }
            }
        }
        machine.attributes().setBase(PROCESS_SPEED, speed);
    }

    private static final class Ports {
        private ResourceHatch material;
        private ResourceHatch catalyst;
    }
}
