package github.kasuminova.novaeng.common.integration.theoneprobe;

import github.kasuminova.novaeng.common.crafttweaker.util.NovaEngUtils;
import github.kasuminova.novaeng.common.tile.ecotech.ecalculator.ECalculatorController;
import github.kasuminova.novaeng.common.tile.ecotech.ecalculator.ECalculatorThreadCore;
import github.kasuminova.novaeng.common.util.ColorUtils;
import github.kasuminova.novaeng.novaeng_core.Tags;
import mcjty.theoneprobe.api.ElementAlignment;
import mcjty.theoneprobe.api.IProbeHitData;
import mcjty.theoneprobe.api.IProbeInfo;
import mcjty.theoneprobe.api.IProbeInfoProvider;
import mcjty.theoneprobe.api.NumberFormat;
import mcjty.theoneprobe.api.ProbeMode;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

import java.awt.Color;

public class ECalculatorInfoProvider implements IProbeInfoProvider {

    public static final ECalculatorInfoProvider INSTANCE = new ECalculatorInfoProvider();

    public static final Color LOW_COLOR = new Color(0xCC54FF9F);
    public static final Color MID_COLOR = new Color(0xCCFFFF00);
    public static final Color FULL_COLOR = new Color(0xCCFF4500);

    private static final int CPU_USAGE_GREEN_THRESHOLD = 400;
    private static final int CPU_USAGE_YELLOW_THRESHOLD = 800;
    private static final int CPU_USAGE_RED_THRESHOLD = 1200;
    private static final int GLOBAL_CPU_USAGE_GREEN_THRESHOLD = 2000;
    private static final int GLOBAL_CPU_USAGE_YELLOW_THRESHOLD = 4000;
    private static final int GLOBAL_CPU_USAGE_RED_THRESHOLD = 6000;

    private ECalculatorInfoProvider() {
    }

    private static void processThreadCoreInfo(final IProbeInfo probeInfo, final ECalculatorThreadCore threadCore) {
        final boolean online = threadCore.getController() != null;
        IProbeInfo box = newBox(probeInfo);
        box.text("{*top.ecalculator.thread_core.status*}" +
            (online ? "{*top.ecalculator.thread_core.status.online*}" : "{*top.ecalculator.thread_core.status.offline*}")
        );
        if (!online) {
            return;
        }

        final var cpus = threadCore.getCpus();
        final int maxThreads = threadCore.getMaxThreads();
        final int maxHyperThreads = threadCore.getMaxHyperThreads();
        float percent = (float) cpus.size() / (maxThreads + maxHyperThreads);
        final int color = ColorUtils.getGradientColor(new Color[]{
            LOW_COLOR, LOW_COLOR, LOW_COLOR, MID_COLOR, MID_COLOR, FULL_COLOR, FULL_COLOR
        }, 0xCC, percent).getRGB();
        final String progressStr = String.format("%s / %s %s(+%s)%s", cpus.size(), maxThreads, TextFormatting.YELLOW, maxHyperThreads, TextFormatting.RESET);
        newBox(probeInfo).horizontal(probeInfo.defaultLayoutStyle().alignment(ElementAlignment.ALIGN_CENTER))
                         .text(TextFormatting.AQUA + "{*top.ecalculator.thread_core.threads*}")
                         .progress((int) (percent * 75), 75, probeInfo.defaultProgressStyle()
                                                                      .prefix(progressStr)
                                                                      .filledColor(color)
                                                                      .alternateFilledColor(darkenColor(color))
                                                                      .borderColor(lightenColor(color))
                                                                      .backgroundColor(0xFF000000)
                                                                      .numberFormat(NumberFormat.NONE)
                                                                      .width(75)
                         );

        if (cpus.isEmpty()) {
            return;
        }

        box = newBox(probeInfo).vertical();
        box.text("{*top.ecalculator.thread_core.crafting*}");
        for (int index = 0; index < cpus.size(); index++) {
            final var cpu = cpus.get(index);
            final var output = cpu.craftingLogic.getFinalJobOutput();
            if (output == null) {
                continue;
            }

            final IProbeInfo taskBox = newBox(box).vertical();
            IProbeInfo row = taskBox.horizontal(taskBox.defaultLayoutStyle().alignment(ElementAlignment.ALIGN_CENTER));

            final long count = output.amount();
            final ItemStack stack = output.what().wrapForDisplayOrFilter();
            row.item(stack);
            row.itemLabel(stack);
            row.text("  x " + count);

            final var logic = cpu.getECOLogic();
            final double micros = logic.getAverageMicros();
            final TextFormatting usageColor = usageColor(micros, CPU_USAGE_GREEN_THRESHOLD,
                CPU_USAGE_YELLOW_THRESHOLD, CPU_USAGE_RED_THRESHOLD);
            row = taskBox.horizontal();
            row.text("{*top.ecalculator.thread_core.avg_time_usage*}" + usageColor
                + NovaEngUtils.formatDecimal(micros) + TextFormatting.RESET + "µs/t");
            row.text("{*top.ecalculator.thread_core.avg_parallelism*}" + TextFormatting.DARK_PURPLE
                + NovaEngUtils.formatDecimal(logic.getAverageDispatches()) + "/t");
        }
    }

