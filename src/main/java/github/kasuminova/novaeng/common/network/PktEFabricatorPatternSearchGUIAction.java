package github.kasuminova.novaeng.common.network;

import ae2.core.network.ServerboundPacket;
import ae2.util.inv.AppEngInternalInventory;
import github.kasuminova.novaeng.common.container.ContainerEFabricatorPatternSearch;
import github.kasuminova.novaeng.common.tile.ecotech.efabricator.EFabricatorController;
import github.kasuminova.novaeng.common.tile.ecotech.efabricator.EFabricatorPatternBus;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public class PktEFabricatorPatternSearchGUIAction extends ServerboundPacket {

    private Action action = null;
    private BlockPos pos = null;
    private int slot;

    public PktEFabricatorPatternSearchGUIAction() {
    }

    public PktEFabricatorPatternSearchGUIAction(final Action action) {
        this.action = action;
    }

    public PktEFabricatorPatternSearchGUIAction(final Action action, final BlockPos pos, final int slot) {
        this.action = action;
        this.pos = pos;
        this.slot = slot;
    }

    @Override
    protected void read(final ByteBuf buf) {
        this.action = Action.VALUES[buf.readByte()];
        if (this.action == Action.PICKUP_PATTERN) {
            this.pos = BlockPos.fromLong(buf.readLong());
            this.slot = buf.readByte();
        }
    }

    @Override
    protected void write(final ByteBuf buf) {
        buf.writeByte(this.action.ordinal());
        if (this.action == Action.PICKUP_PATTERN) {
            buf.writeLong(this.pos.toLong());
            buf.writeByte(this.slot);
        }
    }

    @Override
    public void handleServer(EntityPlayerMP player) {
        if (!(player.openContainer instanceof ContainerEFabricatorPatternSearch efGUIContainer)) {
            return;
        }

        final EFabricatorController owner = efGUIContainer.getOwner();
        if (this.action == Action.PUT_PATTERN) {
            final ItemStack stackInMouse = player.inventory.getItemStack();
            if (stackInMouse.isEmpty()) {
                return;
            }

            var channel = owner.getChannel();
            ItemStack single = stackInMouse.copy();
            single.setCount(1);
            if (channel != null && channel.getTerminalPatternInventory().addItems(single).isEmpty()) {
                stackInMouse.shrink(1);
                if (stackInMouse.isEmpty()) {
                    player.inventory.setItemStack(ItemStack.EMPTY);
                    NovaNetwork.sendToClient(player, new PktMouseItemUpdate(ItemStack.EMPTY));
                } else {
                    NovaNetwork.sendToClient(player, new PktMouseItemUpdate(stackInMouse));
                }
            }

            return;
        }

        final List<EFabricatorPatternBus> patternBuses = owner.getPatternBuses();
        for (final EFabricatorPatternBus patternBus : patternBuses) {
            final BlockPos pos = this.pos;
            if (!patternBus.getPos().equals(pos)) {
                continue;
            }

            final AppEngInternalInventory patterns = patternBus.getPatterns();
            final int slot = this.slot;
            if (slot < 0 || slot >= patterns.size()) return;
            final ItemStack stackInSlot = patterns.getStackInSlot(slot);

            if (!stackInSlot.isEmpty() && player.inventory.getItemStack().isEmpty()) {
                ItemStack newItemStack = patterns.extractItem(slot, stackInSlot.getCount(), false);
                player.inventory.setItemStack(newItemStack);
                NovaNetwork.sendToClient(player, new PktMouseItemUpdate(newItemStack));
            }

            break;
        }

    }

    public enum Action {
        PICKUP_PATTERN,
        PUT_PATTERN;

        public static final Action[] VALUES = values();
    }

}
