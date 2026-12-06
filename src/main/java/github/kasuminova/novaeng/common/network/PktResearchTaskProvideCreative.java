package github.kasuminova.novaeng.common.network;

import ae2.core.network.ServerboundPacket;
import github.kasuminova.novaeng.common.container.ContainerHyperNetTerminal;
import github.kasuminova.novaeng.common.hypernet.old.ComputationCenter;
import github.kasuminova.novaeng.common.hypernet.old.Database;
import github.kasuminova.novaeng.common.hypernet.old.HyperNetTerminal;
import github.kasuminova.novaeng.common.hypernet.old.research.ResearchCognitionData;
import github.kasuminova.novaeng.common.hypernet.old.research.ResearchStation;
import github.kasuminova.novaeng.common.registry.RegistryHyperNet;
import github.kasuminova.novaeng.common.tile.TileHyperNetTerminal;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.network.ByteBufUtils;

import java.util.Collection;

public class PktResearchTaskProvideCreative extends ServerboundPacket {

    private ResearchCognitionData researchTask = null;

    public PktResearchTaskProvideCreative() {
    }

    public PktResearchTaskProvideCreative(final ResearchCognitionData researchTask) {
        this.researchTask = researchTask;
    }

    @Override
    protected void read(final ByteBuf buf) {
        NBTTagCompound tag = ByteBufUtils.readTag(buf);
        if (tag == null || !tag.hasKey("researchTask")) {
            return;
        }
        this.researchTask = RegistryHyperNet.getResearchCognitionData(tag.getString("researchTask"));
    }

    @Override
    protected void write(final ByteBuf buf) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("researchTask", this.researchTask.getResearchName());
        ByteBufUtils.writeTag(buf, tag);
    }

    @Override
    public void handleServer(EntityPlayerMP player) {
        ResearchCognitionData researchTask = this.researchTask;

        if (researchTask == null) {
            return;
        }

        Container container = player.openContainer;
        if (!(container instanceof ContainerHyperNetTerminal)) {
            return;
        }
        if (!player.isCreative() || !player.canUseCommand(2, "")) {
            return;
        }

        TileHyperNetTerminal terminal = ((ContainerHyperNetTerminal) container).getOwner();

        HyperNetTerminal nodeProxy = terminal.getNodeProxy();
        ComputationCenter center = nodeProxy.getCenter();
        if (center == null) {
            return;
        }

        Collection<Database> databases = center.getNode(Database.class);
        dependency:
        for (final ResearchCognitionData dependency : researchTask.getDependencies()) {
            for (final Database database : databases) {
                if (database.hasResearchCognition(dependency)) {
                    continue dependency;
                }
            }
            return;
        }

        Collection<ResearchStation> stations = center.getNode(ResearchStation.class);
        if (stations.isEmpty()) {
            return;
        }

        ResearchStation researchStation = stations.iterator().next();

        researchStation.provideTask(researchTask, player);
        researchStation.setCompletedPoints(researchTask.getRequiredPoints());
    }

}
