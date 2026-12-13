package github.kasuminova.novaeng.common.container;

import ae2.core.network.ClientboundPacket;
import github.kasuminova.novaeng.common.tile.ecotech.ecalculator.ECalculatorController;
import net.minecraft.entity.player.EntityPlayer;

public final class ContainerECalculatorController extends ContainerEcoController<ECalculatorController> {
    public ContainerECalculatorController(ECalculatorController owner, EntityPlayer player) {
        super(owner, player, UPDATE_INTERVAL);
    }

    @Override
    protected ClientboundPacket guiData() {
        return owner.getGuiDataPacket();
    }
}
