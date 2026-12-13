package github.kasuminova.novaeng.client.gui;

import ae2.api.crafting.PatternDetailsHelper;
import ae2.api.stacks.GenericStack;
import ae2.client.Point;
import ae2.client.gui.StackWithBounds;
import ae2.client.gui.style.GuiStyle;
import ae2.client.gui.style.GuiStyleManager;
import ae2.client.gui.widgets.AETextField;
import ae2.client.gui.widgets.Scrollbar;
import github.kasuminova.novaeng.common.container.ContainerEFabricatorPatternSearch;
import github.kasuminova.novaeng.common.container.data.EFabricatorPatternData;
import github.kasuminova.novaeng.common.network.NovaNetwork;
import github.kasuminova.novaeng.common.network.PktEFabricatorPatternSearchGUIAction;
import github.kasuminova.novaeng.common.network.PktEFabricatorPatternSearchGUIAction.Action;
import github.kasuminova.novaeng.common.tile.ecotech.efabricator.EFabricatorController;
import github.kasuminova.novaeng.common.util.AEStackDisplay;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;

import javax.annotation.Nullable;
import java.awt.Rectangle;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

public final class GuiEFabricatorPatternSearch extends GuiEFabricator<ContainerEFabricatorPatternSearch> {
    private static final int GRID_X = 9;
    private static final int GRID_Y = 43;
    private static final int COLS = 12;
    private static final int ROWS = 4;
    private static final int CELL = 18;

    private final Scrollbar scrollbar;
    private final Object2ObjectLinkedOpenHashMap<PatternLocation, PatternEntry> patterns = new Object2ObjectLinkedOpenHashMap<>();
    private final ObjectArrayList<PatternEntry> visible = new ObjectArrayList<>();
    private final AETextField inputSearch;
    private final AETextField outputSearch;

    public GuiEFabricatorPatternSearch(EFabricatorController controller, EntityPlayer player) {
        super(new ContainerEFabricatorPatternSearch(controller, player), "efabricator_pattern_search_bg_dark", true);
        scrollbar = scroll("patterns", new Rectangle(GRID_X, GRID_Y, COLS * CELL, ROWS * CELL),
            230, GRID_Y, ROWS * CELL);
        var palette = GuiStyleManager.loadStyleDoc("/screens/common/palette.json");
        inputSearch = createField(palette, "input", 9);
        outputSearch = createField(palette, "output", 124);
    }

    private static String displayName(GenericStack stack) {
        return normalize(stack.what().getDisplayName().getUnformattedText());
    }

    private static String normalize(String text) {
        return TextFormatting.getTextWithoutFormattingCodes(text).trim().toLowerCase(Locale.ROOT);
    }

    private AETextField createField(GuiStyle palette, String direction, int x) {
        var field = new AETextField(palette, Minecraft.getMinecraft().fontRenderer, 0, 0, 109, 14);
        field.setMaxStringLength(128);
        field.setPlaceholder(I18n.format("gui.efabricator.pattern_search." + direction));
        field.setResponder(ignored -> filter(true));
        widgets.add(direction, field, new Point(x, 21));
        return field;
    }

    public void onDataUpdate(EFabricatorPatternData data, boolean fullUpdate) {
        if (fullUpdate) patterns.clear();
        for (var group : data.patterns().values()) {
            for (var entry : group) {
                var location = new PatternLocation(entry.pos(), entry.slot());
                if (entry.pattern().isEmpty()) patterns.remove(location);
                else patterns.put(location, describe(location, entry.pattern()));
            }
        }
        filter(false);
    }

    private PatternEntry describe(PatternLocation location, ItemStack pattern) {
        var details = PatternDetailsHelper.decodePattern(pattern, mc.world);
        if (details == null) return new PatternEntry(location, pattern, null, ObjectLists.emptyList(), "");
        var inputs = new ObjectArrayList<String>();
        for (var input : details.getInputs()) {
            if (input == null) continue;
            for (var option : input.possibleInputs()) {
                if (option != null) inputs.add(displayName(option));
            }
        }
        var output = details.getPrimaryOutput();
        return new PatternEntry(location, pattern, output, inputs, output == null ? "" : displayName(output));
    }

    private void filter(boolean resetScroll) {
        String input = normalize(inputSearch.getText());
        String output = normalize(outputSearch.getText());
        visible.clear();
        for (var pattern : patterns.values()) {
            if (input.isEmpty() && output.isEmpty()
                || !input.isEmpty() && pattern.matchesInput(input)
                || !output.isEmpty() && pattern.outputName().contains(output)) {
                visible.add(pattern);
            }
        }
        int rows = (visible.size() + COLS - 1) / COLS;
        scrollbar.setRange(0, Math.max(0, rows - ROWS), ROWS);
        if (resetScroll) scrollbar.setCurrentScroll(0);
    }

