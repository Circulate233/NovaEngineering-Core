package github.kasuminova.novaeng.client.memory;

import github.kasuminova.novaeng.client.render.LitItemQuadScratch;
import github.kasuminova.novaeng.client.render.TileEntityRenderCulling;
import github.kasuminova.novaeng.common.util.MixinDecisions;
import github.kasuminova.novaeng.common.util.collection.WeakCacheMaintenance;
import github.kasuminova.novaeng.mixin.neofontrender.AccessorSignOcclusionCuller;
import neofontrender.client.render.sign.SignOcclusionCuller;
import net.minecraft.world.World;

/**
 * World-owned client references are released only from the Minecraft thread.
 */
public final class ClientMemoryCleanup {
    private static boolean worldUnloaded;
    private static boolean quadScratchInstalled;

    private ClientMemoryCleanup() {
    }

    public static void clearWorld(final World world) {
        TileEntityRenderCulling.clearWorld(world);
        if (MixinDecisions.neoFontRenderLoaded && AccessorSignOcclusionCuller.nova$currentWorld() == world) {
            SignOcclusionCuller.beginFrame(null);
        }
        worldUnloaded = true;
    }

    public static void tick() {
        WeakCacheMaintenance.tick();
        if (!quadScratchInstalled) {
            if (MixinDecisions.actiniumLoaded) LitItemQuadScratch.install();
            quadScratchInstalled = true;
        }
        if (worldUnloaded && MixinDecisions.neoFontRenderLoaded) DynamicFontCaches.clearDynamicCaches();
        worldUnloaded = false;
    }
}
