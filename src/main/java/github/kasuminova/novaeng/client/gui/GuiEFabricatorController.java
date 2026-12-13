package github.kasuminova.novaeng.client.gui;

import ae2.client.Point;
import ae2.client.gui.StackWithBounds;
import ae2.client.gui.widgets.TooltipButton;
import github.kasuminova.novaeng.common.container.ContainerEFabricatorController;
import github.kasuminova.novaeng.common.container.data.EFabricatorData;
import github.kasuminova.novaeng.common.crafttweaker.util.NovaEngUtils;
import github.kasuminova.novaeng.common.network.NovaNetwork;
import github.kasuminova.novaeng.common.network.PktEFabricatorGUIAction;
import github.kasuminova.novaeng.common.network.PktEFabricatorGUIAction.Action;
import github.kasuminova.novaeng.common.tile.ecotech.efabricator.EFabricatorController;
import github.kasuminova.novaeng.common.tile.ecotech.efabricator.EFabricatorWorker;
import github.kasuminova.novaeng.common.util.AEStackDisplay;
import github.kasuminova.novaeng.common.util.MachineCoolants;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.doubles.DoubleArrayFIFOQueue;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;

import java.awt.Rectangle;
import java.util.List;

public final class GuiEFabricatorController extends GuiEFabricator<ContainerEFabricatorController> {
    private static final ResourceLocation ELEMENTS = new ResourceLocation(Tags.MOD_ID, "textures/gui/efabricator_elements.png");
    private static final int COLUMNS = 12;
    private static final int WORKER_X = 8;
    private static final int WORKER_Y = 35;
    private static final int CELL = 19;
    private final TooltipButton overclock;
    private final TooltipButton cooling;
    private final DoubleArrayFIFOQueue throughput = new DoubleArrayFIFOQueue(10);
    private EFabricatorData data;
    private double throughputTotal;

    public GuiEFabricatorController(EFabricatorController controller, EntityPlayer player) {
        super(new ContainerEFabricatorController(controller, player), "efabricator_dark", false);
        overclock = new TooltipButton(0, 0, 70, 18,
            text("gui.novaeng_core.efabricator.overclock"),
            () -> ObjectLists.singleton(text(data != null && data.overclocked()
                ? "gui.efabricator.overclocked.disable.tip" : "gui.efabricator.overclocked.enable.tip")),
            () -> sendToggle(true));
        cooling = new TooltipButton(0, 0, 70, 18,
            text("gui.novaeng_core.efabricator.cooling"), this::coolingTip, () -> sendToggle(false));
        overclock.enabled = cooling.enabled = false;
        widgets.add("overclock", overclock, new Point(8, 77));
        widgets.add("cooling", cooling, new Point(82, 77));
    }

    private static void tank(int x, int amount, int capacity, int color) {
        drawRect(x, 154, x + 22, 190, 0xFF101822);
        int fill = fractionPixels(34, amount, capacity);
        if (fill > 0) drawRect(x + 1, 189 - fill, x + 21, 189, color);
    }

    private static ITextComponent text(String key) {
        return new TextComponentTranslation(key);
    }

    public void onDataUpdate(EFabricatorData data) {
        if (throughput.size() == 10) throughputTotal -= throughput.dequeueDouble();
        double rate = this.data == null ? 0
            : Math.max(0, data.totalCrafted() - this.data.totalCrafted()) / (double) ContainerEFabricatorController.UPDATE_INTERVAL;
        throughput.enqueue(rate);
        throughputTotal += rate;
        this.data = data;
        overclock.enabled = cooling.enabled = true;
        overclock.setForceHighlighted(data.overclocked());
        cooling.setForceHighlighted(data.activeCooling());
    }

    @Override
    public void drawFG(int x, int y, int mouseX, int mouseY) {
        for (int col = 0; col < COLUMNS; col++) {
            int sx = WORKER_X + col * CELL;
            var worker = workerAt(col);
            int procU = worker == null ? 58 : 1 + data.level().ordinal() * 19;
            int procV = worker == null ? 126 : 145;
            texture(ELEMENTS, sx, WORKER_Y - CELL, procU, procV, 18, 18);
            texture(ELEMENTS, sx, WORKER_Y + CELL, procU, procV, 18, 18);
            int workerU = worker == null ? 58 : worker.crafting() == null ? 39 : 20;
            texture(ELEMENTS, sx, WORKER_Y, workerU, 126, 18, 18);
            if (worker != null) {
                stack(AEStackDisplay.toItemStack(worker.crafting()), sx + 1, WORKER_Y);
                bar(sx + 2, WORKER_Y + 15, 14, 2, worker.queueLength(), queueDepth(), 0xFF69BFEA);
            }
        }
        if (data == null) return;
        double rate = throughputTotal / throughput.size();
        String total = NovaEngUtils.formatDecimal(data.totalCrafted());
        label(rate > 0 ? I18n.format("gui.efabricator.total_crafted.update", total,
            rate <= .1 ? "<0.1" : NovaEngUtils.formatDouble(rate, 1))
            : I18n.format("gui.efabricator.total_crafted", total), 7, 4, 149);
        int queued = 0;
        for (var worker : data.workers()) queued += worker.queueLength();
        int maxQueue = data.length() * queueDepth();
        label(I18n.format("gui.efabricator.crafting_progress.1", queued, maxQueue), 157, 79, 75);
        bar(157, 90, 77, 4, queued, maxQueue, 0xFF59ACDA);
        label(I18n.format("gui.efabricator.total_parallelism", data.maxParallelism()), 8, 100, 142);
        label(I18n.format("gui.efabricator.total_parallelism.limit", maxQueue), 153, 100, 80);
        bar(8, 110, 225, 3, maxQueue, data.maxParallelism(), 0xFF81C6AD);
        drawRect(182, 117, 235, 194, 0xEA17212D);
        int energyUsage = EFabricatorWorker.ENERGY_USAGE * maxQueue;
        if (data.overclocked() && !data.activeCooling())
            energyUsage = data.level().applyOverclockEnergyUsage(energyUsage);
        label(I18n.format("gui.efabricator.max_energy_usage", NovaEngUtils.formatNumber(energyUsage, 1)), 185, 121, 47);
        bar(185, 132, 47, 5, data.energyStored(), (long) EFabricatorWorker.MAX_ENERGY_CACHE * data.length(), 0xFFE4AB65);
        label(I18n.format("gui.efabricator.active_cooling", I18n.format(data.activeCooling()
            ? "gui.efabricator.active_cooling.on" : "gui.efabricator.active_cooling.off")), 185, 141, 47);
        tank(185, data.coolant(), data.maxCoolant(), 0xFF5FAFE9);
        tank(210, data.hotCoolant(), data.maxHotCoolant(), 0xFFE89454);
    }

