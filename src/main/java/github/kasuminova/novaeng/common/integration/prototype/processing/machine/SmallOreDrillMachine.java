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
public final class SmallOreDrillMachine {
    public static final ResourceLocation ID = id("small_ore_drill");
    public static final ResourceLocation STRUCTURE_ID = id("small_ore_drill/structure");
    public static final ResourceLocation POOL_ID = id("small_ore_drill/recipes");
    private static final MachineType TYPE = MiningMachineSupport.create(MiningProfile.SMALL_ORE_DRILL);

    private SmallOreDrillMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        if (MiningMachineSupport.enabled()) event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }
}
