package github.kasuminova.novaeng.client.integration.jei;

import blusunrize.immersiveengineering.api.tool.ExcavatorHandler.MineralMix;
import blusunrize.immersiveengineering.common.IEContent;
import github.kasuminova.novaeng.common.handler.OreHandler;
import github.kasuminova.novaeng.common.integration.recipes.ImmersiveMineralDefinitions;
import github.kasuminova.novaeng.common.performance.DrillOutputLookup;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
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
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraftforge.oredict.OreDictionary;

import java.util.List;
import java.util.StringJoiner;

@JEIPlugin
public final class MineralDepositsJei implements IModPlugin {
    private static final String CATEGORY = "novaeng_core:mineral_deposits";
    private static final String TEXT = "new.ie.excavator.jei.tooltip.";
    private static final int DEPOSIT_SIZE = 384_000;

    private static void crystal(ObjectList<ItemStack> outputs, Item material, int research, boolean plugin) {
        var stack = new ItemStack(material);
        var researchName = I18n.format("novaeng.mining.jei.research." + research);
        var condition = plugin
            ? I18n.format("new.ie.excavator.tooltips3", researchName, RegistryPackItems.ADDITIONAL_COMPONENT_3.stack().getDisplayName())
            : I18n.format("new.ie.excavator.tooltips1", researchName);
        var lore = new NBTTagList();
        lore.appendTag(new NBTTagString(condition));
        lore.appendTag(new NBTTagString(I18n.format("new.ie.excavator.tooltips2")));
        stack.getOrCreateSubCompound("display").setTag("Lore", lore);
        outputs.add(stack);
    }

    private static Deposit mineral(MineralMix deposit) {
        var sample = new ItemStack(IEContent.itemCoresample);
        var nameKey = "desc.immersiveengineering.info.mineral." + deposit.name;
        var name = I18n.hasKey(nameKey) ? I18n.format(nameKey) : deposit.name;
        sample.getOrCreateSubCompound("display").setString("Name", "§b" + name);
        sample.getTagCompound().setString("mineral", deposit.name);
        var outputs = new ObjectArrayList<ItemStack>(deposit.ores.length);
        float weight = 0.0F;
        for (float chance : deposit.chances) weight += chance;
        for (int i = 0; i < deposit.ores.length; i++) {
            var ore = OreHandler.OreDictHelper.getPriorityItemFromOreDict(deposit.ores[i]);
            if (ore.isEmpty()) continue;
            ore.setCount(Math.round(DEPOSIT_SIZE * deposit.chances[i] / weight));
            if (!ore.isEmpty()) outputs.add(ore);
        }
        var beacon = OreHandler.oreVeinStack(deposit.name);
        return new Deposit(beacon.isEmpty() ? ObjectList.of(sample) : ObjectList.of(sample, beacon),
            outputs, dimensions(deposit), true);
    }

    private static String dimensions(MineralMix deposit) {
        var whitelist = deposit.dimensionWhitelist;
        if (whitelist.length == 1 && whitelist[0] == 6666) return I18n.format(TEXT + "ore_vein");
        var names = new StringJoiner(", ");
        for (int id : whitelist) {
            var key = "new.dim.name" + id;
            names.add(I18n.hasKey(key) ? I18n.format(key) : Integer.toString(id));
        }
        return I18n.format(TEXT + "ore_vein.white", names.toString());
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registry) {
        var gui = registry.getJeiHelpers().getGuiHelper();
        registry.addRecipeCategories(new Category(gui.createBlankDrawable(176, 108),
            gui.createDrawableIngredient(new ItemStack(IEContent.blockMetalMultiblock, 1, 12))));
    }

    @Override
    public void register(IModRegistry registry) {
        var recipes = new ObjectArrayList<Deposit>();
        var excavators = OreDictionary.getOres("excavator", false);
        var crystals = new ObjectArrayList<ItemStack>();
        for (int index = 0; index < 6; index++) {
            crystal(crystals, DrillOutputLookup.crystal(index), index / 2, index == 5);
        }
        recipes.add(new Deposit(excavators, crystals, TEXT + "0", false));
        for (var deposit : ImmersiveMineralDefinitions.deposits()) {
            var recipe = mineral(deposit);
            if (!recipe.outputs().isEmpty()) recipes.add(recipe);
        }
        registry.addRecipes(recipes, CATEGORY);
        for (var excavator : excavators) registry.addRecipeCatalyst(excavator, CATEGORY);
        registry.addRecipeCatalyst(new ItemStack(IEContent.blockMetalMultiblock, 1, 11), CATEGORY);
        registry.addRecipeCatalyst(new ItemStack(IEContent.blockMetalMultiblock, 1, 12), CATEGORY);
        registry.addRecipeCatalyst(new ItemStack(IEContent.blockMetalDevice1, 1, 7), CATEGORY);
        var scanner = Item.getByNameOrId("orevisualdetector:scanner");
        if (scanner != null) registry.addRecipeCatalyst(new ItemStack(scanner), CATEGORY);
        registry.addRecipeCatalyst(RegistryPackItems.MINERAL_PROBE.stack(), CATEGORY);
    }

    private record Deposit(List<ItemStack> inputs, List<ItemStack> outputs, String description,
                           boolean mineral) implements IRecipeWrapper {
        @Override
        public void getIngredients(IIngredients ingredients) {
            ingredients.setInputs(VanillaTypes.ITEM, inputs);
            ingredients.setOutputs(VanillaTypes.ITEM, outputs);
        }

        @Override
        public void drawInfo(Minecraft minecraft, int width, int height, int mouseX, int mouseY) {
            var font = minecraft.fontRenderer;
            if (mineral) {
                int y = 37;
                for (var line : font.listFormattedStringToWidth(I18n.format(TEXT + "1"), width)) {
                    font.drawString(line, 0, y, 0x52575B);
                    y += font.FONT_HEIGHT;
                }
                font.drawSplitString(I18n.format(TEXT + "2"), 0, y + 2, width, 0x52575B);
                font.drawSplitString(description, 0, y + 22, width, 0x52575B);
            } else {
                font.drawSplitString(I18n.format(description), 0, 39, width, 0x52575B);
            }
        }
    }

    private record Category(IDrawable getBackground, IDrawable getIcon) implements IRecipeCategory<Deposit> {
        @Override
        public String getUid() {
            return CATEGORY;
        }

        @Override
        public String getTitle() {
            return I18n.format("ie.manual.entry.excavator.name");
        }

        @Override
        public String getModName() {
            return "Nova Engineering Core";
        }

        @Override
        public void setRecipe(IRecipeLayout layout, Deposit recipe, IIngredients ingredients) {
            var slots = layout.getItemStacks();
            if (recipe.mineral()) {
                for (int i = 0; i < recipe.inputs().size(); i++) {
                    slots.init(i, true, 0, i * 18);
                    slots.set(i, recipe.inputs().get(i));
                }
            } else {
                slots.init(0, true, 0, 0);
                slots.set(0, recipe.inputs());
            }
            for (int i = 0; i < recipe.outputs().size(); i++) {
                slots.init(i + 2, false, 26 + (i % 6) * 25, (i / 6) * 18);
                slots.set(i + 2, recipe.outputs().get(i));
            }
        }
    }
}
