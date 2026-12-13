package github.kasuminova.novaeng.client.gui;

import ae2.client.gui.widgets.Scrollbar;
import github.kasuminova.novaeng.common.container.ContainerEStorageController;
import github.kasuminova.novaeng.common.container.data.EStorageCellData;
import github.kasuminova.novaeng.common.container.data.EStorageEnergyData;
import github.kasuminova.novaeng.common.crafttweaker.util.NovaEngUtils;
import github.kasuminova.novaeng.common.tile.ecotech.estorage.EStorageController;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.awt.Rectangle;
import java.util.List;

public final class GuiEStorageController extends GuiEco<ContainerEStorageController> {
    private static final ResourceLocation CELLS = new ResourceLocation(Tags.MOD_ID, "textures/gui/estorage_controller_elements.png");
    private static final int CELL_X = 178;
    private static final int CELL_Y = 22;
    private static final int CELL_HEIGHT = 28;
    private static final int VISIBLE_CELLS = 3;
    private final Scrollbar cells;
    private List<EStorageCellData> cellData = ObjectLists.emptyList();
    private EStorageEnergyData energy = new EStorageEnergyData(0, 0, 0);
    private double usedBytes;
    private double totalBytes;
    private double usedTypes;
    private double totalTypes;

    public GuiEStorageController(EStorageController controller, EntityPlayer player) {
        super(new ContainerEStorageController(controller, player),
            new ResourceLocation(Tags.MOD_ID, "textures/gui/estorage_controller.png"), 256, 207);
        cells = scroll("cells", new Rectangle(CELL_X, CELL_Y, 67, VISIBLE_CELLS * CELL_HEIGHT),
            246, CELL_Y, VISIBLE_CELLS * CELL_HEIGHT);
    }

    private static String number(double amount) {
        return NovaEngUtils.formatNumber((long) amount, 1);
    }

    private static String percent(double amount, double capacity) {
        return NovaEngUtils.formatDouble(capacity > 0 ? 100.0 * amount / capacity : 0, 1);
    }

    public void onDataReceived(List<EStorageCellData> data, EStorageEnergyData energy) {
        this.cellData = data;
        this.energy = energy;
        usedBytes = totalBytes = usedTypes = totalTypes = 0;
        for (var cell : data) {
            usedBytes += cell.usedBytes();
            totalBytes += cell.totalBytes();
            usedTypes += cell.usedTypes();
            totalTypes += cell.totalTypes();
        }
        cells.setRange(0, Math.max(0, data.size() - VISIBLE_CELLS), VISIBLE_CELLS);
    }

    @Override
    public void drawBG(int x, int y, int mouseX, int mouseY, float partialTicks) {
        super.drawBG(x, y, mouseX, mouseY, partialTicks);
        drawRect(x + 7, y + 20, x + 175, y + 115, 0xDF121820);
        drawRect(x + CELL_X, y + CELL_Y, x + 252, y + CELL_Y + VISIBLE_CELLS * CELL_HEIGHT, 0xC0121820);
    }

    @Override
    public void drawFG(int x, int y, int mouseX, int mouseY) {
        label(I18n.format("gui.estorage_controller.graph.total.percent", percent(usedBytes, totalBytes)), 12, 25, 155);
        bar(12, 36, 156, 5, usedBytes, totalBytes, 0xFF60B5E6);
        label(I18n.format("gui.estorage_controller.graph.types", number(usedTypes), number(totalTypes)), 12, 46, 155);
        bar(12, 57, 156, 5, usedTypes, totalTypes, 0xFF81C6AD);
        label(I18n.format("gui.estorage_controller.graph.energy_stored", number(energy.energyStored()), number(energy.maxEnergyStore())),
            12, 67, 155);
        bar(12, 78, 156, 5, energy.energyStored(), energy.maxEnergyStore(), 0xFFE6B761);
        label(I18n.format("gui.estorage_controller.graph.energy_usage", number(energy.energyConsumePerTick())), 12, 89, 155);
        bar(12, 100, 156, 5, energy.energyConsumePerTick(), energy.energyStored(), 0xFFE58D61);

        for (int row = 0; row < VISIBLE_CELLS; row++) {
            var cell = cellAt(row);
            if (cell == null) break;
            int rowY = CELL_Y + row * CELL_HEIGHT;
            int level = cell.level().ordinal();
            if (level > 0) texture(CELLS, CELL_X, rowY, 1, 1 + (level - 1) * 27, 67, 26);
            label(number(cell.usedBytes()) + "/" + number(cell.totalBytes()), CELL_X + 10, rowY + 4, 53);
            bar(CELL_X + 10, rowY + 16, 53, 2, cell.usedBytes(), cell.totalBytes(), 0xFF60B5E6);
            bar(CELL_X + 10, rowY + 21, 53, 2, cell.usedTypes(), cell.totalTypes(), 0xFF81C6AD);
        }
    }

    @Override
    protected void renderHoveredToolTip(int mouseX, int mouseY) {
        if (over(mouseX, mouseY, CELL_X, CELL_Y, 67, VISIBLE_CELLS * CELL_HEIGHT)) {
            var cell = cellAt((mouseY - guiTop - CELL_Y) / CELL_HEIGHT);
            if (cell != null) {
                String tier = switch (cell.level()) {
                    case A -> "L4";
                    case B -> "L6";
                    case C -> "L9";
                    case EMPTY -> "";
                };
                drawTooltipLines(ItemStack.EMPTY, mouseX, mouseY, ObjectList.of(
                    I18n.format("gui.estorage_controller.cell_info.tip.0",
                        I18n.format("gui.estorage_controller.cell_info.universal"), tier),
                    I18n.format("gui.estorage_controller.cell_info.tip.1", number(cell.usedTypes()), number(cell.totalTypes())),
                    I18n.format("gui.estorage_controller.cell_info.tip.2", number(cell.usedBytes()), number(cell.totalBytes()))));
                return;
            }
        }
        super.renderHoveredToolTip(mouseX, mouseY);
    }

    private EStorageCellData cellAt(int row) {
        int index = cells.getCurrentScroll() + row;
        return index < cellData.size() ? cellData.get(index) : null;
    }
}
