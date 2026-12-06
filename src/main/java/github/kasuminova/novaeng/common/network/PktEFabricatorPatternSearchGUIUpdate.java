package github.kasuminova.novaeng.common.network;

import ae2.core.network.ClientboundPacket;
import github.kasuminova.novaeng.client.gui.GuiEFabricatorPatternSearch;
import github.kasuminova.novaeng.common.container.data.EFabricatorPatternData;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class PktEFabricatorPatternSearchGUIUpdate extends ClientboundPacket {

    private UpdateType type = null;
    private EFabricatorPatternData data = null;

    public PktEFabricatorPatternSearchGUIUpdate() {
    }

    public PktEFabricatorPatternSearchGUIUpdate(final UpdateType type, final EFabricatorPatternData data) {
        this.type = type;
        this.data = data;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleClient(Minecraft minecraft) {
        GuiScreen cur = minecraft.currentScreen;
        if (!(cur instanceof GuiEFabricatorPatternSearch efGUI)) {
            return;
        }
        if (data == null) {
            return;
        }
        efGUI.onDataUpdate(data, this.type == UpdateType.FULL);
    }

    @Override
    protected void read(final ByteBuf buf) {
        this.type = (buf.readByte() & 1) == 0 ? UpdateType.SINGLE : UpdateType.FULL;
        this.data = EFabricatorPatternData.readFrom(buf);
    }

    @Override
    protected void write(final ByteBuf buf) {
        buf.writeByte(this.type.ordinal());
        this.data.writeTo(buf);
    }


    public enum UpdateType {
        SINGLE,
        FULL
    }

}
