package github.kasuminova.novaeng.common.network;

import ae2.core.network.ClientboundPacket;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class PktMouseItemUpdate extends ClientboundPacket {

    private ItemStack stack = null;

    public PktMouseItemUpdate() {
    }

    public PktMouseItemUpdate(final ItemStack stack) {
        this.stack = stack;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleClient(Minecraft minecraft) {
        minecraft.player.inventory.setItemStack(this.stack);
    }

    @Override
    protected void read(final ByteBuf buf) {
        stack = ByteBufUtils.readItemStack(buf);
    }

    @Override
    protected void write(final ByteBuf buf) {
        ByteBufUtils.writeItemStack(buf, stack);
    }

}
