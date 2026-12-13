package github.kasuminova.novaeng.client.handler;

import github.kasuminova.novaeng.NovaEngCoreConfig;
import github.kasuminova.novaeng.NovaEngineeringCore;
import github.kasuminova.novaeng.client.memory.ClientMemoryCleanup;
import github.kasuminova.novaeng.client.util.ClientLightingGuard;
import github.kasuminova.novaeng.client.util.ClientWorldMemos;
import github.kasuminova.novaeng.client.util.TitleUtils;
import github.kasuminova.novaeng.common.network.bandwidth.BandwidthDictionary;
import github.kasuminova.novaeng.mixin.minecraft.AccessorEntityRenderer;
import github.kasuminova.novaeng.mixin.minecraft.AccessorParticleManager;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;

import java.util.List;

public class ClientEventHandler {
    public static final ClientEventHandler INSTANCE = new ClientEventHandler();

    private final List<String> debugMessageCache = new ObjectArrayList<>();
    private long clientTick = 0;
    private boolean debugMessageUpdateRequired = true;

    private ClientEventHandler() {
    }

    private static void checkParticleEffects() {
        final ParticleManager effectRenderer = Minecraft.getMinecraft().effectRenderer;
        if (effectRenderer == null) {
            NovaEngineeringCore.log.warn("Particle effect renderer is null.");
            return;
        }

        final AccessorParticleManager accessor = (AccessorParticleManager) effectRenderer;
        long totalParticles = getTotalParticles(accessor);

        if (totalParticles > 50000) {
            effectRenderer.clearEffects(Minecraft.getMinecraft().world);
            NovaEngineeringCore.log.warn(
                "Particle effect renderer has been cleared due to too many particles (Current: {}, Limit: {}).",
                totalParticles, 50000
            );
        }
    }

    private static long getTotalParticles(final AccessorParticleManager accessor) {
        long total = 0;
        for (var layers : accessor.getFxLayers()) {
            for (var layer : layers) total += layer.size();
        }
        return total;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        this.clientTick++;
        ClientMemoryCleanup.tick();

        if (ClientLightingGuard.consumeRenderRefresh()) {
            final Minecraft minecraft = Minecraft.getMinecraft();
            if (minecraft.entityRenderer != null) {
                ((AccessorEntityRenderer) minecraft.entityRenderer).nova$setLightmapUpdateNeeded(true);
            }
            if (minecraft.world != null && minecraft.renderGlobal != null) {
                minecraft.renderGlobal.loadRenderers();
            }
        }

        if (this.clientTick % 5 == 0) {
            if (NovaEngCoreConfig.CLIENT.enableNovaEngTitle) {
                TitleUtils.checkTitleState();
            }
            this.debugMessageUpdateRequired = true;
        }

        if (this.clientTick % 20 == 0) {
            checkParticleEffects();
        }
    }

    @SubscribeEvent
    public void onDebugText(RenderGameOverlayEvent.Text event) {
        if (!Minecraft.getMinecraft().gameSettings.showDebugInfo) {
            return;
        }

        if (this.debugMessageUpdateRequired) {
            final ParticleManager effectRenderer = Minecraft.getMinecraft().effectRenderer;
            if (effectRenderer == null) {
                NovaEngineeringCore.log.warn("Particle effect renderer is null.");
            }

            this.debugMessageUpdateRequired = false;
            this.debugMessageCache.clear();
            this.debugMessageCache.add("");
            this.debugMessageCache.add(TextFormatting.BLUE + "[NovaEngineering-Core] Ver: " + Tags.VERSION);

            if (effectRenderer != null) {
                this.debugMessageCache.add(TextFormatting.GREEN + "Particles: " + TextFormatting.DARK_GREEN + getTotalParticles((AccessorParticleManager) effectRenderer));
            }

        }

        List<String> right = event.getRight();
        right.addAll(this.debugMessageCache);
    }

    @SubscribeEvent
    public void onServerConnected(FMLNetworkEvent.ClientConnectedToServerEvent event) {
        BandwidthDictionary.setEnabled(NovaEngCoreConfig.NETWORK.enableBandwidthDictionary);

        TitleUtils.setTitleSync();
    }

    @SubscribeEvent
    public void onServerDisconnected(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        Minecraft.getMinecraft().addScheduledTask(ClientWorldMemos::clear);

        TitleUtils.setTitleSync();
    }

    @SubscribeEvent
    public void onWorldUnloaded(final WorldEvent.Unload event) {
        if (event.getWorld().isRemote) {
            ClientWorldMemos.clearWorld(event.getWorld());
            final Minecraft minecraft = Minecraft.getMinecraft();
            if (minecraft.isCallingFromMinecraftThread()) {
                ClientMemoryCleanup.clearWorld(event.getWorld());
            } else {
                minecraft.addScheduledTask(() -> ClientMemoryCleanup.clearWorld(event.getWorld()));
            }
        }
    }
}