    private static void processControllerInfo(final IProbeInfo probeInfo, final ECalculatorController controller) {
        if (!controller.isStructureFormed() || !controller.isAssembled()) {
            return;
        }
        final long totalMemory = controller.getTotalBytes();
        final long usedMemory = controller.getUsedBytes();
        float percent = (float) usedMemory / totalMemory;
        int color = ColorUtils.getGradientColor(new Color[]{
            LOW_COLOR, LOW_COLOR, LOW_COLOR, MID_COLOR, MID_COLOR, FULL_COLOR, FULL_COLOR
        }, 0xCC, percent).getRGB();
        String progressStr = String.format("%s / %s", NovaEngUtils.formatNumber(usedMemory), NovaEngUtils.formatNumber(totalMemory));
        newBox(probeInfo).horizontal(probeInfo.defaultLayoutStyle().alignment(ElementAlignment.ALIGN_CENTER))
                         .text(TextFormatting.AQUA + "{*top.ecalculator.controller.storage*}")
                         .progress((int) (percent * 150), 150, probeInfo.defaultProgressStyle()
                                                                        .prefix(progressStr)
                                                                        .filledColor(color)
                                                                        .alternateFilledColor(darkenColor(color))
                                                                        .borderColor(lightenColor(color))
                                                                        .backgroundColor(0xFF000000)
                                                                        .numberFormat(NumberFormat.NONE)
                                                                        .width(150)
                         );

        int totalWorking = 0;
        int maxThreads = 0;
        int maxHyperThreads = 0;
        double averageDispatches = 0;
        double averageMicros = 0;
        final var cores = controller.getThreadCores();
        for (int coreIndex = 0; coreIndex < cores.size(); coreIndex++) {
            final ECalculatorThreadCore core = cores.get(coreIndex);
            final var cpus = core.getCpus();
            totalWorking += cpus.size();
            maxThreads += core.getMaxThreads();
            maxHyperThreads += core.getMaxHyperThreads();
            for (int cpuIndex = 0; cpuIndex < cpus.size(); cpuIndex++) {
                final var logic = cpus.get(cpuIndex).getECOLogic();
                averageDispatches += logic.getAverageDispatches();
                averageMicros += logic.getAverageMicros();
            }
        }
        percent = (float) totalWorking / (maxThreads + maxHyperThreads);
        color = ColorUtils.getGradientColor(new Color[]{
            LOW_COLOR, LOW_COLOR, LOW_COLOR, MID_COLOR, MID_COLOR, FULL_COLOR, FULL_COLOR
        }, 0xCC, percent).getRGB();
        progressStr = String.format("%s / %s %s(+%s)%s", totalWorking, maxThreads, TextFormatting.YELLOW, maxHyperThreads, TextFormatting.RESET);
        newBox(probeInfo).horizontal(probeInfo.defaultLayoutStyle().alignment(ElementAlignment.ALIGN_CENTER))
                         .text(TextFormatting.AQUA + "{*top.ecalculator.controller.threads*}")
                         .progress((int) (percent * 100), 100, probeInfo.defaultProgressStyle()
                                                                        .prefix(progressStr)
                                                                        .filledColor(color)
                                                                        .alternateFilledColor(darkenColor(color))
                                                                        .borderColor(lightenColor(color))
                                                                        .backgroundColor(0xFF000000)
                                                                        .numberFormat(NumberFormat.NONE)
                                                                        .width(100)
                         );

        final IProbeInfo box = newBox(probeInfo);
        final IProbeInfo leftInfo = newVertical(box);
        final IProbeInfo rightInfo = newVertical(box);

        final int parallelism = controller.getSharedParallelism();
        leftInfo.text("{*top.ecalculator.controller.parallelism*}");
        rightInfo.text(TextFormatting.DARK_PURPLE + NovaEngUtils.formatDecimal(parallelism));

        leftInfo.text("{*top.ecalculator.controller.avg_parallelism*}");
        rightInfo.text(TextFormatting.DARK_PURPLE + NovaEngUtils.formatDecimal(averageDispatches) + "/t");
        leftInfo.text("{*top.ecalculator.controller.avg_time_usage*}");
        rightInfo.text(usageColor(averageMicros, GLOBAL_CPU_USAGE_GREEN_THRESHOLD,
            GLOBAL_CPU_USAGE_YELLOW_THRESHOLD, GLOBAL_CPU_USAGE_RED_THRESHOLD)
            + NovaEngUtils.formatDecimal(averageMicros) + "µs/t");
    }

