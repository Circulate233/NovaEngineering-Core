package github.kasuminova.novaeng.client.integration.jei;

import github.kasuminova.novaeng.common.integration.recipes.PackMachineItems;
import it.unimi.dsi.fastutil.objects.ObjectList;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.ingredients.VanillaTypes;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

@JEIPlugin
@SuppressWarnings("unused") // Discovered by JEI through the annotation.
public final class FurnaceExperienceJEIPlugin implements IModPlugin {
    @Override
    public void register(IModRegistry registry) {
        registry.addIngredientInfo(ObjectList.of(
                new ItemStack(PackMachineItems.PURPUR_FURANCE_CONTROLLER),
                new ItemStack(PackMachineItems.PURPUR_SMELTING_PLANT_CONTROLLER),
                new ItemStack(PackMachineItems.MELODIC_SMELTING_PLANT_CONTROLLER)),
            VanillaTypes.ITEM, "novaeng.purpur.jei.export.source", "novaeng.purpur.jei.export");
        registry.addIngredientInfo(new FluidStack(FluidRegistry.getFluid("xpjuice"), 1), VanillaTypes.FLUID,
            "novaeng.purpur.jei.export.source", "novaeng.purpur.jei.export");
    }
}
