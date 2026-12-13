package github.kasuminova.novaeng.mixin.dme;

import com.google.gson.JsonObject;
import mustapelto.deepmoblearning.DMLRelearned;
import mustapelto.deepmoblearning.common.metadata.MetadataDataModelTier;
import mustapelto.deepmoblearning.common.util.StringHelper;
import net.minecraft.util.text.TextFormatting;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MetadataDataModelTier.class, remap = false)
public abstract class MixinMetadataDataModelTier {
    @Shadow
    @Final
    private int tier;
    @Shadow
    @Final
    private TextFormatting displayColor;
    @Unique
    private String novaeng$nameKey;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void novaeng$translationKey(JsonObject data, CallbackInfo ci) {
        novaeng$nameKey = "deepmoblearning.metadata.tier." + tier + ".name";
    }

    /**
     * @author circulation
     * @reason Resolve tier names from the current language.
     */
    @Overwrite
    public String getDisplayName() {
        return DMLRelearned.proxy.getLocalizedString(novaeng$nameKey);
    }

    /**
     * @author circulation
     * @reason Apply the configured color after translating the name.
     */
    @Overwrite
    public String getDisplayNameFormatted() {
        return StringHelper.getFormattedString(getDisplayName(), displayColor);
    }
}
