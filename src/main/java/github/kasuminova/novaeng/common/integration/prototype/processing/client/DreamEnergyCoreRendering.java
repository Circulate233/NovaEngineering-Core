package github.kasuminova.novaeng.common.integration.prototype.processing.client;

import com.circulation.prototype_eng.api.client.render.GeckoModelBinding;
import com.circulation.prototype_eng.api.client.render.MachineRenderPass;
import com.circulation.prototype_eng.api.client.render.MachineRenderRegistrationEvent;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.DreamEnergyCoreMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public final class DreamEnergyCoreRendering {
    private DreamEnergyCoreRendering() {
    }

    @SubscribeEvent
    @SuppressWarnings("resource") // PE retains this binding for the client lifetime.
    public static void render(MachineRenderRegistrationEvent event) {
        event.bindings().bindMachine(DreamEnergyCoreMachine.ID, new GeckoModelBinding(
            new ResourceLocation(Tags.MOD_ID, "geo/dream_energy_core.geo.json"),
            new ResourceLocation(Tags.MOD_ID, "textures/dream_energy_core.png"),
            new ResourceLocation(Tags.MOD_ID, "animations/dream_energy_core.animation.json"),
            "test", ObjectLists.emptyList(), 0, 0, 0, 0, MachineRenderPass.DEFAULT, true));
    }
}
