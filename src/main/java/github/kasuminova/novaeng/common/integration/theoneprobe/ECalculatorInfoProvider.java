package github.kasuminova.novaeng.common.integration.theoneprobe;

import ae2.me.cluster.implementations.CraftingCPUCluster;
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
        for (final CraftingCPUCluster cpu : cpus) {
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
        for (ECalculatorThreadCore core : controller.getThreadCores()) {
            totalWorking += core.getCpus().size();
            maxThreads += core.getMaxThreads();
            maxHyperThreads += core.getMaxHyperThreads();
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
