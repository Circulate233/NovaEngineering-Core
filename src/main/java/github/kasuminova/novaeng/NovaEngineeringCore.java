package github.kasuminova.novaeng;

import github.kasuminova.novaeng.common.CommonProxy;
import github.kasuminova.novaeng.common.command.CommandBuilder;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DysonLink;
import github.kasuminova.novaeng.common.network.NovaNetwork;
import github.kasuminova.novaeng.common.network.bandwidth.BandwidthDictionary;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryPackFluids;
import github.kasuminova.novaeng.common.util.NovaBiomeIdCache;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLConstructionEvent;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppedEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = Tags.MOD_ID, name = Tags.MOD_NAME, version = Tags.VERSION,
    dependencies = "required-after:theoneprobe;" +
        "required-after:prototype_eng@[0.2.2,);" +
        "required-after:farmers_future_delight@[1.7.4,);" +
        "required-after:ae2@[1.1.3,);" +
        "required-after:universa_cell@[1.0.0,);required-after:megacells;" +
        "required-after-client:lumenized@[1.0.2,);" +
        "after:astralsorcery;before:only_one_item"
    ,
    acceptedMinecraftVersions = "[1.12, 1.13)"
)
@SuppressWarnings("MethodMayBeStatic")
public class NovaEngineeringCore {

    public static final String CLIENT_PROXY = "github.kasuminova.novaeng.client.ClientProxy";
    public static final String COMMON_PROXY = "github.kasuminova.novaeng.common.CommonProxy";

    @Mod.Instance(Tags.MOD_ID)
    public static NovaEngineeringCore instance = null;
    @SidedProxy(clientSide = CLIENT_PROXY, serverSide = COMMON_PROXY)
    public static CommonProxy proxy = null;
    public static Logger log = LogManager.getLogger(Tags.MOD_ID);

    public static ResourceLocation getRL(String path) {
        return new ResourceLocation(Tags.MOD_ID, path);
    }

    @Mod.EventHandler
    public void construction(FMLConstructionEvent event) {
        RegistryPackFluids.initialize();
        proxy.construction();
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        event.getModMetadata().version = Tags.VERSION;

        NovaNetwork.init();
        proxy.preInit();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        RegistryExtended.registerSingularityOreDict();
        RegistryExtended.registerMigratedRecipeOreDict();
        proxy.init();
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit();
    }

    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        proxy.loadComplete();
    }

    @Mod.EventHandler
    public void onServerStopped(FMLServerStoppedEvent event) {
        DysonLink.clearCenters();
    }

    @Mod.EventHandler
    public void onServerStart(FMLServerStartingEvent event) {
        BandwidthDictionary.setEnabled(NovaEngCoreConfig.NETWORK.enableBandwidthDictionary);
        BandwidthDictionary.reset();
        // A loaded world renumbers the registry ids it was written with, so a biome table built
        // before this point describes the wrong world.
        NovaBiomeIdCache.invalidate();
        event.registerServerCommand(CommandBuilder.INSTANCE);
    }

}
