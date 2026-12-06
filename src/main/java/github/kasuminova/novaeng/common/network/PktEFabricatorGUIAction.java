package github.kasuminova.novaeng.common.network;

import ae2.core.network.ServerboundPacket;
import github.kasuminova.novaeng.common.CommonProxy;
import github.kasuminova.novaeng.common.container.ContainerEFabricatorController;
import github.kasuminova.novaeng.common.container.ContainerEFabricatorPatternSearch;
import github.kasuminova.novaeng.common.container.data.EFabricatorPatternData;
import github.kasuminova.novaeng.common.tile.ecotech.efabricator.EFabricatorController;
import github.kasuminova.novaeng.novaeng_core.Tags;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;

public class PktEFabricatorGUIAction extends ServerboundPacket {

    private Action action = null;

    public PktEFabricatorGUIAction() {
    }

    public PktEFabricatorGUIAction(final Action action) {
        this.action = action;
    }

    @Override
    protected void read(final ByteBuf buf) {
        this.action = Action.VALUES[buf.readByte()];
    }

    @Override
    protected void write(final ByteBuf buf) {
        buf.writeByte(this.action.ordinal());
    }

    @Override
    public void handleServer(EntityPlayerMP player) {
        if (action == Action.SWITCH_GUI) {
            if (player.openContainer instanceof ContainerEFabricatorController efGUI) {
                final EFabricatorController owner = efGUI.getOwner();
                final BlockPos pos = owner.getPos();
                player.openGui(Tags.MOD_ID, CommonProxy.GuiType.EFABRICATOR_PATTERN_SEARCH.ordinal(), owner.getWorld(), pos.getX(), pos.getY(), pos.getZ());
                if (player.openContainer instanceof ContainerEFabricatorPatternSearch efPatternSearch) {
                    NovaNetwork.sendToClient(player, new PktEFabricatorPatternSearchGUIUpdate(
                        PktEFabricatorPatternSearchGUIUpdate.UpdateType.FULL,
                        EFabricatorPatternData.ofFull(efPatternSearch.getOwner())
                    ));
                }
                return;
            }

            if (player.openContainer instanceof ContainerEFabricatorPatternSearch efPatternSearch) {
                EFabricatorController owner = efPatternSearch.getOwner();
                BlockPos pos = owner.getPos();
                player.openGui(Tags.MOD_ID, CommonProxy.GuiType.EFABRICATOR_CONTROLLER.ordinal(), owner.getWorld(), pos.getX(), pos.getY(), pos.getZ());
                return;
            }
            return;
        }

        if (!(player.openContainer instanceof ContainerEFabricatorController efGUI)) {
            return;
        }

        EFabricatorController owner = efGUI.getOwner();
        switch (action) {
            case ENABLE_OVERCLOCKING -> owner.setOverclocked(true);
            case DISABLE_OVERCLOCKING -> owner.setOverclocked(false);
            case ENABLE_ACTIVE_COOLANT -> owner.setActiveCooling(true);
            case DISABLE_ACTIVE_COOLANT -> owner.setActiveCooling(false);
        }
    }

    public enum Action {
        ENABLE_OVERCLOCKING,
        DISABLE_OVERCLOCKING,

        ENABLE_ACTIVE_COOLANT,
        DISABLE_ACTIVE_COOLANT,

        SWITCH_GUI;

        public static final Action[] VALUES = values();
    }

}
