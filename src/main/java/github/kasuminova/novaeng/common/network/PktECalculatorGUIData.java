package github.kasuminova.novaeng.common.network;

import ae2.core.network.ClientboundPacket;
import github.kasuminova.novaeng.client.gui.GuiECalculatorController;
import github.kasuminova.novaeng.common.container.data.ECalculatorData;
import github.kasuminova.novaeng.common.tile.ecotech.ecalculator.ECalculatorController;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class PktECalculatorGUIData extends ClientboundPacket {

    private ECalculatorData data = null;

    public PktECalculatorGUIData() {
    }

    public PktECalculatorGUIData(final ECalculatorController controller) {
        this.data = ECalculatorData.from(controller);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleClient(Minecraft minecraft) {
        GuiScreen cur = minecraft.currentScreen;
        if (!(cur instanceof GuiECalculatorController ecGUI)) {
            return;
        }
        if (data == null) {
            return;
        }
        ecGUI.onDataUpdate(data);
    }

    @Override
    protected void read(final ByteBuf buf) {
        data = ECalculatorData.read(buf);
    }

    @Override
    protected void write(final ByteBuf buf) {
        data.write(buf);
    }

}
