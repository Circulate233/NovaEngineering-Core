package github.kasuminova.novaeng.mixin.theoneprobe;

import github.kasuminova.novaeng.common.util.MachineMessage;
import mcjty.theoneprobe.Tools;
import net.minecraft.client.resources.I18n;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = Tools.class, remap = false)
public abstract class MixinMachineStatusMessages {
    @Redirect(method = "applyLegacyTranslations", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/util/text/translation/I18n;translateToLocal(Ljava/lang/String;)Ljava/lang/String;", remap = true), require = 1)
    private static String nova$formatStatusMessage(final String key) {
        return MachineMessage.isEncoded(key) ? MachineMessage.resolve(key, I18n::format) : I18n.format(key);
    }
}
