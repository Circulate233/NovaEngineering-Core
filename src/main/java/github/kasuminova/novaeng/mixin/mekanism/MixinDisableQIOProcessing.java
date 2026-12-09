package github.kasuminova.novaeng.mixin.mekanism;

import mekanism.common.Mekanism;
import mekanism.qioprocessing.common.MekanismQIOProcessing;
import mekanism.qioprocessing.common.QIOProcessingCommonProxy;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.common.event.FMLModIdMappingEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = MekanismQIOProcessing.class, remap = false)
public abstract class MixinDisableQIOProcessing {

    @Shadow
    public static QIOProcessingCommonProxy proxy;

    /**
     * @author circulation
     * @reason 不注册 QIO 自动合成方块，保留主模块中的基础 QIO 存储。
     */
    @Overwrite
    @SubscribeEvent
    public static void registerBlocks(final RegistryEvent.Register<Block> event) {
    }

    /**
     * @author circulation
     * @reason 不注册 QIO 自动合成物品及其方块物品。
     */
    @Overwrite
    @SubscribeEvent
    public static void registerItems(final RegistryEvent.Register<Item> event) {
    }

    /**
     * @author circulation
     * @reason 不注册已停用的 QIO 自动合成内容的模型。
     */
    @Overwrite
    @SubscribeEvent
    public static void registerModels(final ModelRegistryEvent event) {
    }

    /**
     * @author circulation
     * @reason 保留配置读取，移除自动合成的网络、能力、升级与容器扩展注册。
     */
    @Overwrite
    @Mod.EventHandler
    public void preInit(final FMLPreInitializationEvent event) {
        proxy.preInit();
    }

    /**
     * @author circulation
     * @reason 保留模块配置同步，移除自动合成的方块实体、GUI、事件与存储频率扩展注册。
     */
    @Overwrite
    @Mod.EventHandler
    public void init(final FMLInitializationEvent event) {
        Mekanism.modulesLoaded.add((MekanismQIOProcessing) (Object) this);
    }

    /**
     * @author circulation
     * @reason 不开启 QIO 自动合成配方与工作台配方的启动捕获窗口。
     */
    @Overwrite
    @Mod.EventHandler
    public void loadComplete(final FMLLoadCompleteEvent event) {
    }

    /**
     * @author circulation
     * @reason 不在注册表冻结后扫描与缓存 QIO 自动合成配方。
     */
    @Overwrite
    @Mod.EventHandler
    public void onModIdMapping(final FMLModIdMappingEvent event) {
    }

    /**
     * @author circulation
     * @reason 不启动 QIO 规划线程、工作台验证与自动合成运行服务。
     */
    @Overwrite
    @Mod.EventHandler
    public void serverStarting(final FMLServerStartingEvent event) {
    }

    /**
     * @author circulation
     * @reason 不打开 QIO 自动合成持久化文件与刷新配方目录。
     */
    @Overwrite
    @Mod.EventHandler
    public void serverStarted(final FMLServerStartedEvent event) {
    }

    /**
     * @author circulation
     * @reason 自动合成服务未注册和启动，无需实例化其单例执行停机清理。
     */
    @Overwrite
    @Mod.EventHandler
    public void serverStopping(final FMLServerStoppingEvent event) {
    }
}
