package github.kasuminova.novaeng.client.integration.jei;

import ae2.integration.modules.hei.NovaEngJeiBridge;
import de.ellpeck.actuallyadditions.mod.fluids.InitFluids;
import de.ellpeck.actuallyadditions.mod.items.InitItems;
import de.ellpeck.actuallyadditions.mod.items.metalists.TheMiscItems;
import github.kasuminova.novaeng.common.integration.recipes.FluidConversion;
import hellfirepvp.astralsorcery.common.data.config.Config;
import hellfirepvp.astralsorcery.common.item.crystal.base.ItemRockCrystalBase;
import hellfirepvp.astralsorcery.common.lib.BlocksAS;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import mezz.jei.api.IGuiHelper;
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
import mustapelto.deepmoblearning.common.DMLRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.oredict.OreDictionary;
import org.jspecify.annotations.NonNull;

import javax.annotation.Nullable;
import java.util.List;

@JEIPlugin
public final class FluidConversionJei implements IModPlugin {
    private static final String UID = "novaeng_core:fluid_conversion";
    private static final String TEXT = "novaeng.jei.fluid_throwing.";
    private static final int WIDTH = 174;
    private static final int HEIGHT = 144;
    private static final int FLUID_X = 77;
    private static final int OUTPUT_X = 140;
    private static final int ROW_Y = 43;

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new Category(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void register(IModRegistry registry) {
        registry.addRecipes(recipes(), UID);
    }

    private static List<Wrapper> recipes() {
        var recipes = new ObjectArrayList<Wrapper>();
        var conversion = FluidConversion.recipe();
        if (conversion != null) {
            recipes.add(new Wrapper(List.of(List.of(conversion.displayItem())),
                new FluidStack(conversion.input(), 1000), ItemStack.EMPTY, new FluidStack(conversion.output(), 1000),
                List.of(I18n.format(TEXT + "source"), I18n.format(TEXT + "chance", Math.round(conversion.chance() * 100)),
                    I18n.format(TEXT + "item_consumed"))));
        }
        if (Loader.isModLoaded("actuallyadditions")) {
            recipes.add(oil(TheMiscItems.CRYSTALLIZED_CANOLA_SEED, InitFluids.fluidRefinedCanolaOil, InitFluids.fluidCrystalOil));
            recipes.add(oil(TheMiscItems.EMPOWERED_CANOLA_SEED, InitFluids.fluidCrystalOil, InitFluids.fluidEmpoweredOil));
        }
        if (Loader.isModLoaded("astralsorcery")) {
            if (Config.craftingLiqCelestialCrystalForm) {
                var crystals = new ObjectArrayList<ItemStack>();
                for (var item : ForgeRegistries.ITEMS) {
                    if (item instanceof ItemRockCrystalBase) crystals.add(new ItemStack(item));
                }
                recipes.add(new Wrapper(List.of(List.of(new ItemStack(ItemsAS.craftingComponent, 2, 2)), crystals),
                    new FluidStack(BlocksAS.fluidLiquidStarlight, 1000), new ItemStack(BlocksAS.celestialCrystals), null,
                    List.of(I18n.format(TEXT + "source_floor"), I18n.format(TEXT + "crystal_time"), I18n.format(TEXT + "block_result"))));
            }
            if (Config.liquidStarlightInfusedWood) {
                recipes.add(new Wrapper(List.of(List.copyOf(OreDictionary.getOres("logWood"))),
                    new FluidStack(BlocksAS.fluidLiquidStarlight, 1000), new ItemStack(BlocksAS.blockInfusedWood), null,
                    List.of(I18n.format(TEXT + "fluid_retained"))));
            }
        }
        if (Loader.isModLoaded("deepmoblearning")) {
            recipes.add(new Wrapper(List.of(List.of(new ItemStack(DMLRegistry.ITEM_GLITCH_FRAGMENT)),
                List.of(new ItemStack(Items.DYE, 1, 4)), List.of(new ItemStack(Items.GOLD_INGOT))),
                new FluidStack(FluidRegistry.WATER, 1000), new ItemStack(DMLRegistry.ITEM_GLITCH_INGOT), null,
                List.of(I18n.format(TEXT + "glitch_time"), I18n.format(TEXT + "fluid_retained"))));
        }
        return recipes;
    }

    private static Wrapper oil(TheMiscItems seed, Fluid input, Fluid output) {
        return new Wrapper(List.of(List.of(new ItemStack(InitItems.itemMisc, 1, seed.ordinal()))),
            new FluidStack(input, 1000), ItemStack.EMPTY, new FluidStack(output, 1000),
            List.of(I18n.format(TEXT + "source"), I18n.format(TEXT + "stack_consumed")));
    }

    private record Wrapper(List<List<ItemStack>> inputs, FluidStack fluid, ItemStack itemOutput,
                           @Nullable FluidStack fluidOutput, List<String> information) implements IRecipeWrapper {
        @Override
        public void getIngredients(IIngredients ingredients) {
            ingredients.setInputLists(VanillaTypes.ITEM, inputs);
            ingredients.setInput(VanillaTypes.FLUID, fluid);
            if (!itemOutput.isEmpty()) ingredients.setOutput(VanillaTypes.ITEM, itemOutput);
            if (fluidOutput != null) ingredients.setOutput(VanillaTypes.FLUID, fluidOutput);
        }

        @Override
        public void drawInfo(Minecraft minecraft, int width, int height, int mouseX, int mouseY) {
            var font = minecraft.fontRenderer;
            var title = I18n.format(TEXT + "submerge");
            font.drawString(title, (width - font.getStringWidth(title)) / 2, 12, 0x7E7E7E);
            int row = 80;
            for (var line : information) {
                for (var wrapped : font.listFormattedStringToWidth(line, width - 12)) {
                    font.drawString(wrapped, 6, row, 0x7E7E7E);
                    row += font.FONT_HEIGHT;
                }
            }
        }
    }

    private static final class Category implements IRecipeCategory<Wrapper> {
        private final IDrawable background = NovaEngJeiBridge.createBackground(WIDTH, HEIGHT);
        private final IDrawable icon;
        private final IDrawable slot;
        private final IDrawable arrow;

        private Category(IGuiHelper gui) {
            var texture = new ResourceLocation("ae2", "textures/guis/jei.png");
            icon = gui.createDrawableIngredient(new ItemStack(Items.WATER_BUCKET));
            slot = gui.createDrawable(texture, 0, 34, 18, 18);
            arrow = gui.createDrawable(texture, 0, 0, 24, 17);
        }

        @Override
        public @NonNull String getUid() {
            return UID;
        }

        @Override
        public @NonNull String getTitle() {
            return I18n.format(TEXT + "title");
        }

        @Override
        public @NonNull String getModName() {
            return "Nova Engineering Core";
        }

        @Override
        public @NonNull IDrawable getBackground() {
            return background;
        }

        @Override
        public IDrawable getIcon() {
            return icon;
        }

        @Override
        public void drawExtras(@NonNull Minecraft minecraft) {
            arrow.draw(minecraft, 45, ROW_Y);
            arrow.draw(minecraft, 105, ROW_Y);
        }

        @Override
        public void setRecipe(IRecipeLayout layout, Wrapper recipe, @NonNull IIngredients ingredients) {
            var items = layout.getItemStacks();
            int y = ROW_Y - (recipe.inputs().size() - 1) * 9;
            for (int i = 0; i < recipe.inputs().size(); i++) {
                items.init(i, true, 12, y + i * 18);
                items.setBackground(i, slot);
                items.set(i, recipe.inputs().get(i));
            }
            var fluids = layout.getFluidStacks();
            fluids.init(0, true, NovaEngJeiBridge.FLUID_RENDERER, FLUID_X, ROW_Y, 16, 16, 0, 0);
            fluids.set(0, recipe.fluid());
            if (recipe.fluidOutput() != null) {
                fluids.init(1, false, NovaEngJeiBridge.FLUID_RENDERER, OUTPUT_X, ROW_Y, 16, 16, 0, 0);
                fluids.set(1, recipe.fluidOutput());
            } else {
                items.init(100, false, OUTPUT_X - 1, ROW_Y - 1);
                items.setBackground(100, slot);
                items.set(100, recipe.itemOutput());
            }
        }
    }
}