    @Override
    protected void renderHoveredToolTip(int mouseX, int mouseY) {
        int column = hoveredWorker(mouseX, mouseY);
        var worker = workerAt(column);
        if (worker != null) {
            ItemStack item = AEStackDisplay.toItemStack(worker.crafting());
            var lines = new ObjectArrayList<String>();
            if (!item.isEmpty()) lines.addAll(getItemToolTip(item));
            lines.add(I18n.format("gui.efabricator.queue.status", worker.queueLength(), queueDepth()));
            if (item.isEmpty()) drawTooltipLines(item, mouseX, mouseY, lines);
            else drawItemTooltipWithImages(mouseX, mouseY, item, lines);
            return;
        }
        if (data != null && over(mouseX, mouseY, 185, 154, 47, 36)) {
            boolean hot = mouseX - guiLeft >= 210;
            drawTooltipLines(ItemStack.EMPTY, mouseX, mouseY, ObjectLists.singleton(
                (hot ? data.hotCoolant() : data.coolant()) + " / " + (hot ? data.maxHotCoolant() : data.maxCoolant()) + " mB"));
            return;
        }
        if (data != null && over(mouseX, mouseY, 8, 99, 225, 15)) {
            int total = data.maxParallelism();
            int overflow = Math.max(0, total - data.length() * queueDepth());
            drawTooltipLines(ItemStack.EMPTY, mouseX, mouseY, ObjectLists.singleton(
                I18n.format("gui.efabricator.total_parallelism.overflow", overflow,
                    overflow > 0 ? (long) overflow * 100 / total : 0)));
            return;
        }
        super.renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    public StackWithBounds getStackUnderMouse(double mouseX, double mouseY) {
        int column = hoveredWorker((int) mouseX, (int) mouseY);
        var worker = workerAt(column);
        if (worker != null && worker.crafting() != null) {
            return new StackWithBounds(worker.crafting(), new Rectangle(guiLeft + WORKER_X + column * CELL + 1,
                guiTop + WORKER_Y, 16, 16));
        }
        return super.getStackUnderMouse(mouseX, mouseY);
    }

    private int hoveredWorker(int mouseX, int mouseY) {
        return over(mouseX, mouseY, WORKER_X, WORKER_Y, CELL * COLUMNS, 18) ? (mouseX - guiLeft - WORKER_X) / CELL : -1;
    }

    private EFabricatorData.WorkerStatus workerAt(int index) {
        return data != null && index >= 0 && index < data.workers().size() ? data.workers().get(index) : null;
    }

    private int queueDepth() {
        int depth = EFabricatorWorker.MAX_QUEUE_DEPTH;
        return data.overclocked() ? data.level().applyOverclockQueueDepth(depth) : depth;
    }

    private void sendToggle(boolean isOverclock) {
        if (data == null) return;
        Action action;
        if (isOverclock) action = data.overclocked() ? Action.DISABLE_OVERCLOCKING : Action.ENABLE_OVERCLOCKING;
        else action = data.activeCooling() ? Action.DISABLE_ACTIVE_COOLANT : Action.ENABLE_ACTIVE_COOLANT;
        NovaNetwork.sendToServer(new PktEFabricatorGUIAction(action));
    }

    private List<ITextComponent> coolingTip() {
        if (data != null && data.activeCooling()) {
            return ObjectLists.singleton(text("gui.efabricator.active_cooling.disable.tip"));
        }
        var lines = new ObjectArrayList<ITextComponent>();
        lines.add(text("gui.efabricator.active_cooling.enable.tip.0"));
        lines.add(text("gui.efabricator.active_cooling.enable.tip.1"));
        for (var coolant : MachineCoolants.INSTANCE.getCoolants()) {
            var input = coolant.input();
            var output = coolant.output();
            String name = input.getFluid().getLocalizedName(input);
            lines.add(output == null
                ? new TextComponentTranslation("gui.efabricator.active_cooling.enable.tip.1.coolant.no_output", name, input.amount, coolant.coolantUnit())
                : new TextComponentTranslation("gui.efabricator.active_cooling.enable.tip.1.coolant", name, input.amount,
                output.getFluid().getLocalizedName(output), output.amount, coolant.coolantUnit()));
        }
        for (int i = 2; i <= 6; i++) lines.add(text("gui.efabricator.active_cooling.enable.tip." + i));
        return lines;
    }
}
