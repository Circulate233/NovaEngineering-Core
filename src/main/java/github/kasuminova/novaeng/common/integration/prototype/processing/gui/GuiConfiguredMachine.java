package github.kasuminova.novaeng.common.integration.prototype.processing.gui;

import ae2.client.Point;
import ae2.client.gui.AEBaseGui;
import ae2.client.gui.widgets.Scrollbar;
import com.circulation.prototype_eng.api.machine.ControllerInventory;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotStatus;
import com.circulation.prototype_eng.client.gui.GuiAtlas;
import com.circulation.prototype_eng.client.gui.GuiLabel;
import com.circulation.prototype_eng.container.ContainerMachine;
import com.circulation.prototype_eng.container.MachineGuiSnapshot;
import com.circulation.prototype_eng.localization.MachineGuiText;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.client.gui.GuiUtilRenderComponents;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;

import java.util.List;

public abstract class GuiConfiguredMachine<C extends ContainerConfiguredMachine> extends AEBaseGui<C> {
    protected static final int LIST_X = 27, ROW_HEIGHT = 33, ROW_WIDTH = 89;
    private static final ResourceLocation BACKGROUND = GuiAtlas.texture("gui_controller_a");
    private static final ResourceLocation PROCESS = GuiAtlas.texture("gui_controller_states");
    private static final int LIST_Y = 8, PROCESS_SCROLL_X = 120;
    private static final int INFO_X = 144, INFO_Y = 27, INFO_WIDTH = 217, INFO_ROW_HEIGHT = 13, INFO_ROWS = 10;
    private static final int INFO_SCROLL_X = 365, INFO_HEIGHT = INFO_ROW_HEIGHT * INFO_ROWS;

    private final Scrollbar processScroll;
    private final Scrollbar infoScroll = scrollbar(Scrollbar.SMALL, INFO_SCROLL_X, INFO_Y, INFO_HEIGHT, INFO_X, 7);
    private int requestedOffset;
    private ITextComponent laidOutInfo;
    private List<ITextComponent> infoLines = ObjectList.of();

    protected GuiConfiguredMachine(C container, InventoryPlayer player) {
        super(container, player);
        xSize = 384;
        ySize = 256;
        processScroll = scrollbar(Scrollbar.BIG, PROCESS_SCROLL_X, LIST_Y,
            container.processRows() * ROW_HEIGHT, LIST_X, 12);
        widgets.add("processScroll", processScroll);
        widgets.add("infoScroll", infoScroll);
    }

    private static Scrollbar scrollbar(Scrollbar.Style style, int x, int y, int height, int left, int width) {
        var scrollbar = new Scrollbar(style) {
            @Override
            public boolean onMouseWheel(Point mouse, double delta) {
                return mouse.x() >= left && mouse.x() < x + width && mouse.y() >= y && mouse.y() < y + height
                    && super.onMouseWheel(mouse, delta);
            }
        };
        scrollbar.setPosition(new Point(x, y));
        scrollbar.setHeight(height);
        scrollbar.setVisible(false);
        return scrollbar;
    }

    private static void drawRow(int x, int y) {
        GuiAtlas.draw(PROCESS, x + LIST_X, y, 0, 0, ROW_WIDTH, ROW_HEIGHT, 256, 256);
    }

    protected final int settingY(int row) {
        return LIST_Y + (container.processRows() + row) * ROW_HEIGHT;
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        int overflow = Math.max(0, container.snapshot.totalSlots() - container.processRows());
        processScroll.setRange(0, overflow, 1);
        processScroll.setVisible(overflow > 0);
        int offset = processScroll.getCurrentScroll();
        if (offset != requestedOffset) {
            container.requestView(offset);
            requestedOffset = offset;
        }
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();
        var info = container.info;
        if (info != laidOutInfo) {
            infoLines = info.getSiblings().isEmpty() ? ObjectList.of()
                : GuiUtilRenderComponents.splitText(info, INFO_WIDTH, fontRenderer, true, true);
            laidOutInfo = info;
        }
        var snapshot = container.snapshot;
        int standard = 1 + (snapshot.formed() || snapshot.details().mismatchPosition() != null ? 1 : 0)
            + (snapshot.active() ? 2 : 0);
        int overflow = Math.max(0, standard + infoLines.size() - INFO_ROWS);
        infoScroll.setRange(0, overflow, 1);
        infoScroll.setVisible(overflow > 0);
    }

    @Override
    public void drawBG(int x, int y, int mouseX, int mouseY, float partialTicks) {
        GuiAtlas.draw(BACKGROUND, x + 19, y, 19, 0, 365, 256, 384, 256);
        GuiAtlas.draw(BACKGROUND, x, y, 0, 0, 19, 22, 384, 256);
        GuiAtlas.state(x, y, 233, 182, 21, 22);
        drawRect(x + 140, y + 9, x + 376, y + 165, 0x4c424242);
        if (infoScroll.isVisible())
            drawRect(x + INFO_SCROLL_X, y + INFO_Y, x + INFO_SCROLL_X + 7, y + INFO_Y + INFO_HEIGHT, 0x3f000000);
        var entries = container.snapshot.entries();
        for (int row = 0; row < entries.size(); row++) {
            int top = y + LIST_Y + row * ROW_HEIGHT;
            drawRow(x, top);
            int filled = entries.get(row).percent() * ROW_WIDTH / 100;
            if (filled > 0) GuiAtlas.draw(PROCESS, x + LIST_X, top, 0, 34, filled, ROW_HEIGHT, 256, 256);
        }
        int settings = MachineGuiSnapshot.MAX_ROWS - container.processRows();
        for (int row = 0; row < settings; row++) drawRow(x, y + settingY(row));
    }

