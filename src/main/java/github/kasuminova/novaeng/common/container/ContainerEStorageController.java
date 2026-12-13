package github.kasuminova.novaeng.common.container;

import ae2.core.network.ClientboundPacket;
import github.kasuminova.novaeng.common.network.PktEStorageGUIData;
import github.kasuminova.novaeng.common.tile.ecotech.estorage.EStorageController;
import net.minecraft.entity.player.EntityPlayer;

public final class ContainerEStorageController extends ContainerEcoController<EStorageController> {
    public ContainerEStorageController(EStorageController owner, EntityPlayer player) {
        super(owner, player, 20);
        addPlayerInventorySlots(8, 125);
    }

    @Override
    protected ClientboundPacket guiData() {
        return new PktEStorageGUIData(owner);
    }
}
