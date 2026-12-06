package github.kasuminova.novaeng.common.network;

import ae2.core.network.ClientboundPacket;
import github.kasuminova.novaeng.common.hypernet.old.ComputationCenter;
import github.kasuminova.novaeng.common.hypernet.old.ComputationCenterCache;
import github.kasuminova.novaeng.common.registry.RegistryHyperNet;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class PktHyperNetStatus extends ClientboundPacket {
    private NBTTagCompound statusTag = null;
    private ComputationCenter center = null;

    public PktHyperNetStatus() {
    }

    public PktHyperNetStatus(ComputationCenter center) {
        this.center = center;
    }

    @Override
    protected void read(final ByteBuf buf) {
        this.statusTag = ByteBufUtils.readTag(buf);
    }

    @Override
    protected void write(final ByteBuf buf) {
        NBTTagCompound statusTag = new NBTTagCompound();

        statusTag.setString("centerType", center.getType().getTypeName());
        statusTag.setInteger("totalConnected", center.getConnectedMachineryCount());
        statusTag.setDouble("computationPointGeneration", center.getComputationPointGeneration());
        statusTag.setDouble("budgetComputationPoint", center.getBudgetComputationPoint());
        statusTag.setDouble("availableComputationPoint", center.getAvailableComputationPoint());
        statusTag.setDouble("computationPointConsumption", center.getComputationPointConsumption());

        ByteBufUtils.writeTag(buf, statusTag);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleClient(Minecraft minecraft) {
        NBTTagCompound statusTag = this.statusTag;
        if (statusTag == null) {
            return;
        }

        if (!statusTag.hasKey("centerType")
            || !statusTag.hasKey("totalConnected")
            || !statusTag.hasKey("computationPointGeneration")
            || !statusTag.hasKey("budgetComputationPoint")
            || !statusTag.hasKey("availableComputationPoint")
            || !statusTag.hasKey("computationPointConsumption")) {
            return;
        }

        ComputationCenterCache.setType(RegistryHyperNet.getComputationCenterType(statusTag.getString("centerType")));
        ComputationCenterCache.setTotalConnected(statusTag.getInteger("totalConnected"));
        ComputationCenterCache.setComputationPointGeneration(statusTag.getDouble("computationPointGeneration"));
        ComputationCenterCache.setBudgetComputationPoint(statusTag.getDouble("budgetComputationPoint"));
        ComputationCenterCache.setAvailableComputationPoint(statusTag.getDouble("availableComputationPoint"));
        ComputationCenterCache.setComputationPointConsumption(statusTag.getDouble("computationPointConsumption"));
    }

}
