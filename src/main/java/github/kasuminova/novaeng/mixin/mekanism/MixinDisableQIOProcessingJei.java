package github.kasuminova.novaeng.mixin.mekanism;

import mekanism.qioprocessing.client.integration.jei.QIOProcessingJEI;
import mezz.jei.api.IModRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(value = QIOProcessingJEI.class, remap = false)
public abstract class MixinDisableQIOProcessingJei {

    /**
     * @author circulation
     * @reason 不注册已停用的 QIO 自动合成配方转移、输入处理与配方查看桥接。
     */
    @Overwrite
    public void register(final IModRegistry registry) {
    }
}
