package github.kasuminova.novaeng.common.integration.prototype.processing.component;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.GeocentricDrillRecipes;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.GeocentricDrillRecipes.OreWeights;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import org.jetbrains.annotations.Nullable;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

public final class GeocentricDrillState {
    public static final int MIN_DEPTH = 1_000, MAX_DEPTH = 20_000;
    public static final ComponentType<MachineInstance, GeocentricDrillState> TYPE =
        new ComponentType<>(id("earth_drill/state"), _ -> new GeocentricDrillState(), ObjectLists.emptyList());
    public static final MachineComponentCodec<GeocentricDrillState> CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, GeocentricDrillState state) {
            var tag = new NBTTagCompound();
            tag.setFloat("depth", state.depth);
            tag.setInteger("targetDepth", state.targetDepth);
            var ores = new NBTTagList();
            if (state.weights != null) for (var ore : state.weights.names()) ores.appendTag(new NBTTagString(ore));
            tag.setTag("accelerateOres", ores);
            return tag;
        }

        @Override
        public GeocentricDrillState restore(MachineInstance owner, GeocentricDrillState state, NBTTagCompound saved) {
            state.depth = saved.getFloat("depth");
            state.setTargetDepth(saved.getInteger("targetDepth"));
            var ores = saved.getTagList("accelerateOres", 8);
            var accelerated = new ObjectLinkedOpenHashSet<String>(ores.tagCount());
            for (int i = 0; i < ores.tagCount(); i++) accelerated.add(ores.getStringTagAt(i));
            state.updateAccelerated(accelerated);
            if (!Float.isFinite(state.depth) || state.depth < 0 || state.depth > MAX_DEPTH + 1)
                throw new IllegalArgumentException("Invalid saved drill depth");
            return state;
        }
    };
    private OreWeights weights;
    private String acceleratedNames = "";
    private float depth;
    private int targetDepth = MIN_DEPTH;

    private GeocentricDrillState() {
    }

    public static GeocentricDrillState get(MachineInstance machine) {
        return machine.components().get(TYPE);
    }

    public float depth() {
        return depth;
    }

    public int targetDepth() {
        return targetDepth;
    }

    public int parallelism() {
        return Math.clamp((int) (depth / 20), 1, 1_000);
    }

    public @Nullable OreWeights accelerated() {
        return weights;
    }

    public String acceleratedNames() {
        return acceleratedNames;
    }

    public void setTargetDepth(int target) {
        targetDepth = Math.clamp(target, MIN_DEPTH, MAX_DEPTH);
    }

    public void toggleOre(String ore) {
        var next = weights == null ? new ObjectLinkedOpenHashSet<String>() : new ObjectLinkedOpenHashSet<>(weights.names());
        if (!next.remove(ore)) next.add(ore);
        updateAccelerated(next);
    }

    private void updateAccelerated(ObjectLinkedOpenHashSet<String> ores) {
        weights = ores.isEmpty() ? null : GeocentricDrillRecipes.weights(ores);
        acceleratedNames = String.join("\n", ores);
    }

    public boolean descending() {
        return depth < targetDepth;
    }

    public float nextDepth() {
        return descending() ? depth + 0.1F : depth > targetDepth ? Math.max(depth - 1, targetDepth) : depth;
    }

    public void depth(float replacement) {
        depth = replacement;
    }
}
