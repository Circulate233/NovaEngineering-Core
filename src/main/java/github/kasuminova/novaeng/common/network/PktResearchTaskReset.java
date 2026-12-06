package github.kasuminova.novaeng.common.network;

import ae2.core.network.ServerboundPacket;
import github.kasuminova.novaeng.common.container.ContainerHyperNetTerminal;
import github.kasuminova.novaeng.common.hypernet.old.research.ResearchStation;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

public final class PktResearchTaskReset extends ServerboundPacket {

    @Override
    protected void read(final ByteBuf buf) {
    }

    @Override
    protected void write(final ByteBuf buf) {
    }

    @Override
    public void handleServer(EntityPlayerMP player) {
        if (!(player.openContainer instanceof ContainerHyperNetTerminal container)) {
            return;
        }
        final var center = container.getOwner().getNodeProxy().getCenter();
        if (center == null) {
            return;
        }
        for (final ResearchStation station : center.getNode(ResearchStation.class)) {
            station.provideTask(null, null);
        }
    }
}