    private static TextFormatting usageColor(final double micros, final int green, final int yellow, final int red) {
        if (micros < green) return TextFormatting.GREEN;
        if (micros < yellow) return TextFormatting.YELLOW;
        if (micros < red) return TextFormatting.RED;
        return TextFormatting.DARK_RED;
    }

    private static int darkenColor(int color) {
        int a = (color >> 24) & 0xFF;
        int r = (int) (((color >> 16) & 0xFF) * 0.8);
        int g = (int) (((color >> 8) & 0xFF) * 0.8);
        int b = (int) ((color & 0xFF) * 0.8);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int lightenColor(int color) {
        int a = (color >> 24) & 0xFF;
        int r = Math.min(255, (int) (((color >> 16) & 0xFF) / 0.8));
        int g = Math.min(255, (int) (((color >> 8) & 0xFF) / 0.8));
        int b = Math.min(255, (int) ((color & 0xFF) / 0.8));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    // Utility methods to darken and lighten colors

    private static IProbeInfo newVertical(final IProbeInfo probeInfo) {
        return probeInfo.vertical(probeInfo.defaultLayoutStyle().spacing(0));
    }

    private static IProbeInfo newBox(final IProbeInfo info) {
        return info.horizontal(info.defaultLayoutStyle().borderColor(0x801E90FF));
    }

    @Override
    public String getID() {
        return Tags.MOD_ID + ':' + "ecalculator_info_provider";
    }

    @Override
    public void addProbeInfo(final ProbeMode mode, final IProbeInfo probeInfo, final EntityPlayer player, final World world, final IBlockState blockState, final IProbeHitData data) {
        final TileEntity te = world.getTileEntity(data.getPos());
        if (te instanceof final ECalculatorController controller) {
            processControllerInfo(probeInfo, controller);
        } else if (te instanceof final ECalculatorThreadCore threadCore) {
            processThreadCoreInfo(probeInfo, threadCore);
        }
    }

}
