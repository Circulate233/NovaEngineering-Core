package github.kasuminova.novaeng.client.handler;

import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.client.Minecraft;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.concurrent.ThreadLocalRandom;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public final class PackChatTips {
    private static final String[] TIPS = {"new.client.tooltip0", "new.client.tooltip6",
        "new.client.tooltip8", "new.client.tooltip9"};
    private static int ticksUntilTip = 1200;

    private PackChatTips() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        var player = Minecraft.getMinecraft().player;
        if (player == null || --ticksUntilTip > 0) return;
        ticksUntilTip = 24_000;
        var message = new TextComponentTranslation(TIPS[ThreadLocalRandom.current().nextInt(TIPS.length)]);
        message.getStyle().setColor(TextFormatting.GOLD);
        player.sendMessage(message);
    }
}
