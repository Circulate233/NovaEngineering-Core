package github.kasuminova.novaeng.common.network;

import ae2.core.network.ClientboundPacket;
import github.kasuminova.novaeng.client.gui.GuiEStorageController;
import github.kasuminova.novaeng.common.block.ecotech.estorage.prop.DriveStorageLevel;
import github.kasuminova.novaeng.common.container.data.EStorageCellData;
import github.kasuminova.novaeng.common.container.data.EStorageEnergyData;
import github.kasuminova.novaeng.common.item.estorage.EStorageCell;
import github.kasuminova.novaeng.common.tile.ecotech.estorage.EStorageCellDrive;
import github.kasuminova.novaeng.common.tile.ecotech.estorage.EStorageController;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

public class PktEStorageGUIData extends ClientboundPacket {

    protected final List<EStorageCellData> dataList = new ObjectArrayList<>();
    protected EStorageEnergyData energyData = null;

    public PktEStorageGUIData() {
    }

    public PktEStorageGUIData(final EStorageController controller) {
        List<EStorageCellDrive> drives = controller.getCellDrives();
        for (EStorageCellDrive drive : drives) {
            if (!(drive.getDriveInv().peekStackInSlot(0).getItem() instanceof EStorageCell cell)
                || !drive.isCellSupported(cell.getLevel())) continue;
            EStorageCellData data = EStorageCellData.from(drive);
            if (data != null) dataList.add(data);
        }
        energyData = new EStorageEnergyData(controller.getEnergyStored(), controller.getMaxEnergyStore(), controller.getEnergyConsumePerTick());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleClient(Minecraft minecraft) {
        GuiScreen cur = minecraft.currentScreen;
        if (!(cur instanceof GuiEStorageController controllerGUI)) {
            return;
        }
        dataList.sort((o1, o2) -> {
            int byteResult = Long.compare(o2.usedBytes(), o1.usedBytes());
            if (byteResult != 0) return byteResult;
            int typeResult = Long.compare(o2.usedTypes(), o1.usedTypes());
            if (typeResult != 0) return typeResult;
            return Integer.compare(o2.level().ordinal(), o1.level().ordinal());
        });

        controllerGUI.setCellDataList(dataList);
        controllerGUI.setEnergyData(energyData);
        controllerGUI.onDataReceived();
    }

    @Override
    protected void read(final ByteBuf buf) {
        int size = buf.readInt();
        for (int i = 0; i < size; i++) {
            DriveStorageLevel level = DriveStorageLevel.byOrdinal(buf.readUnsignedByte());
            dataList.add(new EStorageCellData(level, buf.readLong(), buf.readLong(), buf.readLong(), buf.readLong()));
        }
        energyData = new EStorageEnergyData(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    @Override
    protected void write(final ByteBuf buf) {
        buf.writeInt(dataList.size());
        dataList.forEach(data -> {
            buf.writeByte(data.level().ordinal());
            buf.writeLong(data.usedTypes());
            buf.writeLong(data.totalTypes());
            buf.writeLong(data.usedBytes());
            buf.writeLong(data.totalBytes());
        });
        buf.writeDouble(energyData.energyStored());
        buf.writeDouble(energyData.maxEnergyStore());
        buf.writeDouble(energyData.energyConsumePerTick());
    }

}
