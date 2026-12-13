package github.kasuminova.novaeng.client.integration.jei;

import github.kasuminova.novaeng.common.integration.recipes.FluidConversion;
import it.unimi.dsi.fastutil.objects.ObjectList;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeCategory;
import mezz.jei.api.recipe.IRecipeCategoryRegistration;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.fluids.FluidStack;

@JEIPlugin
public final class FluidConversionJei implements IModPlugin {
    private static final String UID = "novaeng_core:fluid_conversion";

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var recipe = FluidConversion.recipe();
        if (recipe == null) return;
        var gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new Category(gui.createBlankDrawable(148, 94), gui.createDrawableIngredient(recipe.displayItem())));
    }

    @Override
    public void register(IModRegistry registry) {
        var recipe = FluidConversion.recipe();
        if (recipe != null) registry.addRecipes(ObjectList.of(new Wrapper(recipe)), UID);
    }

    private record Wrapper(FluidConversion.Recipe recipe) implements IRecipeWrapper {
        @Override
        public void getIngredients(IIngredients ingredients) {
            ingredients.setInput(VanillaTypes.ITEM, recipe.displayItem());
            ingredients.setInput(VanillaTypes.FLUID, new FluidStack(recipe.input(), 1000));
            ingredients.setOutput(VanillaTypes.FLUID, new FluidStack(recipe.output(), 1000));
        }

        @Override
        public void drawInfo(Minecraft minecraft, int width, int height, int x, int y) {
            var font = minecraft.fontRenderer;
            var input = recipe.input().getLocalizedName(new FluidStack(recipe.input(), 1000));
            var output = recipe.output().getLocalizedName(new FluidStack(recipe.output(), 1000));
            font.drawString("+", 31, 6, 0x404040);
            font.drawString("→", 87, 6, 0x404040);
            var instruction = I18n.format("new.ftf.recipe.tooltip.0", recipe.displayItem().getDisplayName(), input);
            var chance = I18n.format("new.ftf.recipe.tooltip.1", Math.round(recipe.chance() * 100) + "%", output);
            int row = 21;
            font.drawSplitString(instruction, 0, row, width, 0x404040);
            row += font.getWordWrappedHeight(instruction, width) + 2;
            font.drawSplitString(chance, 0, row, width, 0x404040);
            row += font.getWordWrappedHeight(chance, width) + 2;
            font.drawSplitString(I18n.format("new.ftf.recipe.tooltip.2"), 0, row, width, 0x404040);
        }
    }

    private record Category(IDrawable getBackground, IDrawable getIcon) implements IRecipeCategory<Wrapper> {
        @Override
        public String getUid() {
            return UID;
        }

        @Override
        public String getTitle() {
            return I18n.format("new.ftf.recipe.name");
        }

        @Override
        public String getModName() {
            return "Nova Engineering Core";
        }

        @Override
        public void setRecipe(IRecipeLayout layout, Wrapper recipe, IIngredients ingredients) {
            var items = layout.getItemStacks();
            items.init(0, true, 6, 0);
            items.set(0, recipe.recipe().displayItem());
            var fluids = layout.getFluidStacks();
            fluids.init(0, true, 56, 1, 16, 16, 1000, false, null);
            fluids.init(1, false, 117, 1, 16, 16, 1000, false, null);
            fluids.set(ingredients);
        }
    }
}
