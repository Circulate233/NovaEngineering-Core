package github.kasuminova.novaeng.client.handler;

import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.client.gui.GuiCreateWorld;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import xy177.farmersfuturedelight.common.world.FFDWorldTypes;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public final class PackWorldCreation {
    private PackWorldCreation() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void selectWorldType(GuiScreenEvent.InitGuiEvent.Pre event) {
        if (event.getGui() instanceof GuiCreateWorld screen) {
            screen.selectedIndex = FFDWorldTypes.EXTENDED.getId();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void lockWorldType(GuiScreenEvent.InitGuiEvent.Post event) {
        if (event.getGui() instanceof GuiCreateWorld) {
            for (var button : event.getButtonList()) {
                if (button.id == 5) button.enabled = false;
            }
        }
    }
}
