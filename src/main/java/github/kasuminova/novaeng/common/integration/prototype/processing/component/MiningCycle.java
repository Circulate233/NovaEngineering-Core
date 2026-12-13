package github.kasuminova.novaeng.common.integration.prototype.processing.component;

import blusunrize.immersiveengineering.api.DimensionChunkCoords;
import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.recipe.persistence.ProcessComponentCodec;
import com.circulation.prototype_eng.api.recipe.process.RecipeProcess;
import github.kasuminova.novaeng.common.integration.immersiveengineering.MiningVeins.OreTable;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.nbt.NBTTagCompound;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

/**
 * Captured start inputs survive controller inventory edits, blocked output delivery and reloads.
 */
public final class MiningCycle {
    public static final ComponentType<RecipeProcess, MiningCycle> TYPE =
        new ComponentType<>(id("mining_cycle"), _ -> new MiningCycle(), ObjectLists.emptyList());
    public static final ProcessComponentCodec<MiningCycle> CODEC = new ProcessComponentCodec<>() {
        @Override
        public NBTTagCompound encode(RecipeProcess process, MiningCycle component) {
            var tag = new NBTTagCompound();
            var cycle = component.data;
            if (cycle == null) return tag;
            tag.setInteger("Dimension", cycle.pos.dimension);
            tag.setInteger("ChunkX", cycle.pos.x);
            tag.setInteger("ChunkZ", cycle.pos.z);
            tag.setByte("Research", cycle.research);
            tag.setInteger("Components", cycle.components);
            tag.setBoolean("RawOre", cycle.rawOre);
            tag.setDouble("EnergyMultiplier", cycle.energyMultiplier);
            tag.setInteger("Depletion", cycle.depletion);
            return tag;
        }

        @Override
        public void restore(RecipeProcess process, MiningCycle component, NBTTagCompound tag) {
            if (tag.isEmpty()) {
                component.data = null;
                return;
            }
            if (!tag.hasKey("Dimension", 3) || !tag.hasKey("ChunkX", 3) || !tag.hasKey("ChunkZ", 3))
                throw new IllegalArgumentException("Missing mining cycle destination");
            var pos = new DimensionChunkCoords(tag.getInteger("Dimension"), tag.getInteger("ChunkX"), tag.getInteger("ChunkZ"));
            component.data = new Capture(pos, tag.getByte("Research"), tag.getInteger("Components"),
                tag.getBoolean("RawOre"), tag.getDouble("EnergyMultiplier"), tag.getInteger("Depletion"));
        }

        @Override
        public void validate(RecipeProcess process, MiningCycle component) {
            var cycle = component.data;
            if (cycle == null) {
                if (process.state().started()) throw new IllegalArgumentException("Missing mining cycle destination");
                return;
            }
            if (!Double.isFinite(cycle.energyMultiplier) || cycle.energyMultiplier < 1 || cycle.depletion < 0
                || cycle.components < 0 || cycle.components > 4 || cycle.research < 0 || cycle.research > 4)
                throw new IllegalArgumentException("Invalid mining cycle modifiers");
        }
    };
    // Only used during START. PE persists the prepared output plan itself.
    public OreTable ores;
    public Capture data;
    private MiningCycle() {
    }

    public record Capture(DimensionChunkCoords pos, byte research, int components, boolean rawOre,
                          double energyMultiplier, int depletion) {
    }
}
