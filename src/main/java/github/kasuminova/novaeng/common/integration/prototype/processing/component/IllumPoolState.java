package github.kasuminova.novaeng.common.integration.prototype.processing.component;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.data.DataComponents;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.event.MachineTickEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.requirement.RequirementTransaction;
import com.circulation.prototype_eng.api.structure.StructureMatch;
import github.kasuminova.novaeng.novaeng_core.Tags;
import hellfirepvp.astralsorcery.common.tile.network.TileCollectorCrystal;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

public final class IllumPoolState {
    public static final int MAX_MANA = 10_000_000;
    public static final int MAX_ILLUM = 10_000;
    public static final ComponentType<MachineInstance, IllumPoolState> TYPE =
        new ComponentType<>(id("illum_pool/state"), _ -> new IllumPoolState(), ObjectLists.emptyList());
    public static final MachineComponentCodec<IllumPoolState> CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, IllumPoolState state) {
            var tag = new NBTTagCompound();
            tag.setInteger("manaStored", state.mana);
            tag.setInteger("illumStored", state.illum);
            tag.setInteger("infusionCost", state.infusionCost);
            return tag;
        }

        @Override
        public IllumPoolState restore(MachineInstance owner, IllumPoolState state, NBTTagCompound tag) {
            state.mana = Math.clamp(tag.getInteger("manaStored"), 0, MAX_MANA);
            state.illum = Math.clamp(tag.getInteger("illumStored"), 0, MAX_ILLUM);
            state.infusionCost = tag.getInteger("infusionCost");
            return state;
        }
    };
    private static final ResourceLocation INFUSION = id("illum_pool/infusion");
    public int mana;
    public int illum;
    public int size;
    public int purity;
    public int polishing;
    public String mode = "";
    // The pool has one infusion slot. Its running batch keeps the cost accepted at start.
    public int infusionCost;
    private int displayParallelism;
    private int maximumParallelism;
    private float baseManaRatio;
    private boolean displayDirty;

    private IllumPoolState() {
    }

    public static IllumPoolState get(MachineInstance machine) {
        return machine.components().get(TYPE);
    }

    public static void structure(MachineStructureUpdateEvent event) {
        var machine = event.machine();
        var state = get(machine);
        state.mode = "";
        state.size = state.purity = state.polishing = 0;
        if (!event.formed()) {
            state.displayParallelism = 0;
            state.publish(machine);
            return;
        }
        var lifecycle = machine.lifecycle();
        var match = lifecycle.structureMatch();
        if (match == null) return;
        boolean normal = false, starlight = false, alchemy = false, conjuration = false, dimension = false;
        for (var child : match.children()) {
            if (child.repetitions() <= 0) continue;
            var id = child.structure().id();
            if (!Tags.MOD_ID.equals(id.getNamespace())) continue;
            switch (id.getPath()) {
                case "illum_pool/normal" -> normal = true;
                case "illum_pool/starlight_catalyst" -> starlight = true;
                case "illum_pool/alchemy_catalyst" -> alchemy = true;
                case "illum_pool/conjuration_catalyst" -> conjuration = true;
                case "illum_pool/dimension_catalyst" -> dimension = true;
                case "illum_pool/collector_crystal" -> state.readCrystal(child, lifecycle.host().world());
                default -> {
                }
            }
        }
        if (normal && !starlight) {
            state.mode = alchemy ? "alchemyCatalyst" : conjuration ? "conjurationCatalyst"
                : dimension ? "dimensionCatalyst" : "normal";
        } else if (starlight && !normal && !alchemy && !conjuration && !dimension) {
            state.mode = "starlightCatalyst";
        }
        state.maximumParallelism = Math.max(1, Math.round(256 * Math.clamp(state.size / 700F, .2F, 1F)
            * Math.clamp(state.purity / 80F, .5F, 1F) * Math.clamp(state.polishing / 35F, .75F, 1F)));
        state.baseManaRatio = 2 - state.purity / 100F * .6F - state.polishing / 100F * .9F;
        state.publish(machine);
    }

    public static ProcessResult change(RecipeEvent event, int manaDelta, int illumDelta) {
        var state = get(event.machine());
        if ((long) state.mana + manaDelta < 0) return new ProcessResult.Blocked("novaeng.illum_pool.failed.mana.min");
        if ((long) state.mana + manaDelta > MAX_MANA)
            return new ProcessResult.Blocked("novaeng.illum_pool.failed.mana.max");
        if ((long) state.illum + illumDelta > MAX_ILLUM)
            return new ProcessResult.Blocked("novaeng.illum_pool.failed.illum.max");
        event.addTransaction(new RequirementTransaction() {
            private int oldMana, oldIllum;
            private int oldParallelism;
            private boolean committed;

            @Override
            public ProcessResult result() {
                return ProcessResult.SUCCESS;
            }

            @Override
            public void commit() {
                oldMana = state.mana;
                oldIllum = state.illum;
                oldParallelism = state.displayParallelism;
                committed = true;
                state.mana += manaDelta;
                state.illum = Math.max(0, state.illum + illumDelta);
                if (event.process().recipe().recipeGroups().contains(INFUSION))
                    state.displayParallelism = event.parallelism();
            }

            @Override
            public void rollback() {
                if (committed) {
                    state.mana = oldMana;
                    state.illum = oldIllum;
                    state.displayParallelism = oldParallelism;
                }
                committed = false;
            }

            @Override
            public void complete() {
                state.displayDirty |= oldMana != state.mana || oldIllum != state.illum || oldParallelism != state.displayParallelism;
            }
        });
        return ProcessResult.SUCCESS;
    }

    public static void sync(MachineTickEvent.Post event) {
        var state = get(event.machine());
        if (state.displayDirty) state.publish(event.machine());
    }

    private void readCrystal(StructureMatch match, World world) {
        for (var pos : match.blocks()) {
            if (world.isBlockLoaded(pos) && world.getTileEntity(pos) instanceof TileCollectorCrystal crystal) {
                var properties = crystal.getCrystalProperties();
                size = properties.getSize();
                purity = properties.getPurity();
                polishing = properties.getCollectiveCapability();
            }
        }
    }

    public int maximumParallelism() {
        return maximumParallelism;
    }

    public float manaRatio() {
        return illum > 0 ? baseManaRatio * .75F : baseManaRatio;
    }

    public int manaCost(int mana) {
        return Math.max(1, Math.round(mana * manaRatio()));
    }

    private void publish(MachineInstance machine) {
        displayDirty = false;
        var tag = new NBTTagCompound();
        tag.setInteger("Mana", mana);
        tag.setInteger("Illum", illum);
        tag.setInteger("Parallelism", displayParallelism);
        tag.setString("Mode", mode);
        machine.components().get(DataComponents.MACHINE).set("IllumPool", tag);
    }
}
