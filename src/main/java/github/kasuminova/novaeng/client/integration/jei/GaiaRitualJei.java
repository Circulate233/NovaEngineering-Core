package github.kasuminova.novaeng.client.integration.jei;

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
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import vazkii.botania.common.block.ModBlocks;
import vazkii.botania.common.item.ModItems;

@JEIPlugin
public final class GaiaRitualJei implements IModPlugin {
    private static final String UID = "novaeng_core:gaia_ritual";
    private static final String LANG = "new.botania.gaya_ceremony.";

    private static ItemStack pylon(int count) {
        return new ItemStack(ModBlocks.pylon, count, 2);
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var pylon = pylon(1);
        var gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new Category(gui.createBlankDrawable(180, 114),
            gui.createDrawableIngredient(pylon), gui.getSlotDrawable()));
    }

    @Override
    public void register(IModRegistry registry) {
        var pylon = pylon(4);
        registry.addRecipeCatalyst(pylon, UID);
        registry.addRecipeCatalyst(new ItemStack(Blocks.BEACON), UID);
        var recipes = new ObjectArrayList<Ritual>(4);
        var head = new ItemStack(ModItems.gaiaHead);
        var lore = new NBTTagList();
        lore.appendTag(new NBTTagString(I18n.format("new.botania.gaiahead.lore1")));
        lore.appendTag(new NBTTagString(I18n.format("new.botania.gaiahead.lore2")));
        head.getOrCreateSubCompound("display").setTag("Lore", lore);
        recipes.add(new Ritual(1, 12, false, ObjectList.of(new ItemStack(ModItems.manaResource, 1, 4)),
            ObjectList.of(new ItemStack(ModItems.manaResource, 8, 5), head)));
        recipes.add(new Ritual(2, 12, false, ObjectList.of(new ItemStack(ModItems.manaResource, 1, 14)),
            ObjectList.of(new ItemStack(ModItems.manaResource, 16, 5), new ItemStack(ModItems.dice), head)));
        var treasure = new ItemStack(com.meteor.extrabotany.common.item.ModItems.treasure);
        var offering = new ItemStack(com.meteor.extrabotany.common.item.ModItems.material, 1, 6);
        var orb = new ItemStack(com.meteor.extrabotany.common.item.ModItems.orb);
        recipes.add(new Ritual(3, 12, true, ObjectList.of(offering, orb), ObjectList.of(treasure)));
        recipes.add(new Ritual(4, 13, true, ObjectList.of(new ItemStack(com.meteor.extrabotany.common.item.ModItems.material, 1, 9)),
            ObjectList.of(treasure, new ItemStack(com.meteor.extrabotany.common.item.ModItems.rewardbags, 3, 0))));
        registry.addRecipes(recipes, UID);
    }

    private record Ritual(int tier, int size, boolean base, ObjectList<ItemStack> offering,
                          ObjectList<ItemStack> rewards) implements IRecipeWrapper {
        @Override
        public void getIngredients(IIngredients ingredients) {
            ingredients.setInputLists(VanillaTypes.ITEM, ObjectList.of(offering));
            ingredients.setOutputs(VanillaTypes.ITEM, rewards);
        }

        @Override
        public void drawInfo(Minecraft minecraft, int width, int height, int mouseX, int mouseY) {
            var font = minecraft.fontRenderer;
            font.drawString("→", 31, 22, 0x52575B);
            font.drawString("?", 168, 8, 0x296BA6);
            var altar = I18n.format(LANG + "tooltipbasic1", I18n.format(LANG + "name" + tier), size);
            font.drawSplitString(altar, 0, 53, width, 0x52575B);
            font.drawSplitString(I18n.format(LANG + "tooltipbasic2", I18n.format(LANG + (base ? "yes" : "no"))),
                0, 55 + font.getWordWrappedHeight(altar, width), width, 0x52575B);
        }

        @Override
        public ObjectList<String> getTooltipStrings(int mouseX, int mouseY) {
            if (mouseX < 162 || mouseX >= 179 || mouseY < 3 || mouseY >= 21) return ObjectList.of();
            var details = new ObjectArrayList<String>(4);
            details.add(I18n.format(LANG + "tooltips1"));
            details.add(I18n.format(LANG + "tooltips2"));
            details.add(I18n.format(LANG + "tooltips3", offering.getFirst().getDisplayName()));
            if (tier == 3 && offering.size() == 2) {
                details.add(I18n.format(LANG + "extooltip",
                    offering.get(1).getDisplayName(), offering.getFirst().getDisplayName()));
            }
            return details;
        }
    }

    private record Category(IDrawable getBackground, IDrawable getIcon,
                            IDrawable slot) implements IRecipeCategory<Ritual> {
        @Override
        public String getUid() {
            return UID;
        }

        @Override
        public String getTitle() {
            return I18n.format(LANG + "name");
        }

        @Override
        public String getModName() {
            return "Botania";
        }

        @Override
        public void drawExtras(Minecraft minecraft) {
            slot.draw(minecraft, 1, 15);
            slot.draw(minecraft, 56, 3);
            slot.draw(minecraft, 81, 3);
            slot.draw(minecraft, 56, 28);
            slot.draw(minecraft, 81, 28);
        }

        @Override
        public void setRecipe(IRecipeLayout layout, Ritual ritual, IIngredients ingredients) {
            var items = layout.getItemStacks();
            items.init(0, true, 1, 15);
            for (int i = 0; i < ritual.rewards().size(); i++) {
                items.init(i + 1, false, 56 + 25 * (i % 2), 3 + 25 * (i / 2));
            }
            items.set(ingredients);
        }
    }
}
