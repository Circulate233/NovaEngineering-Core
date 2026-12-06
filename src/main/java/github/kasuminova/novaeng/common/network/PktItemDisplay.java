package github.kasuminova.novaeng.common.network;

import ae2.core.network.ServerboundPacket;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.ByteBufUtils;

import java.util.Objects;

public class PktItemDisplay extends ServerboundPacket {

    private ItemStack stack;

    public PktItemDisplay() {
    }

    public PktItemDisplay(ItemStack stack) {
        this.stack = stack;
    }

    @Override
    protected void read(ByteBuf buf) {
        stack = ByteBufUtils.readItemStack(buf);
    }

    @Override
    protected void write(ByteBuf buf) {
        ByteBufUtils.writeItemStack(buf, stack);
    }

    @Override
    public void handleServer(EntityPlayerMP player) {
        if (!stack.isEmpty()) {
            Objects.requireNonNull(player.getServerWorld().getMinecraftServer()).getPlayerList().sendMessage(player.getDisplayName().appendText(":").appendSibling(stack.getTextComponent()));
        }
    }

}
