package github.kasuminova.novaeng.common.container;

import ae2.container.AEBaseContainer;
import ae2.core.network.ClientboundPacket;
import github.kasuminova.novaeng.common.network.NovaNetwork;
import github.kasuminova.novaeng.common.tile.ecotech.EPartController;
import lombok.Getter;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;

public abstract class ContainerEcoController<T extends EPartController<?>> extends AEBaseContainer {
    public static final int UPDATE_INTERVAL = 10;

    @Getter
    protected final T owner;
    private final int interval;
    private int nextUpdate;

    protected ContainerEcoController(T owner, EntityPlayer player, int interval) {
        super(player.inventory, owner);
        this.owner = owner;
        this.interval = interval;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (!(getPlayer() instanceof EntityPlayerMP player) || player.openContainer != this) return;
        if (player.ticksExisted < nextUpdate) return;
        nextUpdate = player.ticksExisted + interval;
        NovaNetwork.sendToClient(player, guiData());
    }

    protected abstract ClientboundPacket guiData();
}
