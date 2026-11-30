package github.kasuminova.novaeng.mixin.mmce;

import github.kasuminova.novaeng.common.util.MachineMessage;
import hellfirepvp.modularmachinery.client.gui.GuiFactoryController;
import hellfirepvp.modularmachinery.client.gui.GuiMachineController;
import net.minecraft.client.resources.I18n;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {GuiMachineController.class, GuiFactoryController.class}, remap = false)
public abstract class MixinControllerStatusMessages {

    @Redirect(method = "*", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/resources/I18n;format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;", remap = true), require = 1)
    private String nova$formatStatusMessage(final String translateKey, final Object[] parameters) {
        return MachineMessage.isEncoded(translateKey) ? MachineMessage.resolve(translateKey, I18n::format) : I18n.format(translateKey, parameters);
    }

}
