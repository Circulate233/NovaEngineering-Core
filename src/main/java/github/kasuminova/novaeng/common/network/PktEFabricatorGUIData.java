package github.kasuminova.novaeng.common.network;

import ae2.core.network.ClientboundPacket;
import github.kasuminova.novaeng.client.gui.GuiEFabricatorController;
import github.kasuminova.novaeng.common.container.data.EFabricatorData;
import github.kasuminova.novaeng.common.tile.ecotech.efabricator.EFabricatorController;
import github.kasuminova.novaeng.common.tile.ecotech.efabricator.EFabricatorWorker;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

public class PktEFabricatorGUIData extends ClientboundPacket {

    private EFabricatorData data = null;

    public PktEFabricatorGUIData(final EFabricatorController controller) {
        data = new EFabricatorData(
            controller.getLength(),
            controller.getOverclocked(),
            controller.getActiveCooling(),
            controller.getParallelism(),
            controller.getCoolantInputFluids(),
            controller.getCoolantInputCap(),
            controller.getCoolantOutputFluids(),
            controller.getCoolantOutputCap(),
            controller.getEnergyStored(),
            controller.getTotalCrafted(),
            controller.getLevel(),
            workerStatuses(controller.getWorkers())
        );
    }

    private static List<EFabricatorData.WorkerStatus> workerStatuses(final List<EFabricatorWorker> workers) {
        final List<EFabricatorData.WorkerStatus> statuses = new ObjectArrayList<>(workers.size());
        for (int index = 0; index < workers.size(); index++) {
            final EFabricatorWorker worker = workers.get(index);
            final var queue = worker.getQueue();
            final EFabricatorWorker.CraftWork peek = queue.peek();
            statuses.add(new EFabricatorData.WorkerStatus(
                peek != null ? peek.getRemainingOutput() : null, queue.size()));
        }
        return statuses;
    }

    public PktEFabricatorGUIData() {
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleClient(Minecraft minecraft) {
        EFabricatorData data = this.data;
        GuiScreen cur = minecraft.currentScreen;
        if (!(cur instanceof GuiEFabricatorController efGUI)) {
            return;
        }
        if (data == null) {
            return;
        }
        efGUI.onDataUpdate(data);
    }

    @Override
    protected void read(final ByteBuf buf) {
        data = EFabricatorData.read(buf);
    }

    @Override
    protected void write(final ByteBuf buf) {
        data.write(buf);
    }

}
