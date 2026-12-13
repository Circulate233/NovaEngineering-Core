package github.kasuminova.novaeng.common.integration.prototype;

import com.circulation.prototype_eng.api.resource.ModResourceRegistrationEvent;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class PrototypeResources {
    private PrototypeResources() {
    }

    @SubscribeEvent
    public static void register(ModResourceRegistrationEvent event) {
        event.register(Tags.MOD_ID);
    }
}