    @Override
    @SuppressWarnings("DataFlowIssue") // The container sets the title before opening the GUI.
    public void drawFG(int x, int y, int mouseX, int mouseY) {
        GuiLabel.draw(fontRenderer, container.getGuiTitle().getFormattedText(), INFO_X, 13, 228, 10, 0xffffff, true);
        drawInfo();
        var snapshot = container.snapshot;
        var entries = snapshot.entries();
        for (int row = 0; row < entries.size(); row++) {
            var entry = entries.get(row);
            int top = LIST_Y + row * ROW_HEIGHT;
            boolean idle = entry.recipe().isEmpty();
            boolean error = entry.status() == WorkSlotStatus.BLOCKED || entry.status() == WorkSlotStatus.FAILED;
            String label = I18n.format(entry.name());
            fontRenderer.drawString(fontRenderer.trimStringToWidth(label, idle ? 81 : 51), LIST_X + 4, top + 4, 0xffffff);
            if (!idle) {
                String progress = entry.percent() + "%";
                fontRenderer.drawString(progress, LIST_X + 85 - fontRenderer.getStringWidth(progress), top + 4,
                    error ? 0xff5555 : 0x55ff55);
            }
            String status = MachineGuiText.reason(entry);
            fontRenderer.drawString(fontRenderer.trimStringToWidth(status, 81), LIST_X + 4, top + 16,
                error ? 0xff5555 : idle ? 0xaaaaaa : 0xffffff);
        }
        GlStateManager.disableDepth();
        for (int slot = 0; slot < ControllerInventory.CAPACITY; slot++) {
            if (container.showsControllerSlot(slot)) continue;
            int left = ContainerMachine.inventoryX(slot);
            int top = ContainerMachine.inventoryY(slot);
            drawRect(left, top, left + 16, top + 16, 0xa0ffffff);
        }
        GlStateManager.enableDepth();
    }

    private void drawInfo() {
        var snapshot = container.snapshot;
        var details = snapshot.details();
        int row = -infoScroll.getCurrentScroll();
        drawInfoLine(row++, MachineGuiText.Structure.getLocal(
                (snapshot.formed() ? MachineGuiText.Formed : MachineGuiText.NotFormed).getLocal()),
            snapshot.formed() ? 0x55ff55 : 0xff5555);
        var mismatch = details.mismatchPosition();
        if (!snapshot.formed() && mismatch != null)
            drawInfoLine(row++, MachineGuiText.StructureMismatch.getLocal(mismatch.getX(), mismatch.getY(), mismatch.getZ()), 0xff5555);
        if (snapshot.formed()) drawInfoLine(row++, MachineGuiText.Status.getLocal(
            (snapshot.active() ? MachineGuiText.status(snapshot.overallStatus()) : MachineGuiText.Inactive).getLocal()), 0xe0e0e0);
        if (snapshot.active()) {
            drawInfoLine(row++, details.crossRecipe() ? MachineGuiText.Recipes.getLocal(details.running())
                : MachineGuiText.Threads.getLocal(details.running(), details.threadLimit()), 0xe0e0e0);
            drawInfoLine(row++, MachineGuiText.Parallelism.getLocal(details.usedParallelism(), details.parallelismLimit()), 0xe0e0e0);
        }
        for (var line : infoLines) drawInfoLine(row++, line.getFormattedText(), 0xe0e0e0);
    }

    private void drawInfoLine(int row, String text, int color) {
        if (row >= 0 && row < INFO_ROWS)
            GuiLabel.draw(fontRenderer, text, INFO_X, INFO_Y + row * INFO_ROW_HEIGHT, INFO_WIDTH, 10, color, false);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);
        var entries = container.snapshot.entries();
        if (!isPointInRegion(LIST_X, LIST_Y, ROW_WIDTH, ROW_HEIGHT * entries.size(), mouseX, mouseY)) return;
        var entry = entries.get((mouseY - guiTop - LIST_Y) / ROW_HEIGHT);
        var tooltip = new ObjectArrayList<String>(3);
        String status = MachineGuiText.reason(entry);
        if (fontRenderer.getStringWidth(status) > 81) tooltip.add(status);
        if (!entry.recipe().isEmpty()) tooltip.add(entry.recipe());
        if (entry.parallelism() > 0) tooltip.add(MachineGuiText.RecipeParallelism.getLocal(entry.parallelism()));
        if (!tooltip.isEmpty()) drawHoveringText(tooltip, mouseX, mouseY);
    }
}
