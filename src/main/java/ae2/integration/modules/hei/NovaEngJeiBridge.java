package ae2.integration.modules.hei;

import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraftforge.fluids.FluidStack;
import org.jspecify.annotations.NonNull;

import javax.annotation.Nullable;
import java.util.List;

/** Provides access to AE2's package-private JEI rendering helpers. */
public final class NovaEngJeiBridge implements IIngredientRenderer<FluidStack> {
    public static final IIngredientRenderer<FluidStack> FLUID_RENDERER = new NovaEngJeiBridge();

    private NovaEngJeiBridge() {
    }

    @Override
    public void render(@NonNull Minecraft minecraft, int x, int y, @Nullable FluidStack fluid) {
        if (fluid != null) FluidBlockDrawable.draw(fluid.getFluid(), x, y);
    }

    @Override
    public @NonNull List<String> getTooltip(@NonNull Minecraft minecraft, FluidStack fluid, ITooltipFlag flag) {
        var name = fluid.getLocalizedName();
        var amount = I18n.format("novaeng.jei.fluid_throwing.volume", fluid.amount);
        return flag.isAdvanced() ? List.of(name, amount, fluid.getFluid().getName()) : List.of(name, amount);
    }

    public static IDrawable createBackground(int width, int height) {
        return new HeiBackgroundDrawable(width, height);
    }
}
