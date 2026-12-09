package github.kasuminova.novaeng;

import github.kasuminova.novaeng.common.CommonProxy;
import github.kasuminova.novaeng.common.assembly.AssemblyConstructionTasks;
import github.kasuminova.novaeng.common.command.CommandBuilder;
import github.kasuminova.novaeng.common.command.CommandSPacketProfiler;
import github.kasuminova.novaeng.common.handler.WorldLoadedHandler;
import github.kasuminova.novaeng.common.hypernet.old.HyperNetCaches;
import github.kasuminova.novaeng.common.integration.DECoreBindingIndex;
import github.kasuminova.novaeng.common.machine.MMAltar;
import github.kasuminova.novaeng.common.network.NovaNetwork;
import github.kasuminova.novaeng.common.network.ParallelNetworkManager;
import github.kasuminova.novaeng.common.network.bandwidth.BandwidthDictionary;
import github.kasuminova.novaeng.common.network.bandwidth.BandwidthStats;
import github.kasuminova.novaeng.common.performance.RecipeContextPool;
import github.kasuminova.novaeng.common.profiler.SPacketProfiler;
import github.kasuminova.novaeng.common.util.MixinDecisions;
import github.kasuminova.novaeng.common.util.NovaBiomeIdCache;
import github.kasuminova.novaeng.novaeng_core.Tags;
import hellfirepvp.modularmachinery.common.base.Mods;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLConstructionEvent;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = Tags.MOD_ID, name = Tags.MOD_NAME, version = Tags.VERSION,
    dependencies = "required-after:modularmachinery@[2.3.0,);" +
        "required-after:theoneprobe;" +
        "required-after:ae2@[1.1.3,);" +
        "required-after:universa_cell@[1.0.0,);required-after:megacells;" +
        "required-after-client:lumenized@[1.0.2,);" +
        "after:astralsorcery"
    ,
    acceptedMinecraftVersions = "[1.12, 1.13)"
)
@SuppressWarnings("MethodMayBeStatic")
public class NovaEngineeringCore {

    public static final String CLIENT_PROXY = "github.kasuminova.novaeng.client.ClientProxy";
    public static final String COMMON_PROXY = "github.kasuminova.novaeng.common.CommonProxy";

    public static final ParallelNetworkManager PARALLEL_NETWORK_MANAGER = new ParallelNetworkManager();

    @Mod.Instance(Tags.MOD_ID)
    public static NovaEngineeringCore instance = null;
    @SidedProxy(clientSide = CLIENT_PROXY, serverSide = COMMON_PROXY)
    public static CommonProxy proxy = null;
    public static Logger log = LogManager.getLogger(Tags.MOD_ID);

    public static ResourceLocation getRL(String path) {
        return new ResourceLocation(Tags.MOD_ID, path);
    }

    public static String getRLStr(String path) {
        return Tags.MOD_ID + ":" + path;
    }

    @Mod.EventHandler
    public void construction(FMLConstructionEvent event) {
        proxy.construction();
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        event.getModMetadata().version = Tags.VERSION;

        NovaNetwork.init();
        proxy.preInit();

        if (MixinDecisions.deCoreBindingEnabled()) {
            DECoreBindingIndex.register();
        }
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init();
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
//        PARALLEL_NETWORK_MANAGER.init();
        proxy.postInit();
    }

    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        proxy.loadComplete();
    }

    @Mod.EventHandler
    public void onServerStart(FMLServerStartingEvent event) {
        BandwidthStats.setEnabled(NovaEngCoreConfig.NETWORK.enableBandwidthMonitoring);
        BandwidthDictionary.setEnabled(NovaEngCoreConfig.NETWORK.enableBandwidthDictionary);
        BandwidthDictionary.reset();
        BandwidthStats.reset();
        // A loaded world renumbers the registry ids it was written with, so a biome table built
        // before this point describes the wrong world.
        NovaBiomeIdCache.invalidate();
        event.registerServerCommand(CommandSPacketProfiler.INSTANCE);
        event.registerServerCommand(CommandBuilder.INSTANCE);
        WorldLoadedHandler.REGISTERED_DIMENSIONS.clear();
        WorldLoadedHandler.ERRORWROLD.clear();
        WorldLoadedHandler.init = true;
    }

    @Mod.EventHandler
    public void onServerStopping(FMLServerStoppingEvent event) {
        AssemblyConstructionTasks.clear();
        BandwidthStats.logSummary("server stopping");
        log.info("{}服务器正在关闭，正在生成网络包报告。", TextFormatting.BLUE);
        for (final String message : SPacketProfiler.getProfilerMessages()) {
            log.info(message);
        }
        log.info("{}所有玩家的完整网络包报告：", TextFormatting.BLUE);
        for (final String message : SPacketProfiler.getFullProfilerMessages()) {
            log.info(message);
        }
        // The per-world unload events should already have emptied these, but a controller
        // that outlived its world's unload would keep that world - and every chunk and
        // entity in it - for the rest of the process. Nothing survives a server stop.
        HyperNetCaches.clear();
        if (Mods.BM2.isPresent()) {
            MMAltar.clearCache();
        }
        if (MixinDecisions.recipeContextPoolEnabled()) {
            RecipeContextPool.reset();
        }
    }

}
