package github.kasuminova.novaeng.mixin.dme;

import com.google.gson.JsonObject;
import mustapelto.deepmoblearning.DMLRelearned;
import mustapelto.deepmoblearning.common.metadata.MetadataDataModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MetadataDataModel.class, remap = false)
public abstract class MixinMetadataDataModel {
    @Unique
    private String novaeng$nameKey;
    @Unique
    private String novaeng$pluralKey;
    @Unique
    private String novaeng$tooltipKey;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void novaeng$translationKeys(JsonObject data, CallbackInfo ci) {
        String prefix = "deepmoblearning.metadata.model." + data.get("id").getAsString();
        novaeng$nameKey = prefix + ".name";
        novaeng$pluralKey = prefix + ".plural";
        if (data.has("hasExtraTooltip") && data.get("hasExtraTooltip").getAsBoolean()) {
            novaeng$tooltipKey = prefix + ".tooltip";
        }
    }

    /**
     * @author circulation
     * @reason Resolve the model's generated language key when displayed.
     */
    @Overwrite
    public String getDisplayName() {
        return DMLRelearned.proxy.getLocalizedString(novaeng$nameKey);
    }

    /**
     * @author circulation
     * @reason Plural names have their own language entry.
     */
    @Overwrite
    public String getDisplayNamePlural() {
        return DMLRelearned.proxy.getLocalizedString(novaeng$pluralKey);
    }

    /**
     * @author circulation
     * @reason JSON declares tooltip presence instead of embedding its text.
     */
    @Overwrite
    public String getExtraTooltip() {
        return novaeng$tooltipKey == null ? "" : DMLRelearned.proxy.getLocalizedString(novaeng$tooltipKey);
    }
}
