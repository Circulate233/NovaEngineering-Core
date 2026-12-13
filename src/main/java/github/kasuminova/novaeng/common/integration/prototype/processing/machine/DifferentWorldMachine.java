package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import github.kasuminova.novaeng.common.integration.prototype.processing.controller.MiningMachineSupport;
import github.kasuminova.novaeng.common.integration.prototype.processing.controller.MiningProfile;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class DifferentWorldMachine {
    public static final ResourceLocation ID = id("different_world");
    public static final ResourceLocation STRUCTURE_ID = id("different_world/structure");
    public static final ResourceLocation POOL_ID = id("different_world/recipes");
    private static final MachineType TYPE = MiningMachineSupport.create(MiningProfile.DIFFERENT_WORLD);

    private DifferentWorldMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        if (MiningMachineSupport.enabled()) event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }
}
