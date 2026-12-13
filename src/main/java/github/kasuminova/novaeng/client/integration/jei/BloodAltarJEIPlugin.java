package github.kasuminova.novaeng.client.integration.jei;

import github.kasuminova.novaeng.common.integration.recipes.PackMachineItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.ingredients.VanillaTypes;
import net.minecraft.item.ItemStack;

@JEIPlugin
@SuppressWarnings("unused") // Discovered by JEI through the annotation.
public final class BloodAltarJEIPlugin implements IModPlugin {
    @Override
    public void register(IModRegistry registry) {
        var controller = new ItemStack(PackMachineItems.MM_ALTAR_CONTROLLER);
        registry.addIngredientInfo(controller, VanillaTypes.ITEM,
            "tooltip.novaeng_core.blood_altar", "new.mm_altar.tooltip0",
            "gui.mm_altar.tooltip.4", "gui.mm_altar.tooltip.5");
    }
}
