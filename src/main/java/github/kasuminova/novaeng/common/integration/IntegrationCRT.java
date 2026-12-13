package github.kasuminova.novaeng.common.integration;

import github.kasuminova.novaeng.common.integration.ae2.NonUniversalStorageCells;
import net.minecraftforge.fml.common.Optional;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import youyihj.zenutils.api.reload.ScriptReloadEvent;

@SuppressWarnings("MethodMayBeStatic")
public class IntegrationCRT {
    public static final IntegrationCRT INSTANCE = new IntegrationCRT();

    private IntegrationCRT() {

    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    @Optional.Method(modid = "zenutils")
    public void onStorageCellRecipesReloaded(ScriptReloadEvent.Post event) {
        NonUniversalStorageCells.removeRecipes();
    }
}
