package github.kasuminova.novaeng.mixin.jei;

import github.kasuminova.novaeng.client.gui.jei.RainbowConfigButtonIcon;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.gui.overlay.ConfigButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = ConfigButton.class, remap = false)
public abstract class MixinConfigButtonRainbowIcon {
    @ModifyArg(method = "<init>", at = @At(value = "INVOKE",
        target = "Lmezz/jei/gui/elements/GuiIconToggleButton;<init>(Lmezz/jei/api/gui/IDrawable;Lmezz/jei/api/gui/IDrawable;)V"),
        index = 1, require = 1)
    private static IDrawable nova$rainbowCheatIcon(final IDrawable original) {
        return new RainbowConfigButtonIcon();
    }
}
