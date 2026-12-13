package github.kasuminova.novaeng.client.gui;

import ae2.client.gui.StackWithBounds;
import ae2.client.gui.widgets.Scrollbar;
import github.kasuminova.novaeng.common.container.ContainerECalculatorController;
import github.kasuminova.novaeng.common.container.data.ECalculatorData;
import github.kasuminova.novaeng.common.crafttweaker.util.NovaEngUtils;
import github.kasuminova.novaeng.common.tile.ecotech.ecalculator.ECalculatorController;
import github.kasuminova.novaeng.common.util.AEStackDisplay;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

import java.awt.Rectangle;

public final class GuiECalculatorController extends GuiEco<ContainerECalculatorController> {
    private static final int CORE_X = 10;
    private static final int CORE_Y = 58;
    private static final int CORE_COLUMNS = 6;
    private static final int CORE_ROWS = 2;
    private static final int CORE_WIDTH = 38;
    private static final int CORE_HEIGHT = 36;
    private static final int JOB_X = 10;
    private static final int JOB_Y = 139;
    private static final int JOB_HEIGHT = 18;
    private static final int JOB_ROWS = 4;
    private final Scrollbar cores;
    private final Scrollbar jobs;
    private ECalculatorData data;

    public GuiECalculatorController(ECalculatorController controller, EntityPlayer player) {
        super(new ContainerECalculatorController(controller, player),
            new ResourceLocation(Tags.MOD_ID, "textures/gui/ecalculator_background.png"), 255, 221);
        cores = scroll("cores", new Rectangle(CORE_X, CORE_Y, 228, 72), 240, CORE_Y, 72);
        jobs = scroll("jobs", new Rectangle(JOB_X, JOB_Y, 228, 72), 240, JOB_Y, 72);
    }

    private static String bytes(long bytes) {
        return NovaEngUtils.formatNumber(bytes, 1) + "B";
    }

    public void onDataUpdate(ECalculatorData data) {
        this.data = data;
        int rows = (data.threadCores().size() + CORE_COLUMNS - 1) / CORE_COLUMNS;
        cores.setRange(0, Math.max(0, rows - CORE_ROWS), CORE_ROWS);
        jobs.setRange(0, Math.max(0, data.ecpuList().size() - JOB_ROWS), JOB_ROWS);
    }

    @Override
    public void drawBG(int x, int y, int mouseX, int mouseY, float partialTicks) {
        super.drawBG(x, y, mouseX, mouseY, partialTicks);
        drawRect(x + 7, y + 7, x + 248, y + 52, 0xED151F2B);
        drawRect(x + 7, y + 55, x + 248, y + 132, 0xED151F2B);
        drawRect(x + 7, y + 136, x + 248, y + 214, 0xED151F2B);
    }

    @Override
    public void drawFG(int x, int y, int mouseX, int mouseY) {
        if (data == null) return;

        label(I18n.format("gui.novaeng_core.ecalculator.memory",
            bytes(data.usedMemory()), bytes(data.totalStorage()), bytes(data.usedExtraStorage())), 11, 11, 232);
        bar(11, 24, 232, 6, data.usedMemory() + (double) data.usedExtraStorage(), data.totalStorage(), 0xFFDD795F);
        int ordinary = fractionPixels(232, data.usedMemory(), data.totalStorage());
        if (ordinary > 0) drawRect(11, 24, 11 + ordinary, 30, 0xFF53B7E8);
        label(I18n.format("gui.novaeng_core.ecalculator.performance",
                data.accelerators(), NovaEngUtils.formatDecimal(data.averageMicros()), NovaEngUtils.formatDecimal(data.idlePower())),
            11, 36, 232);

        for (int i = 0; i < CORE_COLUMNS * CORE_ROWS; i++) {
            int index = cores.getCurrentScroll() * CORE_COLUMNS + i;
            if (index >= data.threadCores().size()) break;
            var core = data.threadCores().get(index);
            int sx = CORE_X + i % CORE_COLUMNS * CORE_WIDTH;
            int sy = CORE_Y + i / CORE_COLUMNS * CORE_HEIGHT;
            drawRect(sx, sy, sx + CORE_WIDTH - 2, sy + CORE_HEIGHT - 2, 0xFF26374A);
            label(core.type().name(), sx + 2, sy + 2, 31);
            label(core.threads() + "/" + core.maxThreads(), sx + 2, sy + 11, 31);
            if (core.maxHyperThreads() > 0) {
                label("+" + core.hyperThreads() + "/" + core.maxHyperThreads(), sx + 2, sy + 20, 31);
            }
            bar(sx + 2, sy + 29, 32, 2, core.threads() + core.hyperThreads(),
                core.maxThreads() + core.maxHyperThreads(), 0xFF53B7E8);
        }

        for (int row = 0; row < JOB_ROWS; row++) {
            var job = jobAt(row);
            if (job == null) break;
            int sy = JOB_Y + row * JOB_HEIGHT;
            drawRect(JOB_X, sy, 238, sy + JOB_HEIGHT - 1, 0xFF26374A);
            stack(AEStackDisplay.toItemStack(job.crafting()), JOB_X + 1, sy);
            label(job.crafting().what().getDisplayName().getFormattedText(), JOB_X + 21, sy + 4, 95);
            label(bytes(job.usedMemory()) + "  |  " + NovaEngUtils.formatDecimal(job.averageDispatches()) + "/t  |  "
                + NovaEngUtils.formatDecimal(job.averageMicros()) + " µs/t", JOB_X + 119, sy + 4, 105);
        }
    }

    @Override
    public StackWithBounds getStackUnderMouse(double mouseX, double mouseY) {
        if (over((int) mouseX, (int) mouseY, JOB_X, JOB_Y, 18, JOB_ROWS * JOB_HEIGHT)) {
            int row = ((int) mouseY - guiTop - JOB_Y) / JOB_HEIGHT;
            var job = jobAt(row);
            if (job != null) {
                return new StackWithBounds(job.crafting(), new Rectangle(guiLeft + JOB_X + 1,
                    guiTop + JOB_Y + row * JOB_HEIGHT, 16, 16));
            }
        }
        return super.getStackUnderMouse(mouseX, mouseY);
    }

    private ECalculatorData.ECPUData jobAt(int row) {
        int index = jobs.getCurrentScroll() + row;
        return data != null && index < data.ecpuList().size() ? data.ecpuList().get(index) : null;
    }
}
