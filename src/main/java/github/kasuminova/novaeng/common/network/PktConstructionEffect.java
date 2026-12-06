package github.kasuminova.novaeng.common.network;

import ae2.core.network.ClientboundPacket;
import github.kasuminova.novaeng.client.render.construction.ClientConstructionEffects;
import github.kasuminova.novaeng.common.assembly.effect.ConstructionEffectPayload;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayerMP;

/** Server-to-client construction animation payload. */
public final class PktConstructionEffect extends ClientboundPacket {
    private ConstructionEffectPayload payload;

    public PktConstructionEffect() {
    }

    private PktConstructionEffect(final ConstructionEffectPayload payload) {
        this.payload = payload;
    }

    public static void send(final EntityPlayerMP player, final ConstructionEffectPayload payload) {
        NovaNetwork.sendToClient(player, new PktConstructionEffect(payload));
    }

    @Override
    protected void read(final ByteBuf buf) {
        payload = ConstructionEffectPayload.read(buf);
    }

    @Override
    protected void write(final ByteBuf buf) {
        ConstructionEffectPayload.write(buf, payload);
    }

    @Override
    public void handleClient(Minecraft minecraft) {
        minecraft.addScheduledTask(() -> ClientConstructionEffects.accept(payload));
    }

}
