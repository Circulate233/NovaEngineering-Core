package github.kasuminova.novaeng.mixin.dme;

import com.google.gson.JsonObject;
import mustapelto.deepmoblearning.DMLRelearned;
import mustapelto.deepmoblearning.common.metadata.MetadataLivingMatter;
import mustapelto.deepmoblearning.common.util.StringHelper;
import net.minecraft.util.text.TextFormatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MetadataLivingMatter.class, remap = false)
public abstract class MixinMetadataLivingMatter {
    @Unique
    private String novaeng$nameKey;
    @Unique
    private TextFormatting novaeng$displayColor;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void novaeng$translationKey(JsonObject data, CallbackInfo ci) {
        novaeng$nameKey = "deepmoblearning.metadata.living_matter." + data.get("id").getAsString() + ".name";
        novaeng$displayColor = StringHelper.getValidFormatting(
            data.has("displayColor") ? data.get("displayColor").getAsString() : "white");
    }

    /**
     * @author circulation
     * @reason Resolve living matter names from the current language.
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
        return StringHelper.getFormattedString(getDisplayName(), novaeng$displayColor);
    }
}
