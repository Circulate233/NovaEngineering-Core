package github.kasuminova.novaeng.mixin.dme;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonObject;
import mustapelto.deepmoblearning.DMLRelearned;
import mustapelto.deepmoblearning.common.metadata.MetadataDataModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MetadataDataModel.DeepLearnerDisplayData.class, remap = false)
public abstract class MixinDeepLearnerDisplayData {
    @Unique
    private ImmutableList<String> novaeng$triviaKeys = ImmutableList.of();

    @Inject(
        method = "<init>(Lcom/google/gson/JsonObject;Lmustapelto/deepmoblearning/common/metadata/MetadataDataModel;)V",
        at = @At("RETURN")
    )
    private void novaeng$translationKeys(JsonObject data, MetadataDataModel container, CallbackInfo ci) {
        int lines = data.has("triviaLines") ? data.get("triviaLines").getAsInt() : 0;
        if (lines == 0) return;
        var keys = ImmutableList.<String>builderWithExpectedSize(lines);
        String prefix = "deepmoblearning.metadata.model." + container.getID() + ".trivia.";
        for (int line = 0; line < lines; line++) keys.add(prefix + line);
        novaeng$triviaKeys = keys.build();
    }

    /**
     * @author circulation
     * @reason JSON declares trivia line counts, while language files own the text.
     */
    @Overwrite
    public ImmutableList<String> getMobTrivia() {
        if (novaeng$triviaKeys.isEmpty()) return novaeng$triviaKeys;
        var lines = ImmutableList.<String>builderWithExpectedSize(novaeng$triviaKeys.size());
        for (String key : novaeng$triviaKeys) lines.add(DMLRelearned.proxy.getLocalizedString(key));
        return lines.build();
    }
}
