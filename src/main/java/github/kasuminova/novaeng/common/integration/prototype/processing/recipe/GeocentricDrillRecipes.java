package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import com.circulation.prototype_eng.api.persistence.NbtCodec;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeCheckEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlayType;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlays;
import com.circulation.prototype_eng.api.recipe.persistence.RecipeProcessCodecs;
import com.circulation.prototype_eng.api.recipe.persistence.RecipeProcessNbt;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.probability.WeightedSampling;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.process.RecipeProcess;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RandomOutputPool;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirementSystem;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirementType;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.RequirementTransaction;
import com.circulation.prototype_eng.api.recipe.requirement.ResourcePresenceRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.SelectiveRequirement;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifierDescriptor;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.circulation.prototype_eng.api.storage.ResourceReservation;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.GeocentricDrillState;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.GeocentricDrillMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.OreDictionary;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.compute;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class GeocentricDrillRecipes {
    private static final ResourceLocation OUTPUT = id("earth_drill/output");
    private static final ResourceLocation MOTION_ID = id("earth_drill/motion");
    private static final RecipeRequirement<EnergyRequirement> DESCENT_ENERGY = RecipeRequirements.ENERGY.requirement(
        MOTION_ID, new EnergyRequirement(0, 24_000_000, 0, 0, false));
    private static final RecipeRequirement<EnergyRequirement> ASCENT_ENERGY = RecipeRequirements.ENERGY.requirement(
        MOTION_ID, new EnergyRequirement(0, 12_000_000, 0, 0, false));
    private static final Object2ObjectMap<String, Ore> ORES = new Object2ObjectLinkedOpenHashMap<>();
    private static final Map<String, Ore> ORE_VIEW = Object2ObjectMaps.unmodifiable(ORES);
    private static final RecipeRequirementType<Boolean> MOTION = new RecipeRequirementType<>(id("earth_drill/motion"),
        new RecipeRequirementSystem<>() {
            @Override
            public RequirementTransaction tick(RecipeProcess process, RecipeRequirement<Boolean> requirement) {
                var state = GeocentricDrillState.get(process.owner());
                var energy = RecipeRequirements.ENERGY.system().tick(process, state.descending() ? DESCENT_ENERGY : ASCENT_ENERGY);
                float before = state.depth();
                float after = state.nextDepth();
                return new MotionTransaction(energy, state, before, after);
            }
        });
    private static final RecipeOverlayType<ResourceRequirement, OreWeights> ORE_WEIGHTS = new RecipeOverlayType<>(
        id("earth_drill/ore_weights"), RecipeRequirements.RESOURCES, (base, boosted) ->
        boosted.names().isEmpty() ? base : new ResourceRequirement(base.inputs(), base.inputsPerTick(), base.outputsPerTick(), base.outputs(),
            base.voidExcessOutputs(), base.chance(), boosted.pool(), base.fuzzyInputs(), base.dynamicInputs(), base.inputAllocation()));
    private static final NbtCodec<OreWeights> ORE_WEIGHTS_CODEC = new NbtCodec<>() {
        @Override
        public NBTTagCompound encode(OreWeights weights) {
            var saved = new NBTTagCompound();
            var list = new NBTTagList();
            for (var name : weights.names()) list.appendTag(new NBTTagString(name));
            saved.setTag("ores", list);
            return saved;
        }

        @Override
        public OreWeights decode(NBTTagCompound saved) {
            var names = new ObjectLinkedOpenHashSet<String>();
            var list = saved.getTagList("ores", 8);
            for (int i = 0; i < list.tagCount(); i++) {
                var name = list.getStringTagAt(i);
                if (!ORES.containsKey(name) || !names.add(name))
                    throw new IllegalArgumentException("Invalid accelerated ore");
            }
            return weights(names);
        }
    };

    private GeocentricDrillRecipes() {
    }

    private static boolean knownNames(Set<?> names) {
        for (var value : names) if (!(value instanceof String name) || !ORES.containsKey(name)) return false;
        return true;
    }

    public static Map<String, Ore> ores() {
        return ORE_VIEW;
    }

    public static OreWeights weights(ObjectSet<String> names) {
        return new OreWeights(ObjectSets.unmodifiable(names), weighted(names));
    }

    private static RandomOutputPool weighted(Set<String> boosted) {
        var candidates = new ObjectArrayList<WeightedSampling.Weighted<GenericStack>>(ORES.size());
        ORES.forEach((name, ore) -> candidates.add(boosted.contains(name) ? ore.boosted() : ore.normal()));
        return new RandomOutputPool(candidates, 1);
    }

    private static void ore(String name, int count) {
        var entries = OreDictionary.getOres(name, false);
        if (!entries.isEmpty()) {
            var copy = entries.getFirst().copy();
            copy.setCount(count);
            addOre(name, copy);
        }
    }

    private static void addOre(String name, ItemStack display) {
        var stack = new GenericStack(AEItemKey.of(display), display.getCount());
        ORES.put(name, new Ore(display, new WeightedSampling.Weighted<>(stack, 1), new WeightedSampling.Weighted<>(stack, 15)));
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        ORES.clear();
        for (var name : OreDictionary.getOreNames()) {
            if (name.startsWith("rawOre") && !name.equals("rawOreAluminium")) ore(name, 15);
        }
        ore("dustDraconium", 15);
        ore("blockSkyStone", 8);
        ore("crystalLitherite", 8);
        ore("crystalErodium", 6);
        ore("crystalLonsdaleite", 4);
        ore("crystalKyronite", 4);
        ore("crystalPladium", 4);
        ore("crystalIonite", 4);
        ore("crystalAethium", 2);
        addOre("glowstone_dust", new ItemStack(Items.GLOWSTONE_DUST, 24));
        var geocentric = RegistryPackItems.GEOCENTRIC_CRYSTAL.item();
        if (geocentric != null) addOre("crystalGeocentric", new ItemStack(geocentric));

        var mining = new RecipeBuilder(id("earth_drill/working"), 10);
        var outputs = RecipeRequirements.RESOURCES.requirement(OUTPUT, new ResourceRequirement(
            ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
            false, ResourceChance.ALWAYS, weighted(ObjectSets.emptySet())));
        mining.addRequirement(RecipeRequirements.SELECTIVE.requirement(id("earth_drill/selection"),
            new SelectiveRequirement(ObjectLists.singleton(RecipeRequirements.RESOURCE_PRESENCE.requirement(
                id("earth_drill/selection/always"), new ResourcePresenceRequirement(ObjectLists.emptyList()))),
                ObjectLists.singleton(new SelectiveModifierDescriptor(id("earth_drill/selection/snapshot"), CallbackThread.ASYNC, context -> {
                    var weights = GeocentricDrillState.get(context.machine()).accelerated();
                    if (weights != null) context.putRequirementOverlay(outputs, "ore_weights", ORE_WEIGHTS, weights);
                })))));
        mining.addRequirement(MOTION.requirement(MOTION_ID, true)).addRequirement(outputs);
        mining.onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event1 -> check(event1, false));
        var miningRecipe = mining.build();
        var positioning = new RecipeBuilder(id("earth_drill/positioning"), 1)
            .addRequirement(MOTION.requirement(MOTION_ID, false))
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, event1 -> check(event1, true)).build();
        event.registry().register(new DefaultRecipePool(GeocentricDrillMachine.POOL_ID,
            "tile.novaeng_core.geocentric_drill_controller.name", ObjectArrayList.of(miningRecipe, positioning)));
        compute(event, miningRecipe, 4);
        compute(event, positioning, 4);
        event.registry().registerProcessCodecs(new RecipeProcessCodecs(ObjectArrayList.of(
            RecipeProcessNbt.builder(miningRecipe, "earth-drill-v1").overlay(ORE_WEIGHTS, ORE_WEIGHTS_CODEC)
                            .validator(process -> {
                                for (var layer : RecipeOverlays.getOrCreate(process).snapshot()) {
                                    if (layer.type() == ORE_WEIGHTS && (!layer.target().id().equals(OUTPUT)
                                        || !(layer.data() instanceof OreWeights weights) || !knownNames(weights.names())))
                                        throw new IllegalArgumentException("Invalid saved geocentric drill selection");
                                }
                            }).build(),
            RecipeProcessNbt.builder(positioning, "earth-drill-v1").build())));
    }

    private static ProcessResult check(RecipeCheckEvent event, boolean positioning) {
        if (event.phase() != RecipeEvent.Phase.PRE) return ProcessResult.SUCCESS;
        var state = GeocentricDrillState.get(event.machine());
        if ((state.depth() < GeocentricDrillState.MIN_DEPTH) != positioning)
            return new ProcessResult.Blocked("craftcheck.failure.geocentric_drill_depth");
        event.setParallelism(state.parallelism());
        return ProcessResult.SUCCESS;
    }

    public record OreWeights(Set<String> names, RandomOutputPool pool) {
    }

    public record Ore(ItemStack display, WeightedSampling.Weighted<GenericStack> normal,
                      WeightedSampling.Weighted<GenericStack> boosted) {
    }

    private record MotionTransaction(RequirementTransaction energy, GeocentricDrillState state, float before,
                                     float after)
        implements RequirementTransaction {
        @Override
        public ProcessResult result() {
            return energy.result();
        }

        @Override
        public List<? extends ResourceReservation> reservations() {
            return energy.reservations();
        }

        @Override
        public void commit() {
            energy.commit();
            state.depth(after);
        }

        @Override
        public void complete() {
            energy.complete();
        }

        @Override
        public void rollback() {
            state.depth(before);
            energy.rollback();
        }
    }
}
