package github.kasuminova.novaeng.common.container;

import ae2.container.AEBaseContainer;
import github.kasuminova.novaeng.common.tile.ecotech.efabricator.EFabricatorController;
import lombok.Getter;
import net.minecraft.entity.player.EntityPlayer;

public final class ContainerEFabricatorPatternSearch extends AEBaseContainer {

    @Getter
    private final EFabricatorController owner;

    public ContainerEFabricatorPatternSearch(EFabricatorController owner, EntityPlayer player) {
        super(player.inventory, owner);
        this.owner = owner;
        addPlayerInventorySlots(18, 130);
    }
}
