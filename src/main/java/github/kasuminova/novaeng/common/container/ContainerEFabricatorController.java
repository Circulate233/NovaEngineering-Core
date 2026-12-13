package github.kasuminova.novaeng.common.container;

import ae2.core.network.ClientboundPacket;
import github.kasuminova.novaeng.common.tile.ecotech.efabricator.EFabricatorController;
import net.minecraft.entity.player.EntityPlayer;

public final class ContainerEFabricatorController extends ContainerEcoController<EFabricatorController> {
    public ContainerEFabricatorController(EFabricatorController owner, EntityPlayer player) {
        super(owner, player, UPDATE_INTERVAL);
        addPlayerInventorySlots(18, 119);
    }

    @Override
    protected ClientboundPacket guiData() {
        return owner.getGuiDataPacket();
    }
}