    @Override
    public void drawBG(int x, int y, int mouseX, int mouseY, float partialTicks) {
        super.drawBG(x, y, mouseX, mouseY, partialTicks);
        drawRect(x + GRID_X - 1, y + GRID_Y - 1, x + 238, y + GRID_Y + ROWS * CELL + 1, 0xE8151F2D);
    }

    @Override
    public void drawFG(int x, int y, int mouseX, int mouseY) {
        label(I18n.format("gui.efabricator.pattern_search.title"), 8, 4, 148);
        int first = scrollbar.getCurrentScroll() * COLS;
        for (int i = 0; i < ROWS * COLS; i++) {
            int sx = GRID_X + (i % COLS) * CELL;
            int sy = GRID_Y + (i / COLS) * CELL;
            boolean hovered = over(mouseX, mouseY, sx, sy, CELL, CELL);
            drawRect(sx, sy, sx + CELL - 1, sy + CELL - 1, hovered ? 0xFF405873 : 0xFF26374B);
            int index = first + i;
            if (index < visible.size()) stack(visible.get(index).icon(), sx + 1, sy);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        if (!inputSearch.isMouseOver(mouseX, mouseY)) inputSearch.setFocused(false);
        if (!outputSearch.isMouseOver(mouseX, mouseY)) outputSearch.setFocused(false);
        if (over(mouseX, mouseY, GRID_X, GRID_Y, COLS * CELL, ROWS * CELL)) {
            resetSlotDrag();
            if (button == 0) {
                var pattern = patternAt(mouseX, mouseY);
                if (!mc.player.inventory.getItemStack().isEmpty()) {
                    NovaNetwork.sendToServer(new PktEFabricatorPatternSearchGUIAction(Action.PUT_PATTERN));
                } else if (pattern != null) {
                    var location = pattern.location();
                    NovaNetwork.sendToServer(new PktEFabricatorPatternSearchGUIAction(Action.PICKUP_PATTERN, location.pos(), location.slot()));
                }
            }
            return;
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderHoveredToolTip(int mouseX, int mouseY) {
        if (over(mouseX, mouseY, GRID_X, GRID_Y, COLS * CELL, ROWS * CELL)) {
            if (!mc.player.inventory.getItemStack().isEmpty()) {
                drawTooltipLines(ItemStack.EMPTY, mouseX, mouseY,
                    ObjectLists.singleton(I18n.format("gui.efabricator.pattern_search.put_pattern")));
                return;
            }
            var pattern = patternAt(mouseX, mouseY);
            if (pattern != null) {
                drawItemTooltipWithImages(mouseX, mouseY, pattern.pattern(), getItemToolTip(pattern.pattern()));
                return;
            }
        }
        super.renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    public StackWithBounds getStackUnderMouse(double mouseX, double mouseY) {
        var pattern = patternAt((int) mouseX, (int) mouseY);
        if (pattern != null && pattern.output() != null) {
            int col = ((int) mouseX - guiLeft - GRID_X) / CELL;
            int row = ((int) mouseY - guiTop - GRID_Y) / CELL;
            return new StackWithBounds(pattern.output(), new Rectangle(guiLeft + GRID_X + col * CELL + 1,
                guiTop + GRID_Y + row * CELL, 16, 16));
        }
        return super.getStackUnderMouse(mouseX, mouseY);
    }

    @Nullable
    private PatternEntry patternAt(int mouseX, int mouseY) {
        if (!over(mouseX, mouseY, GRID_X, GRID_Y, COLS * CELL, ROWS * CELL)) return null;
        int col = (mouseX - guiLeft - GRID_X) / CELL;
        int row = (mouseY - guiTop - GRID_Y) / CELL + scrollbar.getCurrentScroll();
        int index = row * COLS + col;
        return index < visible.size() ? visible.get(index) : null;
    }

    private record PatternLocation(BlockPos pos, int slot) {
    }

    private record PatternEntry(PatternLocation location, ItemStack pattern, @Nullable GenericStack output,
                                List<String> inputs, String outputName) {
        ItemStack icon() {
            return output == null ? pattern : AEStackDisplay.toItemStack(output);
        }

        boolean matchesInput(String query) {
            for (String name : inputs) {
                if (name.contains(query)) return true;
            }
            return false;
        }
    }
}
