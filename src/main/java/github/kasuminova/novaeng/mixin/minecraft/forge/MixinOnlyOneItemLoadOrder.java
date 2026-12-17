package github.kasuminova.novaeng.mixin.minecraft.forge;

import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.toposort.ModSorter;
import net.minecraftforge.fml.common.versioning.DefaultArtifactVersion;
import org.apache.logging.log4j.LogManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Map;

@Mixin(value = ModSorter.class, remap = false)
public abstract class MixinOnlyOneItemLoadOrder {
    @Inject(method = "buildGraph", at = @At("HEAD"), require = 1)
    private void nova$orderUnificationBeforeThermal(final List<ModContainer> mods,
                                                    final Map<String, ModContainer> modMap, final CallbackInfo ci) {
        final ModContainer ooi = modMap.get("only_one_item");
        if (ooi == null || !modMap.containsKey("thermalexpansion")) return;
        final var dependants = ooi.getDependants();
        if (dependants.stream().noneMatch(version -> "thermalexpansion".equals(version.getLabel()))) {
            // OOI must finish replacing pending stacks and rebuilding the furnace map
            // before Thermal Expansion copies that map in postInit.
            dependants.add(new DefaultArtifactVersion("thermalexpansion", true));
            LogManager.getLogger("NovaEngineering-Core").info("Ordering OnlyOneItem before Thermal Expansion to finalize furnace recipe keys");
        }
    }
}
