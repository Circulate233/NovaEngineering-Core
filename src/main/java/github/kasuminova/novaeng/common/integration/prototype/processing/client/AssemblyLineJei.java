package github.kasuminova.novaeng.common.integration.prototype.processing.client;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import com.circulation.prototype_eng.api.client.jei.JeiRecipeDisplay;
import com.circulation.prototype_eng.api.client.jei.JeiRecipeIngredients;
import com.circulation.prototype_eng.api.client.jei.JeiRenderOptions;
import com.circulation.prototype_eng.api.client.jei.JeiSlot;
import com.circulation.prototype_eng.api.client.jei.RecipePoolJeiPage;
import com.circulation.prototype_eng.api.client.jei.RecipePoolJeiRecipe;
import com.circulation.prototype_eng.api.client.jei.RecipePoolJeiRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipePool;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.AssemblyLineMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.PositionedResourceRequirement;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import mcp.MethodsReturnNonnullByDefault;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.oredict.OreDictionary;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;
import java.util.Objects;

/**
 * Fixed assembly-line layout: four non-item inputs, sixteen item inputs, then the product.
 */
@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public final class AssemblyLineJei {
    private AssemblyLineJei() {
    }

    @SubscribeEvent
    public static void pages(RecipePoolJeiRegistrationEvent event) {
        event.displays().register(PositionedResourceRequirement.TYPE, (_, requirement, display) -> {
            var value = requirement.payload();
            var target = display.chance(value.chancePercent(), false)
                                .candidates(new JeiRecipeDisplay.CandidateGroup(requirement.id().toString()));
            for (var key : value.candidates()) {
                if (key instanceof AEItemKey item && item.getReadOnlyStack().getMetadata() == OreDictionary.WILDCARD_VALUE) {
                    var shown = item.getReadOnlyStack().copy();
                    shown.setItemDamage(0);
                    key = Objects.requireNonNull(AEItemKey.of(shown));
                }
                target.resource(new GenericStack(key, value.amount()),
                    value.output() ? JeiRecipeDisplay.Role.OUTPUT : JeiRecipeDisplay.Role.INPUT);
            }
        });
        for (var pool : event.pools()) {
            if (pool.id().equals(AssemblyLineMachine.POOL_ID))
                event.pages().register(pool.id(), new Page(pool, event.guiHelper()));
        }
    }

    @MethodsReturnNonnullByDefault
    @ParametersAreNonnullByDefault
    private static final class Page implements RecipePoolJeiPage {
        private final RecipePool pool;
        private final IDrawable background;
        private final List<JeiSlot> inputs = new ObjectArrayList<>();
        private final List<JeiSlot> outputs = ObjectLists.singleton(new JeiSlot(148, 31, 18, 18, 1, JeiSlot.PLAIN));

        private Page(RecipePool pool, IGuiHelper helper) {
            this.pool = pool;
            background = helper.createBlankDrawable(174, 200);
            for (int row = 0; row < 4; row++) inputs.add(new JeiSlot(2, 4 + row * 18, 18, 18, 1, JeiSlot.PLAIN));
            for (int row = 0; row < 4; row++)
                for (int col = 0; col < 4; col++)
                    inputs.add(new JeiSlot(28 + col * 18, 4 + row * 18, 18, 18, 1, JeiSlot.PLAIN));
        }

        @Override
        public RecipePool pool() {
            return pool;
        }

        @Override
        public IDrawable getBackground() {
            return background;
        }

        @Override
        public RecipePoolJeiRecipe createRecipe(MachineRecipe recipe, JeiRecipeDisplay display,
                                                JeiRecipeIngredients ingredients) {
            return new Wrapper(this, recipe, display, ingredients);
        }

        @Override
        public void setRecipe(IRecipeLayout layout, RecipePoolJeiRecipe wrapper, IIngredients ignored) {
            if (!wrapper.isCurrent()) return;
            var fluids = new ObjectArrayList<List<JeiRecipeDisplay.Resource>>();
            var items = new ObjectArrayList<List<JeiRecipeDisplay.Resource>>();
            var result = new ObjectArrayList<List<JeiRecipeDisplay.Resource>>();
            var candidates = new Reference2ObjectOpenHashMap<JeiRecipeDisplay.CandidateGroup, List<JeiRecipeDisplay.Resource>>();
            for (var resource : wrapper.display().resources()) {
                var group = resource.candidates() == null ? null : candidates.get(resource.candidates());
                if (group != null) {
                    group.add(resource);
                    continue;
                }
                group = new ObjectArrayList<>();
                group.add(resource);
                if (resource.candidates() != null) candidates.put(resource.candidates(), group);
                if (resource.role() == JeiRecipeDisplay.Role.OUTPUT) result.add(group);
                else if (resource.stack().what() instanceof AEItemKey) items.add(group);
                else fluids.add(group);
            }
            if (fluids.size() > 4 || items.size() > 16 || result.size() > 1)
                throw new IllegalArgumentException("Assembly-line recipe exceeds its declared four-fluid/sixteen-item layout");
            var ordered = new ObjectArrayList<List<JeiRecipeDisplay.Resource>>();
            ordered.addAll(fluids);
            while (ordered.size() < 4) ordered.add(ObjectLists.emptyList());
            ordered.addAll(items);
            wrapper.ingredients().initialize(layout, inputs, outputs, JeiRenderOptions.defaults());
            wrapper.ingredients().showGroups(layout, ordered, result, inputs.size(), outputs.size());
            layout.setRecipeId(pool.id().getNamespace(), wrapper.recipe().id());
        }
    }

    @MethodsReturnNonnullByDefault
    @ParametersAreNonnullByDefault
    private static final class Wrapper extends RecipePoolJeiRecipe {
        private final Page owner;

        private Wrapper(Page page, MachineRecipe recipe, JeiRecipeDisplay display, JeiRecipeIngredients ingredients) {
            super(page, recipe, display, ingredients);
            owner = page;
        }

        private static void slot(JeiSlot slot) {
            Gui.drawRect(slot.x(), slot.y(), slot.x() + slot.width(), slot.y() + slot.height(), 0xFF71818C);
            Gui.drawRect(slot.x() + 1, slot.y() + 1, slot.x() + slot.width() - 1, slot.y() + slot.height() - 1, 0xFFC4CFD5);
        }

        @Override
        public void drawInfo(Minecraft minecraft, int width, int height, int mouseX, int mouseY) {
            if (!isCurrent()) return;
            super.drawInfo(minecraft, width, height, mouseX, mouseY);
            for (var slot : owner.inputs) slot(slot);
            for (var slot : owner.outputs) slot(slot);
            minecraft.fontRenderer.drawString("→", 129, 36, 0x657782);
            int y = 84;
            for (var line : display().information()) {
                for (var text : minecraft.fontRenderer.listFormattedStringToWidth(line.local(), 170)) {
                    minecraft.fontRenderer.drawString(text, 2, y, 0x404040);
                    y += minecraft.fontRenderer.FONT_HEIGHT + 1;
                }
            }
        }
    }
}
