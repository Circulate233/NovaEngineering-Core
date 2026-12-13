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
public final class MineralExtractorMachine {
    public static final ResourceLocation ID = id("mineral_extractor");
    public static final ResourceLocation STRUCTURE_ID = id("mineral_extractor/structure");
    public static final ResourceLocation POOL_ID = id("mineral_extractor/recipes");
    private static final MachineType TYPE = MiningMachineSupport.create(MiningProfile.MINERAL_EXTRACTOR);

    private MineralExtractorMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        if (MiningMachineSupport.enabled()) event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }
}
